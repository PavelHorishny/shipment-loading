package com.example.shipmentloading.planning.infrastructure.persistence;

import com.example.shipmentloading.planning.application.EventAlreadyProcessedException;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class JpaProcessedEventStoreTest {

    private final SpringDataProcessedMessageRepository repository = mock(SpringDataProcessedMessageRepository.class);
    private final JpaProcessedEventStore store = new JpaProcessedEventStore(repository);

    @Test
    void uniqueViolationShouldBeReportedAsDuplicate() {
        when(repository.saveAndFlush(any())).thenThrow(dataIntegrityViolation(ConstraintViolationException.ConstraintKind.UNIQUE));

        assertThrows(EventAlreadyProcessedException.class, () -> store.markAsProcessed(UUID.randomUUID()));
    }

    @Test
    void otherViolationShouldBeRethrownAsIs() {
        DataIntegrityViolationException original = dataIntegrityViolation(ConstraintViolationException.ConstraintKind.NOT_NULL);
        when(repository.saveAndFlush(any())).thenThrow(original);

        DataIntegrityViolationException thrown =
                assertThrows(DataIntegrityViolationException.class, () -> store.markAsProcessed(UUID.randomUUID()));

        assertSame(original, thrown);
    }

    private DataIntegrityViolationException dataIntegrityViolation(ConstraintViolationException.ConstraintKind kind) {
        ConstraintViolationException hibernate =
                new ConstraintViolationException("test", new SQLException("test"), kind, "some_constraint");
        return new DataIntegrityViolationException("test", hibernate);
    }
}