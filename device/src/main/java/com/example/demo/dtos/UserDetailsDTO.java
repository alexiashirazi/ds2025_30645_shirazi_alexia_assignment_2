package com.example.demo.dtos;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;
import java.util.UUID;

public class UserDetailsDTO {

    @NotBlank(message = "id is required")
    private UUID id;

    @NotBlank(message = "name is required")
    private String username;

    @NotNull(message = "age is required")
    private Integer age;

    public UserDetailsDTO() {
    }

    public UserDetailsDTO(String username) {
        this.username = username;
    }

    public UserDetailsDTO(UUID id, String username) {
        this.id = id;
        this.username = username;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }





}
