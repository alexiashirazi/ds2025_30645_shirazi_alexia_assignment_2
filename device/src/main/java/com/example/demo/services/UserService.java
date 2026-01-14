package com.example.demo.services;

import com.example.demo.dtos.UserDTO;
import com.example.demo.dtos.UserDetailsDTO;
import com.example.demo.dtos.builders.UserBuilder;
import com.example.demo.entities.User;
import com.example.demo.handlers.exceptions.model.ResourceNotFoundException;
import com.example.demo.repositories.DeviceUserMappingRepository;
import com.example.demo.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final DeviceUserMappingRepository deviceUserMappingRepository;

    @Autowired
    public UserService(UserRepository userRepository, DeviceUserMappingRepository deviceUserMappingRepository) {
        this.userRepository = userRepository;
        this.deviceUserMappingRepository = deviceUserMappingRepository;
    }

    public void addUser(UserDetailsDTO dto) {
        User user = userRepository.findById(dto.getId())
                .orElseGet(User::new);

        user.setId(dto.getId());
        user.setUsername(dto.getUsername());
        userRepository.save(user);
        LOGGER.debug("User with id {} upserted (CREATED)", user.getId());
    }

    public void updateUser(UserDetailsDTO dto) {
        User user = userRepository.findById(dto.getId())
                .orElseGet(User::new);

        user.setId(dto.getId());
        user.setUsername(dto.getUsername());

        userRepository.save(user);
        LOGGER.debug("User with id {} upserted (UPDATED)", user.getId());
    }


    public void deleteUser(UUID id) {
        if (userRepository.existsById(id)) {
            deviceUserMappingRepository.deleteByUserId(id);

            userRepository.deleteById(id);

            LOGGER.debug("User with id {} was deleted from db", id);

        } else {
            LOGGER.info("User with id {} not found in db during delete (already removed).", id);
        }
    }



}
