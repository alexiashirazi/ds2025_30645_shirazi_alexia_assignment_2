package com.example.demo.services;

import com.example.demo.dtos.SyncEvent;
import com.example.demo.entities.User;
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


    public void userUpdated(User u) {
        rabbitTemplate.convertAndSend(exchangeName, "",
                new SyncEvent("USER","UPDATED", u.getId(),
                        Map.of("username", u.getUsername()),
                        Instant.now()));
    }

    public void userDeleted(UUID userId) {
        rabbitTemplate.convertAndSend(exchangeName, "",
                new SyncEvent("USER","DELETED", userId, Map.of(), Instant.now()));
    }
}


