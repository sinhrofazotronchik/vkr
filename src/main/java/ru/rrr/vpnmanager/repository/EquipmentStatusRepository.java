package ru.rrr.vpnmanager.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.rrr.vpnmanager.entity.EquipmentStatus;
import ru.rrr.vpnmanager.entity.InventoryItem;

import java.util.List;
import java.util.UUID;

@Repository
public interface EquipmentStatusRepository extends JpaRepository<EquipmentStatus, UUID> {
    List<EquipmentStatus> findByEquipmentOrderByChangedAtDesc(InventoryItem equipment);
}