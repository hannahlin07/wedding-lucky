package com.wedding.lucky.dto;

public record HealthResponse(
        String application,
        String status,
        String database
) {
}