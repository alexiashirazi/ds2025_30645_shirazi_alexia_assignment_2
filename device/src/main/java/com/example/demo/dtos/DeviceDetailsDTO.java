package com.example.demo.dtos;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;
import java.util.UUID;

public class DeviceDetailsDTO {

    private UUID id;

    @NotBlank(message = "name is required")
    private String name;

    @NotNull(message = "max_consumption_value is required")
    private Integer max_value;

    @NotNull(message = "Description is required")
    private String description;

    public DeviceDetailsDTO() {
    }

    public DeviceDetailsDTO(String name, int max_value, String description) {
        this.name = name;
        this.max_value = max_value;
        this.description = description;
    }

    public DeviceDetailsDTO(UUID id, String name, int max_value,String description) {
        this.id = id;
        this.name = name;
        this.max_value = max_value;
        this.description = description;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }



    public int getMax_value() {
        return max_value;
    }

    public void setMax_value(int max_value) {
        this.max_value = max_value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DeviceDetailsDTO that = (DeviceDetailsDTO) o;
        return max_value == that.max_value &&
                Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name,max_value);
    }
}
