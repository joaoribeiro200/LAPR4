package com.shodrone.presentation.ShowProposal;

import eapli.framework.actions.Action;

public class AddFigureToShowProposalAction implements Action {

    @Override
    public boolean execute() {
        // Idealmente, verificar permissões aqui, ex:
        // AuthzRegistry.authorizationService().ensureAuthenticatedUserHasAnyOf(CRM_COLLABORATOR_ROLE);
        return new AddFigureToShowProposalUI().show();
    }
}