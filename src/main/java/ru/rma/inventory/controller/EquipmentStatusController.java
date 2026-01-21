package ru.rma.inventory.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.rma.inventory.entity.EquipmentStatus;
import ru.rma.inventory.entity.InventoryItem;
import ru.rma.inventory.service.EquipmentStatusService;
import ru.rma.inventory.service.StatusTransitionValidator;

import java.security.Principal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/equipment")
@RequiredArgsConstructor
public class EquipmentStatusController {

    private final EquipmentStatusService statusService;
    private final StatusTransitionValidator transitionValidator; // <-- Новый сервис

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InventoryItem> changeStatus(
            @PathVariable UUID id,
            @RequestParam String status,
            @RequestParam String reason,
            Principal principal) {

        return ResponseEntity.ok(
                statusService.changeEquipmentStatus(id, status, reason, principal.getName()));
    }

    @GetMapping("/{id}/status/history")
    public ResponseEntity<List<EquipmentStatus>> getStatusHistory(@PathVariable UUID id) {
        return ResponseEntity.ok(statusService.getStatusHistory(id));
    }

    // ✅ НОВЫЙ МЕТОД: Получить доступные статусы
    @GetMapping("/statuses/available")
    public ResponseEntity<Set<String>> getAvailableStatuses() {
        return ResponseEntity.ok(transitionValidator.getAvailableStatuses());
    }

    // ✅ НОВЫЙ МЕТОД: Создать кастомный статус (только админ)
    @PostMapping("/statuses/custom")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> createCustomStatus(@RequestParam String statusName) {
        if (statusName == null || statusName.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Status name cannot be empty");
        }
        transitionValidator.createCustomStatus(statusName.trim());
        return ResponseEntity.ok("Custom status '" + statusName + "' created successfully");
    }
}