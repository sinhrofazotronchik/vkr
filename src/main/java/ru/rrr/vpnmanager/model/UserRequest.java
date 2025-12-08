package ru.rrr.vpnmanager.model;

import lombok.Data;

@Data
public class UserRequest {
    private String email;
    private String firstNAme;
    private String lastName;
}