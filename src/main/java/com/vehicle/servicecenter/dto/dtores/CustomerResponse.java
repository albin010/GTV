package com.vehicle.servicecenter.dto.dtores;

import java.time.LocalDateTime;

public record CustomerResponse(
        Long customerId,
        String fullName,
        String phone,
        String email,
        String address,
        Long createdByAdminId,
        LocalDateTime createdAt
) {
}
