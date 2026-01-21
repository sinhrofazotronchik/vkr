package ru.rma.inventory.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.rma.inventory.entity.Account;
import ru.rma.inventory.entity.InventoryItem;
import ru.rma.inventory.repository.AccountsRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RoleManagementService {

    private final AccountsRepository accountRepository;

    public List<Account> getAllUsers() {
        return accountRepository.findAll();
    }

    @Transactional
    public Account changeUserRole(UUID userId, Account.Role newRole) {
        Account account = accountRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Проверка, что не изменяем роль администратора
        if (account.getRole() == Account.Role.ADMIN) {
            throw new RuntimeException("Cannot change admin role");
        }

        account.setRole(newRole);
        return accountRepository.save(account);
    }

    @Transactional
    public Account toggleUserStatus(UUID userId, boolean active) {
        Account account = accountRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Проверка, что не блокируем администратора
        if (account.getRole() == Account.Role.ADMIN && !active) {
            throw new RuntimeException("Cannot deactivate admin");
        }

        account.setIsActive(active);
        return accountRepository.save(account);
    }

    public List<InventoryItem> getUserEquipment(UUID userId) {
        Account account = accountRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return List.of();
    }
}