package com.shodrone.dronemanagement.application;

import com.shodrone.dronemanagement.domain.MaintenanceType;
import com.shodrone.dronemanagement.dto.MaintenanceTypeDTO;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

@UseCaseController
public class EditMaintenanceTypeController {
    private final EditMaintenanceTypeService service;

    public EditMaintenanceTypeController() {
        this.service = new EditMaintenanceTypeService(
                AuthzRegistry.authorizationService(),
                PersistenceContext.repositories().maintenanceTypes(),
                PersistenceContext.repositories().drones()
        );
    }

    public boolean canEditMaintenanceType(Long maintenanceTypeId) {
        return service.canEditMaintenanceType(maintenanceTypeId);
    }

    public MaintenanceTypeDTO editMaintenanceType(Long maintenanceTypeId,
                                                  String newName,
                                                  String newDescription,
                                                  Boolean newResetsUsageTime) {
        MaintenanceType updatedType = service.editMaintenanceType(
                maintenanceTypeId, newName, newDescription, newResetsUsageTime);
        return updatedType.toDTO();
    }

    public void deleteMaintenanceType(Long maintenanceTypeId) {
        service.deleteMaintenanceType(maintenanceTypeId);
    }
}