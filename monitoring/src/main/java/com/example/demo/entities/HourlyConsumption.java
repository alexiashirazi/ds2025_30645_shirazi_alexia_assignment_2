package com.example.demo.entities;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@IdClass(HourlyConsumptionId.class)
@Table(
        name = "hourly_consumption",
        uniqueConstraints = @UniqueConstraint(columnNames = {"device_id", "hour_start"})
)
public class HourlyConsumption {

    @Id
    @Column(name = "device_id", nullable = false)
    private UUID deviceId;

    @Id
    @Column(name = "hour_start", nullable = false)
    private Instant hourStart;

    @Column(name = "value_kwh", nullable = false)
    private double valueKwh;

    public UUID getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(UUID deviceId) {
        this.deviceId = deviceId;
    }

    public Instant getHourStart() {
        return hourStart;
    }

    public void setHourStart(Instant hourStart) {
        this.hourStart = hourStart;
    }

    public double getValueKwh() {
        return valueKwh;
    }

    public void setValueKwh(double valueKwh) {
        this.valueKwh = valueKwh;
    }
}
