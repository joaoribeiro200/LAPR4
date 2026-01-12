package com.shodrone.presentation.customer;

import eapli.framework.actions.Action;

public class EditCustomerRepresentativeAction implements Action {
    @Override
    public boolean execute() {
        return new EditCustomerRepresentativeUI().show();
    }
}
