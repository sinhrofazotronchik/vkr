package ru.rrr.vpnmanager.service;

import lombok.AllArgsConstructor;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import ru.rrr.vpnmanager.entity.Account;
import ru.rrr.vpnmanager.repository.AccountsRepository;

import java.security.Principal;
import java.util.Optional;


@Service
@AllArgsConstructor
public class AccountService {
    private AccountsRepository accountsRepository;

    public Account getOrCreateAccount(JwtAuthenticationToken principal) {
        Optional<Account> account = accountsRepository.findByEmail(principal.getName());
        return account.orElseGet(() -> accountsRepository.save(new Account(principal.getTokenAttributes())));
    }

    public Account getOrCreateAccount(Principal principal) {
       return  this.getOrCreateAccount((JwtAuthenticationToken) principal);
    }

    public Account getAccountInfoWithProxmox(String email) {
        return accountsRepository.findWithProxmoxByEmail(email);
    }

    public Account saveAccount() {
        return null;
    }
}
