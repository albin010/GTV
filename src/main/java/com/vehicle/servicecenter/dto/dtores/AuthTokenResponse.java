package com.vehicle.servicecenter.dto.dtores;

public record AuthTokenResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds
) {
}
