package com.example.demo.listeners;

import com.example.demo.dtos.MeasurementMessage;
import com.example.demo.repositories.HourlyConsumptionRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class MeasurementConsumer {

    private final HourlyConsumptionRepository repo;

    public MeasurementConsumer(HourlyConsumptionRepository repo) {
        this.repo = repo;
    }

    @RabbitListener(queues = "${monitoring.queue.name}")
    public void handle(MeasurementMessage msg) {
        UUID deviceId = msg.device_id();
        Instant hourStart = msg.timestamp().truncatedTo(ChronoUnit.HOURS);
        double delta = msg.measurement_value();

        repo.upsertAdd(deviceId, hourStart, delta);
    }
}
