package ru.rma.inventory.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.rma.inventory.entity.InventoryPhoto;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CopyObjectRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PhotoService {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    @Value("${aws.s3.endpoint}")
    private String endpoint;

    @Value("${aws.s3.public-endpoint}")
    private String publicEndpoint;
    // Поддерживаемые MIME-типы
    private static final String[] ALLOWED_CONTENT_TYPES = {
            "image/jpeg", "image/png", "image/gif"
    };

    /**
     * Перемещаем временный файл temp/... в permanent/...
     */
    public InventoryPhoto moveTempToPermanent(InventoryPhoto tempPhoto) {
        try {
            // Извлекаем ключ объекта из InventoryPhoto
            String tempKey = tempPhoto.getPath();
            if (!tempKey.startsWith("temp/")) {
                throw new IllegalArgumentException("Not a temp photo");
            }
            String permanentKey = "permanent/" + tempKey.substring("temp/".length());

            // Копируем объект в permanent
            s3Client.copyObject(CopyObjectRequest.builder()
                    .copySource(bucketName + "/" + tempKey)
                    .bucket(bucketName)
                    .key(permanentKey)
                    .build());

            // Удаляем временный объект
            s3Client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(tempKey)
                    .build());

            // Возвращаем обновлённый InventoryPhoto с новым ключом
            tempPhoto.setPath(permanentKey);
            return tempPhoto;

        } catch (Exception e) {
            throw new RuntimeException("Failed to move photo to permanent storage", e);
        }
    }

    public InventoryPhoto uploadFile(MultipartFile file, String folder) throws IOException {
        String key = folder + "/" + UUID.randomUUID() + "-" + file.getOriginalFilename();

        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .contentType(file.getContentType())
                        .build(),
                RequestBody.fromBytes(file.getBytes())
        );

        return InventoryPhoto.builder()
                .path(key)
                .build();
    }
    /**
     * Валидация файла: тип и размер
     */
    public void validatePhoto(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        String contentType = file.getContentType();
        if (contentType == null || !isAllowedContentType(contentType)) {
            throw new IllegalArgumentException("Unsupported file type: " + contentType);
        }

        if (file.getSize() > 10 * 1024 * 1024) { // 10 MB
            throw new IllegalArgumentException("File size exceeds 10 MB");
        }
    }

    private boolean isAllowedContentType(String contentType) {
        for (String allowed : ALLOWED_CONTENT_TYPES) {
            if (allowed.equalsIgnoreCase(contentType)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Генерация уникального имени файла
     */
    public String generateFilename(String originalFilename) {
        String extension = "";
        int lastDotIndex = originalFilename.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < originalFilename.length() - 1) {
            extension = originalFilename.substring(lastDotIndex);
        }
        return UUID.randomUUID() + extension;
    }

    /**
     * Сохранение файла в S3
     */
    public InventoryPhoto storeInS3(MultipartFile file, String folder) throws IOException {
        String filename = generateFilename(file.getOriginalFilename());
        String key = folder + "/" + filename;

        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .contentType(file.getContentType())
                        .build(),
                RequestBody.fromBytes(file.getBytes())
        );

        return InventoryPhoto.builder()
                .path(key)
                .build();
    }

    /**
     * Создание миниатюры (thumbnail) и сохранение в S3
     */
    public void createThumbnail(String sourceKey, int thumbnailWidth, int thumbnailHeight) throws IOException {
        // Скачиваем оригинал
        ResponseInputStream<GetObjectResponse> response = s3Client.getObject(
                GetObjectRequest.builder()
                        .bucket(bucketName)
                        .key(sourceKey)
                        .build()
        );

        BufferedImage originalImage = ImageIO.read(response);

        // Масштабируем
        BufferedImage thumbnail = new BufferedImage(thumbnailWidth, thumbnailHeight, originalImage.getType());
        Graphics2D g2d = thumbnail.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(originalImage, 0, 0, thumbnailWidth, thumbnailHeight, null);
        g2d.dispose();

        // Конвертируем в байты
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        String format = sourceKey.toLowerCase().endsWith(".png") ? "png" : "jpeg";
        ImageIO.write(thumbnail, format, baos);
        byte[] thumbnailBytes = baos.toByteArray();

        // Загружаем миниатюру
        String thumbnailKey = sourceKey.replaceFirst("permanent/", "thumbnails/");
        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(thumbnailKey)
                        .contentType("image/" + format)
                        .build(),
                RequestBody.fromBytes(thumbnailBytes)
        );
    }

    /**
     * Удаление фото из S3 по ключу
     */
    public void deleteFromS3(String key) {
        s3Client.deleteObject(DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build());
    }
}
