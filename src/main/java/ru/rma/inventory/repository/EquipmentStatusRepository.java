package ru.rma.inventory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.rma.inventory.entity.EquipmentStatus;
import ru.rma.inventory.entity.InventoryItem;

import java.util.List;
import java.util.UUID;

@Repository
public interface EquipmentStatusRepository extends JpaRepository<EquipmentStatus, UUID> {
    List<EquipmentStatus> findByEquipmentOrderByChangedAtDesc(InventoryItem equipment);
}