package com.shodrone.presentation.drones;

import eapli.framework.actions.Action;

public class ListMaintenanceHistoryAction implements Action {
    @Override
    public boolean execute() {
        return new ListMaintenanceHistoryUI().show();
    }
}