// File: ru.rma.inventory.controller.SearchController.java

package ru.rma.inventory.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.rma.inventory.entity.InventoryItem;
import ru.rma.inventory.service.SearchService;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    // Расширенный поиск (advancedSearch)
    @GetMapping("/equipment")
    public ResponseEntity<Page<InventoryItem>> advancedSearch(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String userId,
            Pageable pageable) {

        Page<InventoryItem> result = searchService.advancedSearch(query, type, status, userId, pageable);
        return ResponseEntity.ok(result);
    }

    // Поиск по серийному номеру (точное совпадение)
    @GetMapping("/serial/{serialNumber}")
    public ResponseEntity<InventoryItem> findBySerial(@PathVariable String serialNumber) {
        InventoryItem item = searchService.findBySerial(serialNumber);
        return item != null
                ? ResponseEntity.ok(item)
                : ResponseEntity.notFound().build();
    }

    // Поиск по инвентарному номеру (точное совпадение)
    @GetMapping("/inventory/{inventoryNumber}")
    public ResponseEntity<InventoryItem> findByInventory(@PathVariable String inventoryNumber) {
        InventoryItem item = searchService.findByInventory(inventoryNumber);
        return item != null
                ? ResponseEntity.ok(item)
                : ResponseEntity.notFound().build();
    }

    // Поиск по модели (частичное совпадение)
    @GetMapping("/model/{model}")
    public ResponseEntity<Page<InventoryItem>> findByModel(
            @PathVariable String model,
            Pageable pageable) {

        Page<InventoryItem> result = searchService.findByModel(model, pageable);
        return ResponseEntity.ok(result);
    }
}