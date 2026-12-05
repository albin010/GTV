package com.vehicle.servicecenter.dto.dtores;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record VehicleResponse(
        Long vehicleId,
        Long customerId,
        String registrationNumber,
        String make,
        String model,
        Integer modelYear,
        String fuelType,
        String vinOrChassis,
        Integer lastOdometerKm,
        LocalDate nextServiceDueDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
