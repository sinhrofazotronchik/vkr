package ru.rma.inventory.repository;


import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import ru.rma.inventory.entity.Account;
import ru.rma.inventory.entity.InventoryItem;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InventoryItemRepository extends JpaRepository<InventoryItem, UUID>, JpaSpecificationExecutor<InventoryItem> {
    @EntityGraph(attributePaths = {"photos"})
    Optional<InventoryItem> findWithPhotosById(UUID id);

    List<InventoryItem> findByAccount(Account account);

    List<InventoryItem> findByAccountId(String userId);

    List<InventoryItem> findByStatus(String списано);

    InventoryItem findBySerial(String serialNumber);

    InventoryItem findByInventoryNumber(String inventoryNumber);
}