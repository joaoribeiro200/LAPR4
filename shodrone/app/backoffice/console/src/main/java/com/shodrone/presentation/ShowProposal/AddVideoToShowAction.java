package com.shodrone.presentation.ShowProposal;

import eapli.framework.actions.Action;

public class AddVideoToShowAction implements Action {

    @Override
    public boolean execute() {
        return new AddVideoToShowUI().show();
    }

}


