package com.shodrone.dronemanagement.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import eapli.framework.representations.dto.DTO;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;
@DTO
@Data
public class DroneDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;

    @JsonProperty
    private final String serialNumber;

    @JsonProperty
    private final String modelName;

    private final String status;

    private final int currentUsageTime;

    public DroneDTO(final String serialNumber, final String modelName, final String status, final int currentUsageTime) {
        this.serialNumber = serialNumber;
        this.modelName = modelName;
        this.status = status;
        this.currentUsageTime = currentUsageTime;
    }

    public DroneDTO(final Long id, final String serialNumber, final String modelName, final String status, final int currentUsageTime) {
        this.id = id;
        this.serialNumber = serialNumber;
        this.modelName = modelName;
        this.status = status;
        this.currentUsageTime = currentUsageTime;
    }

    @Override
    public String toString() {
        return "DroneDTO{" +
                "id=" + id +
                ", serialNumber='" + serialNumber + '\'' +
                ", modelName='" + modelName + '\'' +
                ", status='" + status + '\'' +
                ", currentUsageTime='" + currentUsageTime + '\'' +
                '}';
    }
}