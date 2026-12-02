
package com.tempapp.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/system")
public class SystemController {

    private final JdbcTemplate jdbcTemplate;

    public SystemController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Проверка работы Backend
    @GetMapping("/health")
    public Map<String, String> health() {

        return Map.of(
                "status", "OK",
                "application", "TempApp Backend",
                "message", "Server is running"
        );
    }

    // Проверка подключения к PostgreSQL
    @GetMapping("/db")
    public Map<String, Object> checkDatabase() {

        String databaseName = jdbcTemplate.queryForObject(
                "SELECT current_database()",
                String.class
        );

        return Map.of(
                "status", "OK",
                "database", databaseName,
                "message", "Database connection successful"
        );
    }
}
