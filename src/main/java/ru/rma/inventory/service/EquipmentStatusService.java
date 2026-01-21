package ru.rma.inventory.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rma.inventory.entity.EquipmentStatus;
import ru.rma.inventory.entity.InventoryItem;
import ru.rma.inventory.repository.EquipmentStatusRepository;
import ru.rma.inventory.repository.InventoryItemRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EquipmentStatusService {

    private final InventoryItemRepository inventoryRepository;
    private final EquipmentStatusRepository statusRepository;

    @Transactional
    public InventoryItem changeEquipmentStatus(
            UUID equipmentId,
            String newStatus,
            String reason,
            String changedBy) {

        InventoryItem equipment = inventoryRepository.findById(equipmentId)
                .orElseThrow(() -> new RuntimeException("Equipment not found"));

        // Проверка бизнес-правил
        validateStatusTransition(equipment, newStatus);

        // Сохранение старого статуса в историю
        EquipmentStatus statusHistory = new EquipmentStatus();
        statusHistory.setEquipment(equipment);
        statusHistory.setStatus(newStatus);
        statusHistory.setReason(reason);
        statusHistory.setChangedByEmail(changedBy);
        statusHistory.setChangedAt(LocalDateTime.now());
        statusRepository.save(statusHistory);

        equipment.setStatus(newStatus);
        // Установка нового статуса (если есть поле status в InventoryItem)
        // equipment.setStatus(newStatus);

        return inventoryRepository.save(equipment);
    }

    public List<EquipmentStatus> getStatusHistory(UUID equipmentId) {
        InventoryItem equipment = inventoryRepository.findById(equipmentId)
                .orElseThrow(() -> new RuntimeException("Equipment not found"));

        return statusRepository.findByEquipmentOrderByChangedAtDesc(equipment);
    }

    private void validateStatusTransition(InventoryItem equipment, String newStatus) {
        // Получаем текущий статус (предполагаем, что он хранится где-то)
         String currentStatus = equipment.getStatus();

        // Бизнес-правила переходов статусов
        // if ("СПИСАНО".equals(currentStatus)) {
        //     throw new RuntimeException("Cannot change status of written-off equipment");
        // }

        // if ("В ИСПОЛЬЗОВАНИИ".equals(currentStatus) && "НА СКЛАДЕ".equals(newStatus)) {
        //     // Можно перейти
        // } else if (...) {
        //     // Другие правила
        // } else {
        //     throw new RuntimeException("Invalid status transition");
        // }
    }
}