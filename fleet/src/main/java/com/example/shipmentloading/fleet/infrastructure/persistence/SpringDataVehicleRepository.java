package com.example.shipmentloading.fleet.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataVehicleRepository extends JpaRepository<VehicleEntity, UUID> {

    Optional<VehicleEntity> findByRegistrationNumber(String registrationNumber);

    @Query("select v from VehicleEntity v left join fetch v.equipment where v.id = :id")
    Optional<VehicleEntity> findWithEquipmentById(@Param("id") UUID id);

    @Query("select v from VehicleEntity v left join fetch v.equipment where v.registrationNumber = :number")
    Optional<VehicleEntity> findWithEquipmentByRegistrationNumber(@Param("number") String number);

    // пагинация только id нужной страницы
    @Query(value = "select v.id from VehicleEntity v",
            countQuery = "select count(v) from VehicleEntity v")
    Page<UUID> findPageOfIds(Pageable pageable);

    //машины этой страницы вместе с оборудованием
    @Query("select v from VehicleEntity v left join fetch v.equipment where v.id in :ids order by v.registrationNumber")
    List<VehicleEntity> findAllWithEquipmentByIdIn(@Param("ids") List<UUID> ids);
}