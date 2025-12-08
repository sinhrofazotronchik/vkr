package ru.rrr.vpnmanager.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.rrr.vpnmanager.entity.InventoryItem;
import ru.rrr.vpnmanager.service.SearchService;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping("/equipment")
    public ResponseEntity<Page<InventoryItem>> searchEquipment(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String userId,
            Pageable pageable) {

        Page<InventoryItem> result = searchService.searchEquipment(
                query, type, status, userId, pageable);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/serial/{serialNumber}")
    public ResponseEntity<InventoryItem> findBySerialNumber(@PathVariable String serialNumber) {
        // Реализация поиска по точному серийному номеру
        return ResponseEntity.ok().build();
    }

    @GetMapping("/inventory/{inventoryNumber}")
    public ResponseEntity<InventoryItem> findByInventoryNumber(@PathVariable String inventoryNumber) {
        // Реализация поиска по инвентарному номеру
        return ResponseEntity.ok().build();
    }
}