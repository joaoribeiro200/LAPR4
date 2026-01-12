package com.shodrone.presentation.users;

import eapli.framework.actions.Action;

/**
 * {@code ToggleUserStatusAction} implements the {@link Action} interface and
 * is responsible for launching the user interface to toggle the status (e.g., active/inactive)
 * of system users.
 *
 * <p>This class delegates the functionality to {@link ToggleUserStatusUI} by calling
 * its {@code show()} method, which handles the actual user interaction.</p>
 */
public class ToggleUserStatusAction implements Action {

    /**
     * Executes the action to toggle the status of a system user.
     *
     * @return {@code true} if the toggle operation was successful; {@code false} otherwise
     */
    @Override
    public boolean execute() {
        return new ToggleUserStatusUI().show();
    }
}
