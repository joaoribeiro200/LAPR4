package com.shodrone.presentation.ShowProposal;

import eapli.framework.actions.Action;

public class ConfigureDronesInProposalAction implements Action {

    @Override
    public boolean execute() {
        return new ConfigureProposalDronesUI().show();
    }

}


