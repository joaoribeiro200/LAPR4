package com.shodrone.dronemanagement.dto;

import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.representations.dto.DTO;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@DTO
@Data
@AllArgsConstructor
public class RecordMaintenanceDTO {
    public final Long  logId;
    public final Long droneId;
    public final Long maintenanceTypeId;
    public final int actualSessionTimeMinutes;
    public final LocalDateTime recordedAt;
    public final String description;
    public final String username;
}
