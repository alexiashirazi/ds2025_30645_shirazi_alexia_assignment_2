package com.example.demo.dtos;


public record ConsumptionPointDTO(
        int hour,        // 0..23
        double valueKwh
) {}