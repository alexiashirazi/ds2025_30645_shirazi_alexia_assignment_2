package com.example.demo.entities;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class HourlyConsumptionId implements Serializable {

    private UUID deviceId;
    private Instant hourStart;

    public HourlyConsumptionId() {
    }

    public HourlyConsumptionId(UUID deviceId, Instant hourStart) {
        this.deviceId = deviceId;
        this.hourStart = hourStart;
    }

    public UUID getDeviceId() {
        return deviceId;
    }

    public Instant getHourStart() {
        return hourStart;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        HourlyConsumptionId that = (HourlyConsumptionId) o;
        return Objects.equals(deviceId, that.deviceId) &&
                Objects.equals(hourStart, that.hourStart);
    }

    @Override
    public int hashCode() {
        return Objects.hash(deviceId, hourStart);
    }
}
