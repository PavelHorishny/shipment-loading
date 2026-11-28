@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        imports = {UUID.class, Instant.class, VehicleRegisteredEvent.class})
public interface VehicleEventMapper {

    // --- метаданные события (ТЗ 9.2) ---
    @Mapping(target = "eventId", expression = "java(UUID.randomUUID())")
    @Mapping(target = "eventType", constant = VehicleRegisteredEvent.TYPE)
    @Mapping(target = "version", expression = "java(VehicleRegisteredEvent.CURRENT_VERSION)")
    @Mapping(target = "occurredAt", expression = "java(Instant.now())")
    // --- данные машины ---
    @Mapping(target = "vehicleId", source = "id")
    @Mapping(target = "registrationNumber", source = "registrationNumber.value")
    @Mapping(target = "maxPayloadKg", source = "cargoSpace.maxPayloadKg")
    @Mapping(target = "volumeCm3", expression = "java(vehicle.getCargoSpace().volumeCm3())")
    VehicleRegisteredEvent toRegisteredEvent(Vehicle vehicle);

    // Set<Equipment> → отсортированный List<String>, чтобы JSON был одинаковым
    default List<String> toEquipmentNames(Set<Equipment> equipment) {
        return equipment.stream()
                .map(Enum::name)
                .sorted()
                .toList();
    }
}