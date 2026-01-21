package ru.rma.inventory.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.rma.inventory.entity.Account;
import ru.rma.inventory.entity.InventoryItem;
import ru.rma.inventory.service.RoleManagementService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserManagementController {

    private final RoleManagementService roleManagementService;

    @GetMapping("/users")
    public ResponseEntity<List<Account>> listUsers() {
        return ResponseEntity.ok(roleManagementService.getAllUsers());
    }

    @PutMapping("/user/{userId}/role/{roleName}")
    public ResponseEntity<Account> changeUserRole(
            @PathVariable UUID userId,
            @PathVariable String roleName) {

        Account.Role role = Account.Role.valueOf(roleName.toUpperCase());
        return ResponseEntity.ok(roleManagementService.changeUserRole(userId, role));
    }

    @PutMapping("/users/{userId}/status")
    public ResponseEntity<Account> toggleUserStatus(
            @PathVariable UUID userId,
            @RequestParam boolean active) {

        return ResponseEntity.ok(roleManagementService.toggleUserStatus(userId, active));
    }

    @GetMapping("/users/{userId}/equipment")
    public ResponseEntity<List<InventoryItem>> getUserEquipment(@PathVariable UUID userId) {
        return ResponseEntity.ok(roleManagementService.getUserEquipment(userId));
    }
}