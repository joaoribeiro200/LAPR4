package com.shodrone.presentation.ShowProposal;

import eapli.framework.actions.Action;

public class ListShowProposalsAction implements Action {
    @Override
    public boolean execute() {
        return new ListShowProposalsUI().show();
    }
}
