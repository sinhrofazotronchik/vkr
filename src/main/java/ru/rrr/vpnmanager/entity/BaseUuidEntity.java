package ru.rrr.vpnmanager.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Transient;

import java.util.UUID;
@MappedSuperclass
public abstract class BaseUuidEntity {
    @JsonProperty("uuid")
    @Column(name = "ext_uid")
    @Transient
    private UUID externalUUID;

    public UUID getExternalUUID() {
        return externalUUID;
    }

    public void setExternalUUID(UUID externalUUID) {
        this.externalUUID = externalUUID;
    }
}
