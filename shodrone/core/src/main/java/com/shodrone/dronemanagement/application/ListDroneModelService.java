package com.shodrone.dronemanagement.application;

import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.repositories.DroneModelRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.application.ApplicationService;
import eapli.framework.infrastructure.authz.application.AuthorizationService;


@ApplicationService
public class ListDroneModelService {
    private final AuthorizationService authz;
    private final DroneModelRepository repository;

    public ListDroneModelService(final AuthorizationService authz, final DroneModelRepository repository) {
        this.authz = authz;
        this.repository = repository;
    }

    public Iterable<DroneModel> allDroneModels() {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.DRONE_TECH, ShodroneRoles.POWER_USER, ShodroneRoles.ADMIN);

        return repository.findAll();
    }

}
