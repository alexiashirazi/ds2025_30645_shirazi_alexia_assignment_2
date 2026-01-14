package com.example.authentication.service;

import com.example.authentication.dto.UserDTO;
import com.example.authentication.entities.SyncEvent;
import com.example.authentication.entities.User;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
public class SyncPublisher {
    private final RabbitTemplate rabbitTemplate;
    private final String exchangeName;

    public SyncPublisher(RabbitTemplate rabbitTemplate,
                         @Value("${sync.exchange.name}") String exchangeName) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchangeName = exchangeName;
    }

    public void userCreated(UserDTO user) {
        rabbitTemplate.convertAndSend(exchangeName, "",
                new SyncEvent("USER", "CREATED",
                        user.getId(),
                        Map.of("username", user.getUsername(),
                                "age", user.getAge()),
                        Instant.now()));
    }
}

