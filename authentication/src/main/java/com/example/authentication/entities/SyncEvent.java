package com.example.authentication.entities;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record SyncEvent(
        String entity,   // "USER"
        String action,   // "CREATED"
        UUID id,
        Map<String, Object> data,
        Instant timestamp
) {}
