package com.shodrone.presentation.drones;

import eapli.framework.actions.Action;

public class EditMaintenanceTypeAction implements Action {
    public boolean execute() { return new EditMaintenanceTypeUI().show();}
}
