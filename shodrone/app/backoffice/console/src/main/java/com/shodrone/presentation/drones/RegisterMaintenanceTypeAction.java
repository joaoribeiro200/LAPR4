package com.shodrone.presentation.drones;

import eapli.framework.actions.Action;

public class RegisterMaintenanceTypeAction implements Action {
    @Override
    public boolean execute() {return new RegisterMaintenanceTypeUI().show();}
}
