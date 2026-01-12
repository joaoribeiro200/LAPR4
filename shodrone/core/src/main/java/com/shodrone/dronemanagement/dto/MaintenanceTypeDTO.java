package com.shodrone.dronemanagement.dto;

import eapli.framework.representations.dto.DTO;
import lombok.AllArgsConstructor;
import lombok.Data;

@DTO
@Data
@AllArgsConstructor
public class MaintenanceTypeDTO {

    private final Long id;
    private final String name;
    private final String description;
    private final Boolean resetsUsageTime;
}