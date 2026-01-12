package com.shodrone.presentation.users;

import com.shodrone.usermanagement.application.AddUserController;
import eapli.framework.actions.Actions;
import eapli.framework.actions.menu.Menu;
import eapli.framework.actions.menu.MenuItem;
import eapli.framework.domain.repositories.ConcurrencyException;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.menu.MenuItemRenderer;
import eapli.framework.presentation.console.menu.MenuRenderer;
import eapli.framework.presentation.console.menu.VerticalMenuRenderer;

import java.util.HashSet;
import java.util.Set;

/**
 * UI class for adding a new user to the system via the console interface.
 * Handles input, validation, and submission logic.
 */
public class AddUserUI extends AbstractUI {

    private final AddUserController theController = new AddUserController();

    /**
     * Main method invoked to display the UI and handle user input.
     *
     * @return false always (does not repeat).
     */
    @Override
    protected boolean doShow() {
        final String username = Console.readLine("Username");

        final String password = readValidPassword();

        final String firstName = Console.readLine("First Name");
        final String lastName = Console.readLine("Last Name");
        final String email = Console.readLine("E-Mail");

        final Set<Role> roleTypes = selectRoles();

        try {
            theController.addUser(username, password, firstName, lastName, email, roleTypes);
            System.out.println("✅ User created successfully.");
        } catch (IntegrityViolationException | ConcurrencyException e) {
            System.out.println("❌ That username or email is already in use.");
        } catch (IllegalArgumentException e) {
            System.out.println("❌ Invalid data: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ An unexpected error occurred: " + e.getMessage());
        }

        return false;
    }

    /**
     * Prompts the user for a password until it meets security criteria.
     *
     * @return A validated password string.
     */
    private String readValidPassword() {
        String password;
        while (true) {
            password = Console.readLine("Password");

            if (isValidPassword(password)) {
                break;
            }

            System.out.println("❌ Password does not meet security requirements.");
            System.out.println("➡️ Try a stronger password with at least 8 characters, including uppercase, lowercase, digits, or symbols.");
        }
        return password;
    }

    /**
     * Simple validation for password strength.
     *
     * @param password The password string to check.
     * @return true if valid, false otherwise.
     */
    private boolean isValidPassword(final String password) {
        return password != null && password.length() >= 8
                && password.matches(".*[A-Z].*")
                && password.matches(".*[a-z].*")
                && password.matches(".*[0-9!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*");
    }

    /**
     * Prompts the user to select one or more roles.
     *
     * @return A set of selected roles.
     */
    private Set<Role> selectRoles() {
        final Set<Role> roleTypes = new HashSet<>();
        boolean done = false;

        while (!done) {
            done = showRoles(roleTypes);

            if (roleTypes.isEmpty()) {
                System.out.println("⚠️  You must select at least one role.");
                done = false;
            }
        }

        return roleTypes;
    }

    /**
     * Displays the available roles and allows user selection.
     *
     * @param roleTypes Set where selected roles will be stored.
     * @return true if user finished selection, false to continue.
     */
    private boolean showRoles(final Set<Role> roleTypes) {
        final Menu rolesMenu = buildRolesMenu(roleTypes);
        final MenuRenderer renderer = new VerticalMenuRenderer(rolesMenu, MenuItemRenderer.DEFAULT);
        return renderer.render();
    }

    /**
     * Builds a menu listing available roles.
     *
     * @param roleTypes Set where selected roles will be stored.
     * @return Menu object for rendering.
     */
    private Menu buildRolesMenu(final Set<Role> roleTypes) {
        final Menu rolesMenu = new Menu();
        int counter = 1;

        for (final Role roleType : theController.getRoleTypes()) {
            rolesMenu.addItem(MenuItem.of(counter++, roleType.toString(), () -> {
                if (roleTypes.contains(roleType)) {
                    roleTypes.remove(roleType);
                    System.out.println("➖ Removed role: " + roleType);
                } else {
                    roleTypes.add(roleType);
                    System.out.println("➕ Added role: " + roleType);
                }
                return false;
            }));
        }

        rolesMenu.addItem(MenuItem.of(0, "Finish", Actions.SUCCESS));
        return rolesMenu;
    }

    /**
     * Returns the headline for the UI screen.
     *
     * @return A string with the screen title.
     */
    @Override
    public String headline() {
        return "Add User";
    }
}
