package com.example.authentication.service;
import com.example.authentication.dto.UserDTO;
import com.example.authentication.entities.Role;
import com.example.authentication.entities.User;
import com.example.authentication.reposititory.UserRepository;
import com.example.authentication.security.CustomUserDetails;
import com.example.authentication.security.JwtUtils;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.UUID;


@Service
public class AuthService {
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthService.class);

    private final AuthenticationManager authManager;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final WebClient webClient;
    private final String adminToken;
    private final SyncPublisher syncPublisher;

    public AuthService(AuthenticationManager authManager,
                       JwtUtils jwtUtils,
                       UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       @Value("${USER_URL:http://localhost:8080}") String userServiceUrl,
                       @Value("${ADMIN_TOKEN}") String adminToken, SyncPublisher syncPublisher) {
        this.authManager = authManager;
        this.jwtUtils = jwtUtils;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.webClient = WebClient.create(userServiceUrl);
        this.adminToken = adminToken;
        this.syncPublisher = syncPublisher;
    }


    public String login(String username, String password) {
        Authentication authentication = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        UUID userId = userDetails.getId();
        String role = userDetails.getAuthorities().iterator().next().getAuthority();

        return jwtUtils.generateToken(userId, userDetails.getUsername(), role);
    }

    public void register(String username, String password, Integer age, String role) {
        Role rol;
        try {
            rol = Role.valueOf(role.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid role: must be ADMIN or USER");
        }

        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("Username already exists");
        }
        rol=Role.valueOf(role);

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(rol);
        userRepository.save(user);
        UserDTO userDTO= new UserDTO(user.getId(),username,age);
//        notifyUserServiceCreate(userDTO);
        syncPublisher.userCreated(userDTO);
    }

    public UserDTO updateUser(UUID id, String username) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        user.setUsername(username);

        userRepository.save(user);
        return new UserDTO(user.getId(), user.getUsername());
    }

    public void deleteUser(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new EntityNotFoundException("User not found");
        }
        userRepository.deleteById(id);
    }

    public void changePassword(UUID id, String newPassword) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);
    }

//    private void notifyUserServiceCreate(UserDTO user) {
//        try {
//            webClient.post()
//                    .uri("/users")
//                    .header("authorization", "Bearer " + adminToken)
//                    .bodyValue(user)
//                    .retrieve()
//                    .toBodilessEntity()
//                    .block();
//
//            LOGGER.info("Notified User Service about user registration: {}", user.getUsername());
//        } catch (Exception e) {
//            LOGGER.error("Error notifying User Service about user registration: {}", user.getUsername(), e);
//        }
//    }
}
