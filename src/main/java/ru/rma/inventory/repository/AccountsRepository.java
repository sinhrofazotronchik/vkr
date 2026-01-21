package ru.rma.inventory.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.rma.inventory.entity.Account;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountsRepository extends JpaRepository<Account, UUID> {
    @EntityGraph(attributePaths = {"proxmoxVM.server"})
    Account findWithProxmoxByEmail(String email);
    Optional<Account> findByEmail(String email);


    Optional<Account> findByUsername(String username);
}
