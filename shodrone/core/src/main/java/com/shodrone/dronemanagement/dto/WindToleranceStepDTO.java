package com.shodrone.dronemanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * DTO thats represent a WindToleranceStep.
 */
@Data
@AllArgsConstructor
public class WindToleranceStepDTO {
    private long maxWindSpeed;
    private long toleranceMeters;
}