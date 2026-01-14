package com.example.demo.services;

import com.example.demo.dtos.UserDTO;
import com.example.demo.dtos.UserDetailsDTO;
import com.example.demo.dtos.builders.UserBuilder;
import com.example.demo.entities.User;
import com.example.demo.handlers.exceptions.model.ResourceNotFoundException;
import com.example.demo.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.util.ReflectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final WebClient webClient;
    private final WebClient authClient;
    private final String adminToken;
    private final SyncPublisher syncPublisher;


    @Autowired
    public UserService(UserRepository userRepository, @Value("${DEVICE_URL:http://localhost:8081}") String deviceUrl,
                       @Value("${AUTH_URL:http://localhost:8082}") String authUrl,

                       @Value("${ADMIN_TOKEN}")  String adminToken, SyncPublisher syncPublisher) {
        this.userRepository = userRepository;
        this.webClient=WebClient.create(deviceUrl);
        this.adminToken = adminToken;
        this.authClient=WebClient.create(authUrl);
        this.syncPublisher = syncPublisher;
    }

    public List<UserDTO> findUsers() {
        List<User> userList = userRepository.findAll();
        return userList.stream()
                .map(UserBuilder::toUserDTO)
                .collect(Collectors.toList());
    }

    public UserDetailsDTO findUserById(UUID id) {
        Optional<User> userOptional = userRepository.findById(id);
        if (!userOptional.isPresent()) {
            LOGGER.error("User with id {} was not found in db", id);
            throw new ResourceNotFoundException(User.class.getSimpleName() + " with id: " + id);
        }
        return UserBuilder.toUserDetailsDTO(userOptional.get());
    }

    public UserDetailsDTO findUserByUsername(String username) {
        List<User> userOptional = userRepository.findByUsername(username);
        if (userOptional.isEmpty()) {
            LOGGER.error("User with id {} was not found in db", username);
            throw new ResourceNotFoundException(User.class.getSimpleName() + " with username: " + username);
        }
        return UserBuilder.toUserDetailsDTO(userOptional.get(0));
    }


//    public UUID insert(UserDetailsDTO userDTO) {
//        User user = UserBuilder.toEntity(userDTO);
//        user = userRepository.save(user);
//        LOGGER.debug("User with id {} was inserted in db", user.getId());
////        notifyExternalServiceCreate(user);
//        syncPublisher.userCreated(user);
//
//        return user.getId();
//    }

    public UserDetailsDTO update(UUID id, UserDetailsDTO userDTO) {
        Optional<User> userOptional = userRepository.findById(id);
        if (!userOptional.isPresent()) {
            LOGGER.error("User with id {} was not found in db", id);
            throw new ResourceNotFoundException(User.class.getSimpleName() + " with id: " + id);
        }
        User user = userOptional.get();
        user.setUsername(userDTO.getUsername());
        user.setAge(userDTO.getAge());
        userRepository.save(user);
//        notifyExternalServiceUpdate(user);
       // notifyAuthServiceUpdate(user);
        syncPublisher.userUpdated(user);
        return userDTO;
    }

    public UserDetailsDTO patch(UUID id, Map<String, Object> updates) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(User.class.getSimpleName() + " with id: " + id));

        updates.forEach((key, value) -> {
            Field field = ReflectionUtils.findField(User.class, key);
            if (field != null) {
                field.setAccessible(true);
                ReflectionUtils.setField(field, user, value);
            }
        });

        userRepository.save(user);
        return UserBuilder.toUserDetailsDTO(user);
    }

    public void delete(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(User.class.getSimpleName() + " with id: " + id));
        userRepository.delete(user);
//        notifyExternalServiceDelete(user);
        syncPublisher.userDeleted(user.getId());

       // notifyAuthServiceDelete(user);
    }

    private void notifyExternalServiceCreate(User user) {
        try {
            webClient.post()
                    .uri("/devices/users/add-user")
                    .header("authorization", "Bearer " + adminToken)
                    .bodyValue(user)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
            LOGGER.info("Notified external service about user creation: " + user.getId());
        } catch (WebClientResponseException.NotFound e) {
            LOGGER.error("External service endpoint not found: " + e.getMessage());
        } catch (Exception e) {
            LOGGER.error("Error notifying external service about user creation: " + user.getId(), e);
        }
    }


    private void notifyExternalServiceUpdate(User user) {
        try{
            webClient.put()
                    .uri("/devices/users/update-user")
                    .header("authorization", "Bearer " + adminToken)
                    .bodyValue(user)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
            LOGGER.info("Notified external service about user update: " + user.getId());
        } catch (Exception e) {
            LOGGER.error("Error notifying external service about user update: " + user.getId(), e);
        }
    }

    private void notifyExternalServiceDelete(User user) {
        try {
            webClient.delete()
                    .uri("/devices/users/delete-user/" + user.getId())
                    .header("authorization", "Bearer " + adminToken)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
            LOGGER.info("Notified external service about user deletion: {}", user.getId());
        } catch (Exception e) {
            LOGGER.error("Error notifying external service about user deletion: {}", user.getId(), e);
        }
    }


    private void notifyAuthServiceUpdate(User user) {
        try {
            authClient.put()
                    .uri(uriBuilder -> uriBuilder
                            .path("/auth/" + user.getId())
                            .queryParam("username", user.getUsername())
                            .build())
                    .header("authorization", "Bearer " + adminToken)
                    .retrieve()
                    .toBodilessEntity()
                    .block();

            LOGGER.info("Notified Auth Service about user update: {}", user.getId());

        } catch (Exception e) {
            LOGGER.error("Error notifying Auth Service about user update: {}", user.getId(), e);
        }
    }


    private void notifyAuthServiceDelete(User user) {
        try {
            authClient.delete()
                    .uri("/auth/" + user.getId())
                    .header("authorization", "Bearer " + adminToken)
                    .retrieve()
                    .toBodilessEntity()
                    .block();

            LOGGER.info("Notified Auth Service about user deletion: {}", user.getId());

        } catch (Exception e) {
            LOGGER.error("Error notifying Auth Service about user deletion: {}", user.getId(), e);
        }
    }




}
