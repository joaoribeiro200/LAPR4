package com.shodrone;

import eapli.framework.actions.Action;

/**
 * Menu action for user logout.
 * This action triggers the logout process, displaying the logout user interface (UI)
 * and executing the necessary steps to log the user out of the system.
 *
 * It interacts with the LogoutUI class to display the logout confirmation or any related actions.
 *
 */
public class LogoutAction implements Action {

    /**
     * Executes the logout action.
     * This method triggers the logout UI to display the logout confirmation and proceeds with the logout process.
     *
     * @return true if the logout was successful; false otherwise
     */
    @Override
    public boolean execute() {
        return new LogoutUI().show();
    }
}
