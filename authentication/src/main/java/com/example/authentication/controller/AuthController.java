package com.example.authentication.controller;


import com.example.authentication.dto.AuthRequest;
import com.example.authentication.dto.RegisterDTO;
import com.example.authentication.dto.UserDTO;
import com.example.authentication.security.JwtUtils;
import com.example.authentication.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtUtils jwtUtils;
    public AuthController(AuthService authService, JwtUtils jwtUtils) {
        this.authService = authService;
        this.jwtUtils = jwtUtils;
    }

    @PostMapping("/login")
    public String login(@RequestBody AuthRequest request) {
        return authService.login(request.getUsername(), request.getPassword());
    }

    @PostMapping("/register")
    public String register(@RequestBody RegisterDTO request) {
        authService.register(request.getUsername(), request.getPassword(), request.getAge(), request.getRole());

        return "User registered successfully!";
    }


    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestParam String token) {
        try {
            String username = jwtUtils.extractUsername(token);
            String role = jwtUtils.extractRole(token);
            UUID userId = jwtUtils.extractUserId(token);
            return ResponseEntity.ok(Map.of(
                    "valid", true,
                    "username", username,
                    "role", role,
                    "id", userId
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("valid", false));
        }
    }

    @PutMapping("/{id}")
    public UserDTO updateUser(@PathVariable UUID id,
                              @RequestParam(required = false) String username) {
        return authService.updateUser(id, username);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable UUID id) {
        authService.deleteUser(id);
        return ResponseEntity.ok("User deleted successfully");


    }

    @PostMapping("/change-password/{id}")
    public ResponseEntity<String> changePassword(@PathVariable UUID id,
                                                 @RequestParam String newPassword) {
        authService.changePassword(id, newPassword);
        return ResponseEntity.ok("Password changed successfully");


    }
}

