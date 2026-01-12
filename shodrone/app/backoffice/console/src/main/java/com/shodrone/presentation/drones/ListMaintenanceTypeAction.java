package com.shodrone.presentation.drones;

import eapli.framework.actions.Action;

public class ListMaintenanceTypeAction implements Action {
    @Override
    public boolean execute() {
        return new ListMaintenanceTypeUI().show();
    }
}
