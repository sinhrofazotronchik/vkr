package ru.rma.inventory.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import ru.rma.inventory.entity.Account;
import ru.rma.inventory.repository.AccountsRepository;

import java.util.Optional;
import java.util.UUID;

@Component("permissionEvaluator")
@RequiredArgsConstructor
public class PermissionEvaluator {

    private final AccountsRepository accountsRepository;

    /**
     * Проверяет, имеет ли текущий пользователь указанную роль.
     */
    public boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_" + role.toUpperCase()));
    }

    /**
     * Проверяет, имеет ли пользователь право на доступ к ресурсу (например, к пользователю с userId).
     * Пример: только админ или владелец может получить доступ.
     */
    public boolean checkAccess(UUID resourceId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        // Получаем текущего пользователя из БД по имени
        String username = ((UserDetails) authentication.getPrincipal()).getUsername();
        Optional<Account> currentUserOpt = accountsRepository.findByUsername(username);
        if (currentUserOpt.isEmpty()) {
            return false;
        }

        Account currentUser = currentUserOpt.get();

        // Админ всегда имеет доступ
        if (currentUser.getRole() == Account.Role.ADMIN) {
            return true;
        }

        // Например, пользователь может получить доступ только к своему equipment
        return currentUser.getId().equals(resourceId);
    }

    /**
     * Проверка конкретного права (например, "READ", "WRITE") на ресурс.
     * В данном примере упрощённая реализация.
     */
    public boolean hasPermission(String permission, UUID resourceId) {
        // Пример: только админ может "WRITE" других пользователей
        if ("WRITE".equalsIgnoreCase(permission)) {
            return hasRole("ADMIN");
        }
        if ("READ".equalsIgnoreCase(permission)) {
            return hasRole("ADMIN") || checkAccess(resourceId);
        }
        return false;
    }
}