
package com.shodrone.presentation.ShowRequest;

import eapli.framework.actions.Action;

public class ListShowRequestsAction implements Action {
    @Override
    public boolean execute() {
        return new ListShowRequestsUI().show();
    }
}