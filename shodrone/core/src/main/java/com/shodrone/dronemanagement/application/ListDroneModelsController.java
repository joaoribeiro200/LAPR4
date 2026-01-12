package com.shodrone.dronemanagement.application;

import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.dto.DroneModelDTO;
import com.shodrone.dronemanagement.repositories.DroneModelRepository;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

import java.util.ArrayList;
import java.util.List;

public class ListDroneModelsController {
    private final AuthorizationService authz;
    private final ListDroneModelService service;

    public ListDroneModelsController(final AuthorizationService authz, final DroneModelRepository repository) {
        this.authz = authz;
        this.service = new ListDroneModelService(this.authz, repository);
    }

    public Iterable<DroneModelDTO> allDroneModels() {
        authz.ensureAuthenticatedUserHasAnyOf(
                com.shodrone.usermanagement.domain.ShodroneRoles.POWER_USER,
                com.shodrone.usermanagement.domain.ShodroneRoles.DRONE_TECH,
                com.shodrone.usermanagement.domain.ShodroneRoles.ADMIN,
                com.shodrone.usermanagement.domain.ShodroneRoles.CRM_COLLABORATOR
        );

        final List<DroneModelDTO> dtos = new ArrayList<>();
        service.allDroneModels().forEach((DroneModel model) ->
                dtos.add(model.toDTO())
        );

        return dtos;
    }
}
