package ru.rma.inventory.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.rma.inventory.entity.InventoryItem;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class StatusTransitionValidator {

    // Стандартные статусы (можно вынести в конфиг или БД)
    private final Set<String> availableStatuses = new HashSet<>(Arrays.asList(
            "НА СКЛАДЕ",
            "В ИСПОЛЬЗОВАНИИ",
            "В РЕМОНТЕ",
            "СПИСАНО",
            "ОЖИДАЕТ ПРИЕМКИ"
    ));

    // Правила переходов: из какого статуса в какой можно перейти
    private final Set<String> allowedTransitions = new HashSet<>(Arrays.asList(
            "НА СКЛАДЕ -> В ИСПОЛЬЗОВАНИИ",
            "В ИСПОЛЬЗОВАНИИ -> НА СКЛАДЕ",
            "В ИСПОЛЬЗОВАНИИ -> В РЕМОНТЕ",
            "В РЕМОНТЕ -> НА СКЛАДЕ",
            "В РЕМОНТЕ -> СПИСАНО",
            "НА СКЛАДЕ -> СПИСАНО",
            "ОЖИДАЕТ ПРИЕМКИ -> НА СКЛАДЕ"
    ));

    public void validateTransition(InventoryItem equipment, String newStatus) {
        String currentStatus = equipment.getStatus();

        if (currentStatus == null) {
            throw new IllegalArgumentException("Current status is not set for equipment");
        }

        if (!availableStatuses.contains(currentStatus)) {
            throw new IllegalArgumentException("Unknown current status: " + currentStatus);
        }

        if (!availableStatuses.contains(newStatus)) {
            throw new IllegalArgumentException("Unknown target status: " + newStatus);
        }

        if ("СПИСАНО".equals(currentStatus)) {
            throw new IllegalStateException("Cannot change status of written-off equipment");
        }

        String transitionKey = currentStatus + " -> " + newStatus;
        if (!allowedTransitions.contains(transitionKey)) {
            throw new IllegalStateException("Invalid status transition: " + transitionKey);
        }

        checkPrerequisites(equipment, newStatus);
    }

    public Set<String> getAllowedTransitions(String fromStatus) {
        return allowedTransitions.stream()
                .filter(t -> t.startsWith(fromStatus + " -> "))
                .map(t -> t.substring(t.indexOf("->") + 2).trim())
                .collect(Collectors.toSet());
    }

    public void checkPrerequisites(InventoryItem equipment, String newStatus) {
        // Пример: если переходим в "СПИСАНО", требуется причина
        if ("СПИСАНО".equals(newStatus)) {
            if (equipment.getWriteOffReason() == null || equipment.getWriteOffReason().trim().isEmpty()) {
                throw new IllegalStateException("Write-off requires a reason");
            }
        }
    }

    public Set<String> getAvailableStatuses() {
        return new HashSet<>(availableStatuses);
    }

    public void createCustomStatus(String statusName) {
        if (availableStatuses.contains(statusName)) {
            throw new IllegalArgumentException("Status already exists: " + statusName);
        }
        availableStatuses.add(statusName);
        log.info("Created custom status: {}", statusName);
    }
}