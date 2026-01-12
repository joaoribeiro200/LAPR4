package com.shodrone.dronemanagement.application;

import com.shodrone.dronemanagement.application.viadto.DroneDTOParser;
import com.shodrone.dronemanagement.application.viadto.DroneModelDTOParser;
import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.dto.DroneDTO;
import com.shodrone.dronemanagement.repositories.DroneModelRepository;
import com.shodrone.dronemanagement.repositories.DroneRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

/**
 * Controller responsável pelo registro e consulta de DroneModel via DTO.
 */
@UseCaseController
public class AddDroneToInvetoryController {

    private final AuthorizationService authz;
    private final DroneModelRepository modelRepository;
    private final DroneRepository droneRepository;
    private final DroneDTOParser parser;

    public AddDroneToInvetoryController(AuthorizationService authz, DroneModelRepository modelRepository, DroneRepository droneRepository) {
        this.authz = authz;
        this.modelRepository = modelRepository;
        this.droneRepository = droneRepository;
        this.parser = new DroneDTOParser(this.modelRepository);
    }


    public DroneDTO addDroneToInventory(final DroneDTO dto) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.DRONE_TECH, ShodroneRoles.POWER_USER, ShodroneRoles.ADMIN);

        // 1) ensure model exists
        final DroneModel model = modelRepository.findByName(dto.getModelName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Drone model not found: " + dto.getModelName())
                );

        // 2) ensure serial number is unique
        droneRepository.findBySerialNumber(dto.getSerialNumber())
                .ifPresent(existing ->
                        { throw new IllegalArgumentException(
                                "Drone with serial number " + dto.getSerialNumber() + " already exists"
                        );
                        }
                );

        // 3) parse and save
        final Drone entity = parser.valueOf(dto);
        final Drone saved = droneRepository.save(entity);
        return saved.toDTO();
    }


}
