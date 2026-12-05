package com.vehicle.servicecenter.repository;

import com.vehicle.servicecenter.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);

    @Query("select count(v) > 0 from Vehicle v where lower(v.vinOrChassis) = lower(:vinOrChassis)")
    boolean existsByVinOrChassisIgnoreCase(@Param("vinOrChassis") String vinOrChassis);
}
