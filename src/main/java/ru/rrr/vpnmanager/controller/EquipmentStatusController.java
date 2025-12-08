package ru.rrr.vpnmanager.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.rrr.vpnmanager.entity.EquipmentStatus;
import ru.rrr.vpnmanager.entity.InventoryItem;
import ru.rrr.vpnmanager.service.EquipmentStatusService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/equipment")
@RequiredArgsConstructor
public class EquipmentStatusController {

    private final EquipmentStatusService statusService;

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InventoryItem> changeStatus(
            @PathVariable UUID id,
            @RequestParam String status,
            @RequestParam String reason,
            @RequestParam String changedBy) {

        return ResponseEntity.ok(
                statusService.changeEquipmentStatus(id, status, reason, changedBy));
    }

    @GetMapping("/{id}/status/history")
    public ResponseEntity<List<EquipmentStatus>> getStatusHistory(@PathVariable UUID id) {
        return ResponseEntity.ok(statusService.getStatusHistory(id));
    }
}