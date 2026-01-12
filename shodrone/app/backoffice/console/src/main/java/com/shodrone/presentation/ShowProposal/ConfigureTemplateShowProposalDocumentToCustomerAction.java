package com.shodrone.presentation.ShowProposal;

import eapli.framework.actions.Action;

public class ConfigureTemplateShowProposalDocumentToCustomerAction implements Action {
    @Override
    public boolean execute() {
        return new ConfigureTemplateShowProposalDocumentToCustomerUI().show();
    }
}
