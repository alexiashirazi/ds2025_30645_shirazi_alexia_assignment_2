package com.example.demo.services;

import com.example.demo.dtos.SyncEvent;
import com.example.demo.entities.Device;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
public class SyncPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String exchangeName;

    public SyncPublisher(RabbitTemplate rabbitTemplate,
                         @Value("${sync.exchange.name}") String exchangeName) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchangeName = exchangeName;
    }

    public void deviceCreated(Device d) {
        rabbitTemplate.convertAndSend(exchangeName, "",
                new SyncEvent("DEVICE", "CREATED", d.getId(),
                        Map.of("name", d.getName(), "max_value", d.getMax_value()),
                        Instant.now()));
    }

    public void deviceUpdated(Device d) {
        rabbitTemplate.convertAndSend(exchangeName, "",
                new SyncEvent("DEVICE", "UPDATED", d.getId(),
                        Map.of("name", d.getName(), "max_value", d.getMax_value()),
                        Instant.now()));
    }

    public void deviceDeleted(UUID deviceId) {
        rabbitTemplate.convertAndSend(exchangeName, "",
                new SyncEvent("DEVICE", "DELETED", deviceId, Map.of(), Instant.now()));
    }

    public void deviceMappedToUser(UUID deviceId, UUID userId) {
        rabbitTemplate.convertAndSend(exchangeName, "",
                new SyncEvent("DEVICE_USER_MAPPING", "MAPPED", UUID.randomUUID(),
                        Map.of("device_id", deviceId.toString(), "user_id", userId.toString()),
                        Instant.now()));
    }

    public void deviceUnmappedFromUser(UUID deviceId, UUID userId) {
        rabbitTemplate.convertAndSend(exchangeName, "",
                new SyncEvent("DEVICE_USER_MAPPING", "UNMAPPED", UUID.randomUUID(),
                        Map.of("device_id", deviceId.toString(), "user_id", userId.toString()),
                        Instant.now()));
    }
}
