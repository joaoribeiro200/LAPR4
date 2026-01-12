package com.shodrone.presentation.drones;

import com.shodrone.dronemanagement.application.ListMaintenanceTypeController;
import com.shodrone.dronemanagement.dto.MaintenanceTypeDTO;
import eapli.framework.presentation.console.AbstractListUI;
import eapli.framework.visitor.Visitor;

public class ListMaintenanceTypeUI extends AbstractListUI<MaintenanceTypeDTO> {

    private final ListMaintenanceTypeController theController = new ListMaintenanceTypeController();

    @Override
    protected Iterable<MaintenanceTypeDTO> elements() {
        return this.theController.listMaintenanceTypes();
    }

    @Override
    protected Visitor<MaintenanceTypeDTO> elementPrinter() {
        return new MaintenanceTypePrinter();
    }

    @Override
    protected String elementName() {
        return "Maintenance Type";
    }

    @Override
    protected String listHeader() {
        return String.format("%-23s%-40s%-10s", "Name", "Description", "Resets Usage Time");
    }

    @Override
    protected String emptyMessage() {
        return "No data.";
    }

    @Override
    public String headline() {
        return "List Maintenance Types";
    }
}

