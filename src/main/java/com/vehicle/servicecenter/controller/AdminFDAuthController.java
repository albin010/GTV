package com.vehicle.servicecenter.controller;

import com.vehicle.servicecenter.dto.dtoreq.AdminFDLoginRequest;
import com.vehicle.servicecenter.dto.dtoreq.AdminFDRequest;
import com.vehicle.servicecenter.dto.dtores.AdminFDResponse;
import com.vehicle.servicecenter.dto.dtores.AuthTokenResponse;
import com.vehicle.servicecenter.service.AdminFDAuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AdminFDAuthController {
    private final AdminFDAuthService authService;

    public AdminFDAuthController(AdminFDAuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminFDResponse register(@Valid @RequestBody AdminFDRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthTokenResponse login(@Valid @RequestBody AdminFDLoginRequest request) {
        return authService.login(request);
    }
}
