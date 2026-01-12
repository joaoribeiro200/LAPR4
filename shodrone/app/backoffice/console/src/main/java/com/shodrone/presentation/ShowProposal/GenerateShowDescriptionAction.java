package com.shodrone.presentation.ShowProposal;

import eapli.framework.actions.Action;

public class GenerateShowDescriptionAction implements Action {
    @Override
    public boolean execute() {
        return new GenerateShowDescriptionUI().show();
    }
} 