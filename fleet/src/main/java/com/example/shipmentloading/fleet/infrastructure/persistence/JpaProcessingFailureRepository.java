package com.example.shipmentloading.fleet.infrastructure.persistence;

import com.example.shipmentloading.fleet.application.ProcessingFailuresRepository;
import com.example.shipmentloading.fleet.domain.ProcessingFailure;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class JpaProcessingFailureRepository implements ProcessingFailuresRepository {

    private final SpringDataProcessingFailureRepository springDataRepository;
    private final ProcessingFailurePersistenceMapper mapper;

    @Override
    public void save(ProcessingFailure failure) {
        springDataRepository.save(mapper.toEntity(failure));
    }

    @Override
    public List<ProcessingFailure> findByCausationEventId(UUID causationEventId) {
        return springDataRepository.findByCausationEventId(causationEventId).stream()
                .map(mapper::toDomain)
                .toList();
    }
}