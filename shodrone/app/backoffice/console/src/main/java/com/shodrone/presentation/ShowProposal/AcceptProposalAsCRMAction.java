package com.shodrone.presentation.ShowProposal;

import eapli.framework.actions.Action;

public class AcceptProposalAsCRMAction implements Action {
    @Override
    public boolean execute() {
        return new AcceptProposalAsCRMUI().show();
    }
}
