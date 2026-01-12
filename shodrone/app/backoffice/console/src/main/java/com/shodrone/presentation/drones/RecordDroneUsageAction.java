package com.shodrone.presentation.drones;

import eapli.framework.actions.Action;

public class RecordDroneUsageAction implements Action {
    @Override
    public boolean execute() {
        return new RecordDroneUsageUI().show();
    }
}
