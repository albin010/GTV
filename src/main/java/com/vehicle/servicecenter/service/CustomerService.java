package com.vehicle.servicecenter.service;

import com.vehicle.servicecenter.dto.dtoreq.CustomerRequest;
import com.vehicle.servicecenter.dto.dtores.CustomerResponse;
import com.vehicle.servicecenter.entity.AdminFD;
import com.vehicle.servicecenter.entity.Customer;
import com.vehicle.servicecenter.repository.AdminFDRepository;
import com.vehicle.servicecenter.repository.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class CustomerService {
    private final CustomerRepository customers;
    private final AdminFDRepository admins;

    public CustomerService(CustomerRepository customers, AdminFDRepository admins) {
        this.customers = customers;
        this.admins = admins;
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> list() {
        return customers.findAll().stream().map(CustomerService::toResponse).toList();
    }

    @Transactional
    public CustomerResponse create(CustomerRequest request, String adminEmail) {
        String phone = request.phone().trim();
        String email = request.email() == null || request.email().isBlank()
                ? null
                : request.email().trim().toLowerCase(Locale.ROOT);

        if (customers.existsByPhone(phone)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A customer with this phone already exists");
        }
        if (email != null && customers.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A customer with this email already exists");
        }

        AdminFD admin = admins.findByEmailIgnoreCase(adminEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Admin account not found"));
        Customer customer = Customer.builder()
                .fullName(request.fullName().trim())
                .phone(phone)
                .email(email)
                .address(request.address() == null ? null : request.address().trim())
                .createdBy(admin)
                .build();
        return toResponse(customers.save(customer));
    }

    private static CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getCustomerId(),
                customer.getFullName(),
                customer.getPhone(),
                customer.getEmail(),
                customer.getAddress(),
                customer.getCreatedBy().getAdminId(),
                customer.getCreatedAt()
        );
    }
}
