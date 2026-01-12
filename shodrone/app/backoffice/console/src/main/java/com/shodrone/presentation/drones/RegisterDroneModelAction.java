package com.shodrone.presentation.drones;

import eapli.framework.actions.Action;

public class RegisterDroneModelAction implements Action {
    @Override
    public boolean execute() { return new RegisterDroneModelUI().show();}
}
