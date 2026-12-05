package com.vehicle.servicecenter.repository;

import com.vehicle.servicecenter.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByPhone(String phone);

    boolean existsByEmailIgnoreCase(String email);
}
