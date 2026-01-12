package com.shodrone.presentation.drones;

import eapli.framework.actions.Action;

public class ListDroneModelsAction implements Action {
    public boolean execute() { return new ListDroneModelsUI().show();}
}
