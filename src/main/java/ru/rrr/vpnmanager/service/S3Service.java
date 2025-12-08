package ru.rrr.vpnmanager.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.rrr.vpnmanager.entity.InventoryPhoto;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CopyObjectRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class S3Service {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    @Value("${aws.s3.endpoint}")
    private String endpoint; // внутренний endpoint (например, http://s3-internal)

    @Value("${aws.s3.public-endpoint}")
    private String publicEndpoint; // публичный endpoint (например, https://cdn.example.com)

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

        // В базе сохраняем только ключ!
        return InventoryPhoto.builder()
                .path(key)
                .build();
    }

}
