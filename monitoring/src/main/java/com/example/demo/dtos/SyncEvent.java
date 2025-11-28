package com.example.demo.dtos;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record SyncEvent(
        String entity,   // "USER"
        String action,   // "CREATED" | "UPDATED" | "DELETED"
        UUID id,
        Map<String, Object> data,
        Instant timestamp
) {}
