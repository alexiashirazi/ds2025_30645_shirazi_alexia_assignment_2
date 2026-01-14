package com.example.demo.controllers;


import com.example.demo.dtos.UserDetailsDTO;
import com.example.demo.services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/devices/users")
@Validated
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;



    }


    @PostMapping("/add-user")
        public ResponseEntity<Void> addUser(@RequestBody UserDetailsDTO userDetailsDTO) {
            userService.addUser(userDetailsDTO);
            return ResponseEntity.status(201).build();
        }

    @PutMapping("/update-user")
        public ResponseEntity<Void> updateUser(@RequestBody UserDetailsDTO userDetailsDTO) {
            userService.updateUser(userDetailsDTO);
            return ResponseEntity.ok().build();
        }

    @DeleteMapping("/delete-user/{id}")
        public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
            userService.deleteUser(id);
            return ResponseEntity.noContent().build();
    }


}
