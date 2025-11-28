package com.example.demo.services;

import com.example.demo.dtos.SyncEvent;
import com.example.demo.entities.User;
import com.example.demo.repositories.UserRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserSyncListener {

    private final UserRepository userRepository;

    @Autowired
    public UserSyncListener(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @RabbitListener(queues = "sync-queue-user")
    public void handleSync(SyncEvent event) {

        if(event.entity().equals("USER") && event.action().equals("CREATED")) {
            User u = new User();
            u.setId(event.id());
            u.setUsername((String) event.data().get("username"));
            u.setAge((Integer) event.data().get("age"));

            userRepository.save(u);
        }
    }
}

