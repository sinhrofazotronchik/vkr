package ru.rrr.vpnmanager.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PhotoDto {
    private UUID id;      // уникальный идентификатор фото
    private String url;   // полный URL для доступа к фото
}