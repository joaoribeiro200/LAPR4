package com.shodrone.presentation.users;

import eapli.framework.actions.Action;

/**
 * {@code AddUserAction} is an implementation of the {@link Action} interface
 * responsible for triggering the user interface that handles adding a new user.
 *
 * <p>This action delegates the process to the {@link AddUserUI} class, invoking its
 * {@code show()} method to present the UI and execute the user addition workflow.
 * </p>
 */
public class AddUserAction implements Action {

    /**
     * Executes the action to add a user by invoking the {@link AddUserUI#show()} method.
     *
     * @return {@code true} if the user addition process was successful, {@code false} otherwise
     */
    @Override
    public boolean execute() {
        return new AddUserUI().show();
    }
}
