package com.shodrone.presentation.users;

import com.shodrone.usermanagement.application.ListUsersController;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.presentation.console.AbstractListUI;
import eapli.framework.visitor.Visitor;

/**
 * {@code ListUsersUI} is a user interface class that extends {@link AbstractListUI}
 * to provide a console-based listing of system users.
 *
 * <p>It uses {@link ListUsersController} to retrieve the list of users and
 * {@link SystemUserPrinter} to render each user.</p>
 */
@SuppressWarnings({ "squid:S106" }) // Suppresses warning for use of System.out
public class ListUsersUI extends AbstractListUI<SystemUser> {

    private final ListUsersController theController;

    /**
     * Constructs a new {@code ListUsersUI} with a default {@link ListUsersController}.
     */
    public ListUsersUI() {
        this.theController = new ListUsersController();
    }

    /**
     * Provides the headline/title displayed at the top of the user list.
     *
     * @return the headline string
     */
    @Override
    public String headline() {
        return "List Users";
    }

    /**
     * Message displayed when there are no users to list.
     *
     * @return the empty message string
     */
    @Override
    protected String emptyMessage() {
        return "No data.";
    }

    /**
     * Retrieves the iterable collection of {@link SystemUser} objects to display.
     *
     * @return an iterable of users
     */
    @Override
    protected Iterable<SystemUser> elements() {
        return theController.allUsers();
    }

    /**
     * Returns the visitor responsible for printing each {@link SystemUser}.
     *
     * @return a {@link Visitor} instance
     */
    @Override
    protected Visitor<SystemUser> elementPrinter() {
        return new SystemUserPrinter();
    }

    /**
     * Returns the singular name of the element type listed.
     *
     * @return the element name string
     */
    @Override
    protected String elementName() {
        return "User";
    }

    /**
     * Provides the formatted header string for the user list table.
     *
     * @return the list header string
     */
    @Override
    protected String listHeader() {
        return String.format("%-10s%-30s%-30s%-30s", "USERNAME", "F. NAME", "L. NAME", "ROLES");
    }

}
