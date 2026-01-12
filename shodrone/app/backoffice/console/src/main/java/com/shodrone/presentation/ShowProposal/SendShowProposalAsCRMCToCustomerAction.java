package com.shodrone.presentation.ShowProposal;

import eapli.framework.actions.Action;


public class SendShowProposalAsCRMCToCustomerAction implements Action {
    @Override
    public boolean execute() {
        return new SendShowProposalAsCRMCToCustomerUI().show();
    }
}
