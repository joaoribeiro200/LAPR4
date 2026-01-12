package com.shodrone.dronemanagement.dto;

import eapli.framework.representations.dto.DTO;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Map;
import java.util.Set;

/**
 * DTO para DroneModel.
 */
@DTO
@Data
public class DroneModelDTO {
    private Long id;
    private String modelName;
    private String manufacturer;
    private Set<String> supportedLanguages;
    private Map<Double, Double> windToleranceProfile;
    private int maintenanceThresholdMinutes;

    public DroneModelDTO(final String modelName, final String manufacturer,
                         final Set<String> langs, final Map<Double, Double> windMap, final int maintenanceThresholdMinutes) {
        this.modelName = modelName;
        this.manufacturer = manufacturer;
        this.supportedLanguages = langs;
        this.windToleranceProfile = windMap;
        this.maintenanceThresholdMinutes = maintenanceThresholdMinutes;
    }

    public DroneModelDTO(final Long id, final String modelName, final String manufacturer,
                         final Set<String> langs, final Map<Double, Double> windMap, final int maintenanceThresholdMinutes) {
        this(modelName, manufacturer, langs, windMap, maintenanceThresholdMinutes);
        this.id = id;
    }

    @Override
    public String toString() {
        return "DroneModelDTO{" +
                "id=" + id +
                ", modelName='" + modelName + '\'' +
                ", manufacturer='" + manufacturer + '\'' +
                ", supportedLanguages=" + supportedLanguages +
                ", windToleranceProfile=" + windToleranceProfile +
                ", maintenanceThresholdMinutes=" + maintenanceThresholdMinutes +
                '}';
    }
}