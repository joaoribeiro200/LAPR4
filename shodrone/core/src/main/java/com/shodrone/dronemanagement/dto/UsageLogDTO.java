package com.shodrone.dronemanagement.dto;

import eapli.framework.representations.dto.DTO;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@DTO
@Data
@AllArgsConstructor
public class UsageLogDTO {
    public final Long logId;
    public final Long droneId;
    public final LocalDateTime recordedAt;
    public final int minutesUsed;
    public final String description;
}
