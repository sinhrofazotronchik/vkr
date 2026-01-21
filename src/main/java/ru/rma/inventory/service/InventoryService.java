package ru.rma.inventory.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.rma.inventory.entity.Account;
import ru.rma.inventory.entity.InventoryItem;
import ru.rma.inventory.entity.InventoryPhoto;
import ru.rma.inventory.repository.InventoryItemRepository;

import java.io.IOException;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryItemRepository inventoryRepository;
    private final AccountService accountService;
    private final PhotoService s3Service;

    @Transactional(readOnly = true)
    public List<InventoryItem> getAll(Principal principal) {
        Account account = accountService.getOrCreateAccount(principal);
        return inventoryRepository.findByAccount(account);
    }

    @Transactional
    public InventoryItem create(InventoryItem item, Principal principal) {
        Account account = accountService.getOrCreateAccount(principal);
        item.setAccount(account);

        if (item.getPhotos() != null) {
            List<InventoryPhoto> permanentPhotos = new ArrayList<>();
            for (InventoryPhoto photo : item.getPhotos()) {
                InventoryPhoto moved = s3Service.moveTempToPermanent(photo);
                moved.setInventoryItem(item);
                permanentPhotos.add(moved);
            }
            item.setPhotos(permanentPhotos);
        }

        return inventoryRepository.save(item);
    }

    @Transactional
    public InventoryItem update(UUID id, InventoryItem item, Principal principal) {
        InventoryItem existing = inventoryRepository.findWithPhotosById(id)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        if (!existing.getAccount().getEmail().equals(principal.getName())) {
            throw new RuntimeException("Access denied");
        }

        existing.setType(item.getType());
        existing.setModel(item.getModel());
        existing.setSerial(item.getSerial());
        existing.setOs(item.getOs());
        existing.setOfficeVersion(item.getOfficeVersion());
        existing.setInDomain(item.getInDomain());

        if (item.getPhotos() != null) {
            // список id из запроса
            List<UUID> requestedIds = item.getPhotos().stream()
                    .map(InventoryPhoto::getId)
                    .filter(Objects::nonNull)
                    .toList();

            // 1. удаляем фото, которых нет в запросе
            existing.getPhotos().removeIf(dbPhoto ->
                    dbPhoto.getId() != null && !requestedIds.contains(dbPhoto.getId())
            );

            // 2. добавляем новые фото
            for (InventoryPhoto photo : item.getPhotos()) {
                if (photo.getId() == null) {
                    InventoryPhoto moved = s3Service.moveTempToPermanent(photo);
                    moved.setInventoryItem(existing);
                    existing.getPhotos().add(moved);
                }
            }
        }

        return existing;
    }

    @Transactional
    public void delete(UUID id, JwtAuthenticationToken principal) {
        inventoryRepository.findById(id)
                .filter(item -> item.getAccount().getEmail().equals(principal.getName()))
                .ifPresent(inventoryRepository::delete);
    }

    public InventoryPhoto uploadTempPhoto(MultipartFile file) throws IOException {
        var tmp = s3Service.uploadFile(file, "temp");
        return tmp;
    }

}