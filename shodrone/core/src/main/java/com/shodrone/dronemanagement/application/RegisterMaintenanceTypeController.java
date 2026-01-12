package com.shodrone.dronemanagement.application;

import com.shodrone.dronemanagement.domain.MaintenanceType;
import com.shodrone.dronemanagement.repositories.MaintenanceTypeRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

@UseCaseController
public class RegisterMaintenanceTypeController {

    private final AuthorizationService authz;
    private final MaintenanceTypeRepository repository;

    public RegisterMaintenanceTypeController(AuthorizationService authz, MaintenanceTypeRepository repository) {
        this.authz = authz;
        this.repository = repository;
    }

    public MaintenanceType registerMaintenanceType(String name, String description, Boolean resetsUsageTime) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.POWER_USER, ShodroneRoles.DRONE_TECH);

        // Create a new MaintenanceType instance
        MaintenanceType maintenanceType = new MaintenanceType(name, description, resetsUsageTime);

        // Save the maintenance type to the repository
        return repository.save(maintenanceType);

    }
}
