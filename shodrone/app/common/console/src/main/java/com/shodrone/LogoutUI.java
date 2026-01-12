package com.shodrone;

import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.presentation.console.AbstractUI;

/**
 * User Interface (UI) for logging out the user.
 * This UI clears the user's session and displays a logout confirmation message.
 * It interacts with the AuthorizationService to clear the session and perform the logout action.
 *
 * After logging out, the user is prompted to log in again.
 */
public class LogoutUI extends AbstractUI {

    private final AuthorizationService authz = AuthzRegistry.authorizationService();  // Authorization service to clear the session

    /**
     * Returns the headline message to be displayed in the UI.
     * This message confirms the successful logout and prompts the user to log in again.
     *
     * @return a string with the logout confirmation message
     */
    @Override
    public String headline() {
        return "Logout successful!!\n Make a new Login";
    }

    /**
     * Performs the logout action by clearing the user session.
     * This method calls the AuthorizationService to clear the current session,
     * effectively logging the user out of the system.
     *
     * @return true to indicate that the logout process was executed successfully
     */
    @Override
    protected boolean doShow() {
        authz.clearSession();  // Clears the user session, logging the user out
        return true;  // Returns true to indicate the logout was successful
    }
}
