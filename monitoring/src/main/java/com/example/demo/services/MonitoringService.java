package com.example.demo.services;


import com.example.demo.dtos.ConsumptionPointDTO;
import com.example.demo.entities.HourlyConsumption;
import com.example.demo.repositories.DeviceUserMappingRepository;
import com.example.demo.repositories.HourlyConsumptionRepository;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class MonitoringService {

    private static final ZoneId ZONE = ZoneId.of("Europe/Bucharest");

    private final HourlyConsumptionRepository repo;
    private final DeviceUserMappingRepository mappingRepo;


    public MonitoringService(HourlyConsumptionRepository repo, DeviceUserMappingRepository mappingRepo) {
        this.repo = repo;
        this.mappingRepo = mappingRepo;
    }
    public List<ConsumptionPointDTO> getDailyConsumptionForUser(UUID userId, LocalDate day) {
        Instant from = day.atStartOfDay(ZONE).toInstant();
        Instant to = day.plusDays(1).atStartOfDay(ZONE).toInstant();

        List<UUID> deviceIds = mappingRepo.findByUserId(userId)
                .stream()
                .map(m -> m.getDeviceId())
                .toList();

        double[] hours = new double[24];
        if (!deviceIds.isEmpty()) {
            List<HourlyConsumption> rows = repo.findForDevicesRange(deviceIds, from, to);
            for (HourlyConsumption r : rows) {
                int hour = LocalDateTime.ofInstant(r.getHourStart(), ZONE).getHour();
                if (hour >= 0 && hour < 24) hours[hour] += r.getValueKwh(); // SUMĂ
            }
        }

        List<ConsumptionPointDTO> out = new ArrayList<>(24);
        for (int h = 0; h < 24; h++) out.add(new ConsumptionPointDTO(h, hours[h]));
        return out;
    }

}
