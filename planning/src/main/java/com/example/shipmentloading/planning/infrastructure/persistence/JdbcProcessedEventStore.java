package com.example.shipmentloading.planning.infrastructure.persistence;

import com.example.shipmentloading.planning.application.ProcessedEventStore;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

@RequiredArgsConstructor
public class JdbcProcessedEventStore implements ProcessedEventStore {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public boolean isProcessed(UUID eventId) {
        Boolean exists = jdbcTemplate.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM planning.processed_messages WHERE event_id = ?)",
                Boolean.class,
                eventId);
        return Boolean.TRUE.equals(exists); //лишние
    }

    @Override
    public boolean tryMarkAsProcessed(UUID eventId) {
        int inserted = jdbcTemplate.update(
                "INSERT INTO planning.processed_messages (event_id) VALUES (?) ON CONFLICT (event_id) DO NOTHING",
                eventId);
        return inserted == 1;
    }
}
