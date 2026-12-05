package com.vehicle.servicecenter.dto.dtoreq;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record VehicleRequest(
        @NotNull @PositiveOrZero Long customerId,
        @NotBlank @Size(max = 20) String registrationNumber,
        @NotBlank @Size(max = 60) String make,
        @NotBlank @Size(max = 60) String model,
        @Min(1886) Integer modelYear,
        @Size(max = 20) String fuelType,
        @Size(max = 50) String vinOrChassis,
        @PositiveOrZero Integer lastOdometerKm,
        LocalDate nextServiceDueDate
) {
}
