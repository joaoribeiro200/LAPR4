package com.shodrone.dronemanagement.application;

import com.shodrone.dronemanagement.application.viadto.DroneModelDTOParser;
import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.dto.DroneModelDTO;
import com.shodrone.dronemanagement.repositories.DroneModelRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

/**
 * Controller responsável pelo registro e consulta de DroneModel via DTO.
 */
@UseCaseController
public class RegisterDroneModelController {

    private final AuthorizationService authz;
    private final DroneModelRepository repository;
    private final DroneModelDTOParser parser = new DroneModelDTOParser();

    public RegisterDroneModelController(AuthorizationService authz, DroneModelRepository repository) {
        this.authz = authz;
        this.repository = repository;}


    public DroneModelDTO registerDroneModel(final DroneModelDTO dto) {
        // ⇨ Validate required fields
        if (dto.getModelName() == null || dto.getModelName().isBlank()) {
            throw new IllegalArgumentException("Model name must not be empty");
        }
        if (dto.getSupportedLanguages() == null || dto.getSupportedLanguages().isEmpty()) {
            throw new IllegalArgumentException("At least one programming language must be provided");
        }

        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.DRONE_TECH,
                ShodroneRoles.POWER_USER,
                ShodroneRoles.ADMIN);

        repository.findByName(dto.getModelName())
                .ifPresent(existing -> {
                    throw new IntegrityViolationException(
                            "A DroneModel with name '" + dto.getModelName() + "' already exists"
                    );
                });

        final DroneModel entity = parser.valueOf(dto);
        final DroneModel saved   = repository.save(entity);
        return saved.toDTO();
    }



}