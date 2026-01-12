package com.shodrone.presentation.drones;

import eapli.framework.actions.Action;

public class AddDroneToInventoryAction implements Action {
    public boolean execute() { return new AddDroneToInventoryUI().show();}
}
