package com.example.demo.services;

import com.example.demo.dtos.SyncEvent;
import com.example.demo.dtos.UserDetailsDTO;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class SyncConsumer {

    private final UserService userService;

    public SyncConsumer(UserService userService) {
        this.userService = userService;
    }

    @RabbitListener(queues = "${sync.queue.name}")  // sync-queue-device
    public void handle(SyncEvent event) {

        if (!"USER".equals(event.entity())) {
            return;
        }

        switch (event.action()) {
            case "CREATED" -> userService.addUser(toDTO(event));
            case "UPDATED" -> userService.updateUser(toDTO(event));
            case "DELETED" -> userService.deleteUser(event.id());
        }
    }

    private UserDetailsDTO toDTO(SyncEvent event) {
        UserDetailsDTO dto = new UserDetailsDTO();
        dto.setId(event.id());
        Object username = event.data().get("username");
        if (username != null) {
            dto.setUsername(username.toString());
        }
        return dto;
    }
}
