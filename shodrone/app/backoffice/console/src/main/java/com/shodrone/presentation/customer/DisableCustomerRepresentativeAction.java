package com.shodrone.presentation.customer;

import eapli.framework.actions.Action;

public class DisableCustomerRepresentativeAction implements Action {
    @Override
    public boolean execute() {
        return new DisableCustomerRepresentativeUI().show();
    }
}
