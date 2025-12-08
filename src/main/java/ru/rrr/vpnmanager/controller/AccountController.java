package ru.rrr.vpnmanager.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.rrr.vpnmanager.entity.Account;
import ru.rrr.vpnmanager.repository.AccountsRepository;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/account")
public class AccountController {
    @Autowired
    private AccountsRepository accountsRepository;

    @GetMapping("")
    public Object init(JwtAuthenticationToken principal) {

        Optional<Account> account = accountsRepository.findByEmail(principal.getName());
        if(account.isEmpty()){
            accountsRepository.save(new Account(principal.getTokenAttributes()));
        }
        return Map.of("status", "ok");
    }
}
