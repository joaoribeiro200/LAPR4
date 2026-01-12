package com.shodrone;

import eapli.framework.domain.repositories.ConcurrencyException;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.infrastructure.authz.application.AuthenticationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 
 * User Interface for the password change action.
 * This class provides a UI for the user to change their password.
 * It interacts with the AuthenticationService to perform the password change.
 *
 */
public class ChangePasswordUI extends AbstractUI {

    private static final Logger LOGGER = Logger.getLogger(ChangePasswordUI.class.getName());
    private final AuthenticationService authenticationService = AuthzRegistry.authenticationService();

    /**
     * Displays the change password UI and handles the logic for changing the password.
     *
     * @return true if password change was successful, false otherwise
     */
    @Override
    protected boolean doShow() {
        final String oldPassword = Console.readLine("Old Password:");
        final String newPassword = Console.readLine("New Password:");

        // Simple validation to check that the passwords are not empty
        if (oldPassword.isEmpty() || newPassword.isEmpty()) {
            System.out.println("Passwords cannot be empty.");
            return false;
        }

        try {
            boolean passwordChanged = changePassword(oldPassword, newPassword);
            if (passwordChanged) {
                System.out.println("Password successfully changed.");
                return true;
            } else {
                System.out.println("Invalid authentication. Could not change password.");
                return false;
            }
        } catch (ConcurrencyException | IntegrityViolationException e) {
            System.out.println("An error has occurred: " + e.getLocalizedMessage());
            LOGGER.log(Level.SEVERE, "Error changing password", e);
            return false;
        }
    }

    /**
     * Changes the user's password using the AuthenticationService.
     *
     * @param oldPassword the current password of the user
     * @param newPassword the new password to set for the user
     * @return true if the password was successfully changed, false otherwise
     * @throws ConcurrencyException if there is a concurrency issue
     * @throws IntegrityViolationException if there is an integrity violation during the change
     */
    private boolean changePassword(String oldPassword, String newPassword)
            throws ConcurrencyException, IntegrityViolationException {
        return authenticationService.changePassword(oldPassword, newPassword);
    }

    /**
     * Returns the title of the UI.
     *
     * @return the title of the change password UI
     */
    @Override
    public String headline() {
        return "Change Password";
    }
}
