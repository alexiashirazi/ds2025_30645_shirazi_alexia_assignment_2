package com.example.demo.dtos;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record SyncEvent(
        String entity,
        String action,
        UUID id,
        Map<String, Object> data,
        Instant timestamp
) {}
