package com.shodrone.presentation.drones;

import eapli.framework.actions.Action;

public class RemoveDroneFromInventoryAction implements Action {

    @Override
    public boolean execute() {
        return new RemoveDroneFromInventoryUI().show();
    }
}