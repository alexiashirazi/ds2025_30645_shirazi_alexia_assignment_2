package com.example.demo.controllers;



import com.example.demo.dtos.ConsumptionPointDTO;
import com.example.demo.services.MonitoringService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/monitoring")
public class MonitoringController {

    private final MonitoringService monitoringService;

    public MonitoringController(MonitoringService monitoringService) {
        this.monitoringService = monitoringService;
    }

    @GetMapping("/users/{userId}/consumption/daily")
    public ResponseEntity<List<ConsumptionPointDTO>> getDailyConsumptionForUser(
            @PathVariable UUID userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate day
    ) {
        return ResponseEntity.ok(monitoringService.getDailyConsumptionForUser(userId, day));
    }

}
