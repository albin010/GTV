package com.vehicle.servicecenter.service;

import com.vehicle.servicecenter.dto.dtoreq.VehicleRequest;
import com.vehicle.servicecenter.dto.dtores.VehicleResponse;
import com.vehicle.servicecenter.entity.Customer;
import com.vehicle.servicecenter.entity.Vehicle;
import com.vehicle.servicecenter.repository.CustomerRepository;
import com.vehicle.servicecenter.repository.VehicleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class VehicleService {
    private final VehicleRepository vehicles;
    private final CustomerRepository customers;

    public VehicleService(VehicleRepository vehicles, CustomerRepository customers) {
        this.vehicles = vehicles;
        this.customers = customers;
    }

    @Transactional(readOnly = true)
    public List<VehicleResponse> list() {
        return vehicles.findAll().stream().map(VehicleService::toResponse).toList();
    }

    @Transactional
    public VehicleResponse register(VehicleRequest request) {
        String registrationNumber = request.registrationNumber().trim().toUpperCase(Locale.ROOT);
        String vinOrChassis = request.vinOrChassis() == null || request.vinOrChassis().isBlank()
                ? null
                : request.vinOrChassis().trim().toUpperCase(Locale.ROOT);

        if (vehicles.existsByRegistrationNumberIgnoreCase(registrationNumber)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A vehicle with this registration number already exists");
        }
        if (vinOrChassis != null && vehicles.existsByVinOrChassisIgnoreCase(vinOrChassis)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A vehicle with this VIN or chassis number already exists");
        }

        Customer customer = customers.findById(request.customerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));
        Vehicle vehicle = Vehicle.builder()
                .customer(customer)
                .registrationNumber(registrationNumber)
                .make(request.make().trim())
                .model(request.model().trim())
                .modelYear(request.modelYear())
                .fuelType(request.fuelType() == null ? null : request.fuelType().trim())
                .vinOrChassis(vinOrChassis)
                .lastOdometerKm(request.lastOdometerKm())
                .nextServiceDueDate(request.nextServiceDueDate())
                .build();
        return toResponse(vehicles.save(vehicle));
    }

    private static VehicleResponse toResponse(Vehicle vehicle) {
        return new VehicleResponse(
                vehicle.getVehicleId(),
                vehicle.getCustomer().getCustomerId(),
                vehicle.getRegistrationNumber(),
                vehicle.getMake(),
                vehicle.getModel(),
                vehicle.getModelYear(),
                vehicle.getFuelType(),
                vehicle.getVinOrChassis(),
                vehicle.getLastOdometerKm(),
                vehicle.getNextServiceDueDate(),
                vehicle.getCreatedAt(),
                vehicle.getUpdatedAt()
        );
    }
}
