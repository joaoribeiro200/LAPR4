package com.shodrone.presentation.customer;

import eapli.framework.actions.Action;

public class RegisterCustomerRepresentativeAction implements Action {
    @Override
    public boolean execute() {
        return new RegisterCustomerRepresentativeUI().show();
    }
}
