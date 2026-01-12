package com.shodrone.presentation.drones;

import com.shodrone.dronemanagement.dto.MaintenanceTypeDTO;
import eapli.framework.visitor.Visitor;

public class MaintenanceTypePrinter implements Visitor<MaintenanceTypeDTO> {
    @Override
    public void visit(final MaintenanceTypeDTO visitee) {
        String description = !(visitee.getDescription().isEmpty() || visitee.getDescription().isBlank()) ? visitee.getDescription() : "No description provided";
        System.out.printf("%-20s%-40s%-10s", visitee.getName(), description, visitee.getResetsUsageTime());
    }
}
