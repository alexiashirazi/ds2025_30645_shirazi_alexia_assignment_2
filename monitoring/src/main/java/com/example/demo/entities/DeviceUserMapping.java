package com.example.demo.entities;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(
        name = "device_user_mapping",
        uniqueConstraints = @UniqueConstraint(columnNames = {"device_id", "user_id"})
)
public class DeviceUserMapping {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "device_id", nullable = false)
    private UUID deviceId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    public DeviceUserMapping() {}

    public DeviceUserMapping(UUID deviceId, UUID userId) {
        this.deviceId = deviceId;
        this.userId = userId;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getDeviceId() { return deviceId; }
    public void setDeviceId(UUID deviceId) { this.deviceId = deviceId; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
}
