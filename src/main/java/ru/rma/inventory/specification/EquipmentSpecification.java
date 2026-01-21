package ru.rma.inventory.specification;

import org.springframework.data.jpa.domain.Specification;
import ru.rma.inventory.entity.InventoryItem;

import java.util.UUID;

public class EquipmentSpecification {

    public static Specification<InventoryItem> hasType(String type) {
        return (root, query, criteriaBuilder) ->
                type != null && !type.isEmpty()
                        ? criteriaBuilder.equal(root.get("type"), type)
                        : null;
    }

    public static Specification<InventoryItem> hasStatus(String status) {
        return (root, query, criteriaBuilder) ->
                status != null && !status.isEmpty()
                        ? criteriaBuilder.equal(root.get("status"), status)
                        : null;
    }

    public static Specification<InventoryItem> belongsToUser(String userId) {
        return (root, query, criteriaBuilder) ->
                userId != null && !userId.isEmpty()
                        ? criteriaBuilder.equal(root.get("account").get("id"), UUID.fromString(userId))
                        : null;
    }

    public static Specification<InventoryItem> serialContains(String serialPart) {
        return (root, query, criteriaBuilder) ->
                serialPart != null && !serialPart.isEmpty()
                        ? criteriaBuilder.like(criteriaBuilder.lower(root.get("serial")), "%" + serialPart.toLowerCase() + "%")
                        : null;
    }
}