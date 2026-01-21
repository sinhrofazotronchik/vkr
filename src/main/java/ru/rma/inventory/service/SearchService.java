// File: ru.rma.inventory.service.SearchService.java

package ru.rma.inventory.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import ru.rma.inventory.entity.InventoryItem;
import ru.rma.inventory.repository.InventoryItemRepository;
import ru.rma.inventory.specification.EquipmentSpecification;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final InventoryItemRepository inventoryRepository;

    public Page<InventoryItem> advancedSearch(
            String query,
            String type,
            String status,
            String userId,
            Pageable pageable) {

        Specification<InventoryItem> spec = Specification.where((Specification<InventoryItem>) null);

        if (query != null && !query.isEmpty()) {
            spec = spec.and((root, criteriaQuery, criteriaBuilder) ->
                    criteriaBuilder.or(
                            criteriaBuilder.like(criteriaBuilder.lower(root.get("model")), "%" + query.toLowerCase() + "%"),
                            criteriaBuilder.like(criteriaBuilder.lower(root.get("serial")), "%" + query.toLowerCase() + "%"),
                            criteriaBuilder.like(criteriaBuilder.lower(root.get("inventoryNumber")), "%" + query.toLowerCase() + "%")
                    )
            );
        }

        if (type != null && !type.isEmpty()) {
            spec = spec.and(EquipmentSpecification.hasType(type));
        }

        if (status != null && !status.isEmpty()) {
            spec = spec.and(EquipmentSpecification.hasStatus(status));
        }

        if (userId != null && !userId.isEmpty()) {
            spec = spec.and(EquipmentSpecification.belongsToUser(userId));
        }

        return inventoryRepository.findAll(spec, pageable);
    }

    // Поиск по точному серийному номеру (searchBySerial)
    public InventoryItem findBySerial(String serialNumber) {
        return  inventoryRepository.findBySerial(serialNumber);

    }

    // Поиск по точному инвентарному номеру (searchByInventory)
    public InventoryItem findByInventory(String inventoryNumber) {
        return inventoryRepository.findByInventoryNumber(inventoryNumber);
    }

    // Поиск по модели (searchByModel) — частичное совпадение
    public Page<InventoryItem> findByModel(String model, Pageable pageable) {
        Specification<InventoryItem> spec = EquipmentSpecification.serialContains(model); // здесь нужно исправить на модель!
        // Правильная реализация:
        spec = (root, query, cb) -> cb.like(cb.lower(root.get("model")), "%" + model.toLowerCase() + "%");
        return inventoryRepository.findAll(spec, pageable);
    }
}