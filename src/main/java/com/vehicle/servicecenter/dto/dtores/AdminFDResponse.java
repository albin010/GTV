package com.vehicle.servicecenter.controller.dtores;

import com.vehicle.servicecenter.entity.AdminFD;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminFDResponse {

    private Long adminId;
    private String name;
    private String email;

    public static AdminFDResponse fromEntity(AdminFD entity) {
        return new AdminFDResponse(
                AdminFD.getAdminId(),
                AdminFD.getName(),
                AdminFD.getEmail()
        );
    }
}