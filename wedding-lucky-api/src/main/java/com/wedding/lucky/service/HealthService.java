package com.wedding.lucky.service;

import com.wedding.lucky.dto.HealthResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class HealthService {

    private static final Logger log =
            LoggerFactory.getLogger(HealthService.class);

    private final JdbcTemplate jdbcTemplate;

    public HealthService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public HealthResponse checkHealth() {

        try {
            Integer result = jdbcTemplate.queryForObject(
                    "SELECT 1",
                    Integer.class
            );

            boolean databaseUp = Integer.valueOf(1).equals(result);

            return new HealthResponse(
                    "wedding-lucky-api",
                    databaseUp ? "UP" : "DOWN",
                    databaseUp ? "UP" : "DOWN"
            );

        } catch (DataAccessException e) {

            log.error("Database health check failed", e);

            return new HealthResponse(
                    "wedding-lucky-api",
                    "DOWN",
                    "DOWN"
            );
        }
    }
}