package com.shodrone.dronemanagement.application;

import com.shodrone.dronemanagement.dto.MaintenanceTypeDTO;
import eapli.framework.application.UseCaseController;

@UseCaseController
public class ListMaintenanceTypeController {

    private final ListMaintenanceTypeService svc = new ListMaintenanceTypeService();

    public Iterable<MaintenanceTypeDTO> listMaintenanceTypes() {
        return svc.allMaintenanceTypes();
    }
}

