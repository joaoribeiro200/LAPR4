package com.shodrone.presentation.users;

import eapli.framework.actions.Action;

/**
 * {@code ListUsersAction} is an implementation of the {@link Action} interface
 * responsible for initiating the user interface to list all existing users.
 *
 * <p>This action delegates the task to the {@link ListUsersUI} class by invoking
 * its {@code show()} method, which handles displaying the user list.</p>
 */
public class ListUsersAction implements Action {

    /**
     * Executes the action to list users by invoking the {@link ListUsersUI#show()} method.
     *
     * @return {@code true} if the user listing process completed successfully, {@code false} otherwise
     */
    @Override
    public boolean execute() {
        return new ListUsersUI().show();
    }
}
