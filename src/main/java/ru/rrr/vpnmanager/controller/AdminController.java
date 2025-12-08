//package ru.rrr.vpnmanager.controller;
//
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.PutMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//import ru.rrr.vpnmanager.entity.Account;
//import ru.rrr.vpnmanager.entity.InventoryItem;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/admin")
//@RequiredArgsConstructor
//@PreAuthorize("hasRole('ADMIN')")
//public class AdminController {
//
//    private final RoleManagementService roleManagementService;
//
//    @GetMapping("/users")
//    public ResponseEntity<List<Account>> getAllUsers() {
//        return ResponseEntity.ok(roleManagementService.getAllUsers());
//    }
//
//    @PutMapping("/users/{userId}/role")
//    public ResponseEntity<Account> changeUserRole(
//            @PathVariable UUID userId,
//            @RequestParam Account.Role role) {
//
//        return ResponseEntity.ok(roleManagementService.changeUserRole(userId, role));
//    }
//
//    @PutMapping("/users/{userId}/status")
//    public ResponseEntity<Account> toggleUserStatus(
//            @PathVariable UUID userId,
//            @RequestParam boolean active) {
//
//        return ResponseEntity.ok(roleManagementService.toggleUserStatus(userId, active));
//    }
//
//    @GetMapping("/users/{userId}/equipment")
//    public ResponseEntity<List<InventoryItem>> getUserEquipment(@PathVariable UUID userId) {
//        return ResponseEntity.ok(roleManagementService.getUserEquipment(userId));
//    }
//}