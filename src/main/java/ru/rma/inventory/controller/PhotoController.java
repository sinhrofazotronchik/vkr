package ru.rma.inventory.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.rma.inventory.entity.InventoryItem;
import ru.rma.inventory.entity.InventoryPhoto;
import ru.rma.inventory.repository.InventoryItemRepository;
import ru.rma.inventory.service.InventoryService;
import ru.rma.inventory.service.PhotoService;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class PhotoController {

    private final InventoryItemRepository inventoryItemRepository;
    private final InventoryService inventoryService;
    private final PhotoService photoService;


    @PostMapping(value = "/api/inventory/photos/temp", consumes = {"multipart/form-data"})
    public InventoryPhoto uploadPhoto(@RequestParam("file") MultipartFile file) throws IOException {
        return inventoryService.uploadTempPhoto(file);
    }

    /**
     * Удаление фотографии по пути
     */
    @DeleteMapping("/delete")
    public ResponseEntity<Void> deletePhoto(@RequestParam String path) {
        photoService.deleteFromS3(path);
        return ResponseEntity.ok().build();
    }

    /**
     * Получение фотографий оборудования по ID
     * (замените логику на вашу реализацию)
     */
    @GetMapping("/equipment/{equipmentId}")
    public Optional<InventoryItem> getEquipmentPhotos(@PathVariable UUID equipmentId) {
        return inventoryItemRepository.findWithPhotosById(equipmentId);
    }
}
