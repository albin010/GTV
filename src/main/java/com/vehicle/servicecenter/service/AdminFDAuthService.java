package com.vehicle.servicecenter.service;

import com.vehicle.servicecenter.dto.dtoreq.AdminFDLoginRequest;
import com.vehicle.servicecenter.dto.dtoreq.AdminFDRequest;
import com.vehicle.servicecenter.dto.dtores.AdminFDResponse;
import com.vehicle.servicecenter.dto.dtores.AuthTokenResponse;
import com.vehicle.servicecenter.entity.AdminFD;
import com.vehicle.servicecenter.repository.AdminFDRepository;
import com.vehicle.servicecenter.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class AdminFDAuthService {
    private final AdminFDRepository admins;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final boolean registrationEnabled;

    public AdminFDAuthService(
            AdminFDRepository admins,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${app.auth.registration-enabled:false}") boolean registrationEnabled
    ) {
        this.admins = admins;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.registrationEnabled = registrationEnabled;
    }

    @Transactional
    public AdminFDResponse register(AdminFDRequest request) {
        if (!registrationEnabled) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account registration is disabled");
        }

        admins.lockForInitialRegistration();
        if (admins.count() > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The initial account has already been created");
        }

        AdminFD admin = new AdminFD();
        admin.setName(request.name().trim());
        admin.setEmail(normalizeEmail(request.email()));
        admin.setPassword(passwordEncoder.encode(request.password()));

        AdminFD saved = admins.save(admin);
        return new AdminFDResponse(saved.getAdminId(), saved.getName(), saved.getEmail());
    }

    @Transactional(readOnly = true)
    public AuthTokenResponse login(AdminFDLoginRequest request) {
        AdminFD admin = admins.findByEmailIgnoreCase(normalizeEmail(request.email()))
                .orElseThrow(this::invalidCredentials);
        if (!passwordEncoder.matches(request.password(), admin.getPassword())) {
            throw invalidCredentials();
        }

        return new AuthTokenResponse(jwtService.issue(admin.getEmail()), "Bearer", jwtService.getExpirationSeconds());
    }

    private ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
