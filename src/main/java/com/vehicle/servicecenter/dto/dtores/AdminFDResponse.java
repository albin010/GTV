package com.vehicle.servicecenter.dto.dtores;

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
}