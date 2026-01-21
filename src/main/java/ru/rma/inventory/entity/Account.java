package ru.rma.inventory.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

// Обновляем Account.java
@Entity
@Table(name = "accounts")
@Getter
@Setter
//@NoArgsConstructor
//@AllArgsConstructor
public class Account {
    @Id
    @GeneratedValue
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    private String login;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(name = "full_name")
    private String fullName;

    private String department;
    private String phone;
    private String avatarUrl;

    @Enumerated(EnumType.STRING)
    private Role role = Role.FREELANCER;

    @Enumerated(EnumType.STRING)
    private Provider provider = Provider.LOCAL;

    @Column(name = "provider_id")
    private String providerId;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "last_entry")
    private LocalDateTime lastEntry;

    public enum Role {
        ADMIN, ACCOUNTANT, FREELANCER
    }

    public enum Provider {
        LOCAL, GOOGLE, YANDEX, GITHUB
    }

    public Account(){

    }

    public Account(String login, String email,  String givenName, String familyName, Date lastEntry) {
        this.login = login;
        this.email = email;
//        this.givenName = givenName;
//        this.familyName = familyName;
        this.lastEntry = lastEntry.toLocalDate().atStartOfDay();
    }

    public Account(Map<String, Object> claims){
        this.login = (String)claims.get("preferred_username");
        this.email = (String)claims.get("email");
//        this.givenName = (String)claims.get("given_name");
//        this.familyName = (String)claims.get("family_name");
    }
}