package com.shodrone.presentation.drones;

import eapli.framework.actions.Action;

public class AddMaintenanceRecordToDroneAction implements Action {
    @Override
    public boolean execute() {
        return new AddMaintenanceRecordToDroneUI().show();
    }
}
