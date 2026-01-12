package com.shodrone.presentation.customer;

import eapli.framework.actions.Action;

public class AddCustomerRepresentativeAction implements Action {
    @Override
    public boolean execute() {
        return new AddCustomerRepresentativeUI().show();
    }
}
