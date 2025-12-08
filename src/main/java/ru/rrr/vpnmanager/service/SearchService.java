package ru.rrr.vpnmanager.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import ru.rrr.vpnmanager.entity.InventoryItem;
import ru.rrr.vpnmanager.repository.InventoryItemRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final InventoryItemRepository inventoryRepository;

    public Page<InventoryItem> searchEquipment(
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
            spec = spec.and((root, criteriaQuery, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("type"), type)
            );
        }

        if (status != null && !status.isEmpty()) {
            spec = spec.and((root, criteriaQuery, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("status"), status)
            );
        }

        if (userId != null && !userId.isEmpty()) {
            spec = spec.and((root, criteriaQuery, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("account").get("id"), UUID.fromString(userId))
            );
        }

        return inventoryRepository.findAll(spec, pageable);
    }
}