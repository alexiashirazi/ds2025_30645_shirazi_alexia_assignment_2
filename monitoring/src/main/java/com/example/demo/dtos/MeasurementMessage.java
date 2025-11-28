package com.example.demo.dtos;


import java.time.Instant;
import java.util.UUID;

public record MeasurementMessage(
        Instant timestamp,
        UUID device_id,
        double measurement_value // kWh
) {}