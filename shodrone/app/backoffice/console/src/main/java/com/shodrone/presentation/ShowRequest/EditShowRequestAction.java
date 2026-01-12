package com.shodrone.presentation.ShowRequest;

import eapli.framework.actions.Action;

public class EditShowRequestAction implements Action {
    @Override
    public boolean execute() {
        return new EditShowRequestUI().show();
    }
}