package ru.rrr.vpnmanager.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.rrr.vpnmanager.entity.InventoryItem;
import ru.rrr.vpnmanager.entity.InventoryPhoto;
import ru.rrr.vpnmanager.service.InventoryService;

import java.io.IOException;
import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public List<InventoryItem> getAll(Principal principal) {
        return inventoryService.getAll(principal);
    }

    @PostMapping
    public InventoryItem create(@RequestBody InventoryItem item, Principal principal) {
        return inventoryService.create(item, principal);
    }

    @PutMapping("/{id}")
    public InventoryItem update(@PathVariable UUID id, @RequestBody InventoryItem item, Principal principal) {
        return inventoryService.update(id, item, principal);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id, JwtAuthenticationToken principal) {
        inventoryService.delete(id, principal);
    }

    @PostMapping(value = "/photos/temp", consumes = {"multipart/form-data"})
    public InventoryPhoto uploadTempPhoto(@RequestParam("file") MultipartFile file) throws IOException {
        return inventoryService.uploadTempPhoto(file);
    }
}