package com.example.shipmentloading.planning.infrastructure.persistence;

import com.example.shipmentloading.planning.application.EventAlreadyProcessedException;
import com.example.shipmentloading.planning.application.ProcessedEventStore;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;

@RequiredArgsConstructor
public class JpaProcessedEventStore implements ProcessedEventStore {

  private final SpringDataProcessedMessageRepository repository;

  @Override
  public boolean isProcessed(UUID eventId) {
    return repository.existsById(eventId);
  }

  @Override
  public void markAsProcessed(UUID eventId) {
    try {
      repository.saveAndFlush(new ProcessedMessageEntity(eventId));
    } catch (DataIntegrityViolationException e) {
      if (isUniqueViolation(e)) {
        throw new EventAlreadyProcessedException(eventId, e);
      }
      throw e;
    }
  }

  private boolean isUniqueViolation(DataIntegrityViolationException e) {
    Throwable cause = e.getCause();
    while (cause != null) {
      if (cause instanceof ConstraintViolationException violation) {
        return violation.getKind() == ConstraintViolationException.ConstraintKind.UNIQUE;
      }
      cause = cause.getCause();
    }
    return false;
  }
}
