package com.example.demo.dtos;

import java.util.UUID;

public class DeviceUserMappingDTO {

    private UUID id;
    private UUID deviceId;
    private UUID userId;

    public DeviceUserMappingDTO() {}

    public DeviceUserMappingDTO(UUID id, UUID deviceId, UUID userId) {
        this.id = id;
        this.deviceId = deviceId;
        this.userId = userId;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(UUID deviceId) {
        this.deviceId = deviceId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }
}
