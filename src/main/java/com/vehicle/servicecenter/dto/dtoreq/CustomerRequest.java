package com.vehicle.servicecenter.dto.dtoreq;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CustomerRequest(
        @NotBlank @Size(max = 120) String fullName,
        @NotBlank @Size(max = 20) String phone,
        @Email @Size(max = 150) String email,
        String address
) {
}
