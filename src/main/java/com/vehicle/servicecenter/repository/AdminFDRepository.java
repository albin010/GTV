package com.vehicle.servicecenter.repository;

import com.vehicle.servicecenter.entity.AdminFD;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface AdminFDRepository extends JpaRepository<AdminFD, Long> {
    Optional<AdminFD> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    @Modifying
    @Query(value = "LOCK TABLE admin_fd IN EXCLUSIVE MODE", nativeQuery = true)
    void lockForInitialRegistration();
}
