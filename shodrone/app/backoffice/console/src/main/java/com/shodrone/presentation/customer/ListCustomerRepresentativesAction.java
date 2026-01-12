package com.shodrone.presentation.customer;

import eapli.framework.actions.Action;

public class ListCustomerRepresentativesAction implements Action {
    @Override
    public boolean execute() {
        return new ListCustomerRepresentativesUI().show();
    }
}
