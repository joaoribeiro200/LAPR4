package com.shodrone.presentation.drones;

import eapli.framework.actions.Action;

public class ListDronesNeedingPreventiveMaintenanceAction implements Action {
    @Override
    public boolean execute() {
        return new ListDronesNeedingPreventiveMaintenanceUI().show();
    }
}
