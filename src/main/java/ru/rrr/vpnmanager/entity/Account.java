package ru.rrr.vpnmanager.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.sql.Date;
import java.util.Map;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String login;
    private String email;
    @Column(name = "given_name")
    private String givenName;
    @Column(name = "family_name")
    private String familyName;
    @Column(name = "last_entry")
    private Date lastEntry;


    public Account(){

    }

    public Account(String login, String email,  String givenName, String familyName, Date lastEntry) {
        this.login = login;
        this.email = email;
        this.givenName = givenName;
        this.familyName = familyName;
        this.lastEntry = lastEntry;
    }

    public Account(Map<String, Object> claims){
        this.login = (String)claims.get("preferred_username");
        this.email = (String)claims.get("email");
        this.givenName = (String)claims.get("given_name");
        this.familyName = (String)claims.get("family_name");
    }
}
