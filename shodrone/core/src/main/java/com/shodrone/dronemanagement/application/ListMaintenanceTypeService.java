package com.shodrone.dronemanagement.application;

import com.shodrone.dronemanagement.domain.MaintenanceType;
import com.shodrone.dronemanagement.dto.MaintenanceTypeDTO;
import com.shodrone.dronemanagement.repositories.MaintenanceTypeRepository;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.ArrayList;
import java.util.List;

public class ListMaintenanceTypeService {
    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final MaintenanceTypeRepository maintenanceTypeRepository = PersistenceContext.repositories().maintenanceTypes();

    public Iterable<MaintenanceTypeDTO> allMaintenanceTypes() {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.POWER_USER,
                ShodroneRoles.DRONE_TECH);

        final Iterable<MaintenanceType> dishes = this.maintenanceTypeRepository.findAll();

        // transform for the presentation layer
        final List<MaintenanceTypeDTO> ret = new ArrayList<>();
        dishes.forEach(e -> ret.add(e.toDTO()));
        return ret;
    }
}
