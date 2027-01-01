package com.example.shipmentloading.planning.infrastructure.persistence;

import com.example.shipmentloading.planning.application.EventAlreadyProcessedException;
import com.example.shipmentloading.planning.application.ProcessedEventStore;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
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
    try{
    repository.saveAndFlush(new ProcessedMessageEntity(eventId));
    }catch (DataIntegrityViolationException e){
      throw new EventAlreadyProcessedException(eventId,e);
      //TODO check what exectly went wrong to
    }
  }
}
