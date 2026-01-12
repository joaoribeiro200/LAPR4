package com.shodrone.presentation.drones;

import eapli.framework.actions.Action;

public class ListDronesAction implements Action {

    @Override
    public boolean execute() {
        return new ListDronesUI().show();
    }
}