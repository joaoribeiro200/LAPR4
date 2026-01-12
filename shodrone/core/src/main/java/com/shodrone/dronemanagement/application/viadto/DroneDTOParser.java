package com.shodrone.dronemanagement.application.viadto;

import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.domain.SerialNumber;
import com.shodrone.dronemanagement.dto.DroneDTO;
import com.shodrone.dronemanagement.repositories.DroneModelRepository;
import eapli.framework.representations.dto.DTOParser;

public class DroneDTOParser implements DTOParser<DroneDTO, Drone> {

    private final DroneModelRepository modelRepository;

    public DroneDTOParser(final DroneModelRepository modelRepository) {
        this.modelRepository = modelRepository;
    }

    @Override
    public Drone valueOf(final DroneDTO dto) {
        String modelName = dto.getModelName();
        DroneModel model = modelRepository.findByName(modelName)
                .orElseThrow(() -> new IllegalArgumentException(
                        "DroneModel not found with name: " + modelName));

        final SerialNumber sn = SerialNumber.valueOf(dto.getSerialNumber());
        return new Drone(sn, model);

    }
}