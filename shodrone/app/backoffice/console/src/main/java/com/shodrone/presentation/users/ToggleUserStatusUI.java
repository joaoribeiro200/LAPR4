package com.shodrone.presentation.users;

import com.shodrone.usermanagement.application.ToggleUserStatusController;
import eapli.framework.domain.repositories.ConcurrencyException;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * {@code ToggleUserStatusUI} is a console-based user interface class that allows an administrator
 * to activate or deactivate a system user.
 *
 * <p>The UI lists all registered users and prompts the user to select one.
 * The selected user's status is toggled accordingly using the
 * {@link ToggleUserStatusController}.</p>
 */
public class ToggleUserStatusUI extends AbstractUI {

    private static final Logger LOGGER = LoggerFactory.getLogger(ToggleUserStatusUI.class);
    private final ToggleUserStatusController controller = new ToggleUserStatusController();

    /**
     * Displays the interface for toggling user status. Prompts the administrator
     * to select a user, and then activates or deactivates the user based on their current status.
     *
     * @return {@code true} if the operation completed (regardless of success), {@code false} if canceled or invalid
     */
    @Override
    protected boolean doShow() {
        final List<SystemUser> users = new ArrayList<>();
        final Iterable<SystemUser> allUsers = controller.allUsers();

        if (!allUsers.iterator().hasNext()) {
            System.out.println("There are no registered users.");
            return false;
        }

        int index = 1;
        System.out.println("SELECT User to toggle status (Activate/Deactivate):\n");
        System.out.printf("%-6s%-10s%-30s%-30s%-15s%n", "Nº", "Username", "First Name", "Last Name", "Status");

        for (SystemUser user : allUsers) {
            users.add(user);
            String status = user.isActive() ? "Active" : "Inactive";
            System.out.printf(
                    "%-6d%-10s%-30s%-30s%-15s%n",
                    index++, user.username(), user.name().firstName(), user.name().lastName(), status
            );
        }

        final int option = Console.readInteger("Enter user nº to toggle status or 0 to cancel: ");
        if (option == 0 || option > users.size()) {
            System.out.println("No valid user selected.");
            return false;
        }

        final SystemUser selectedUser = users.get(option - 1);

        try {
            if (selectedUser.isActive()) {
                controller.deactivateUser(selectedUser);
                System.out.println("✅ User has been deactivated.");
            } else {
                controller.activateUser(selectedUser);
                System.out.println("✅ User has been activated.");
            }
        } catch (IntegrityViolationException | ConcurrencyException ex) {
            LOGGER.error("Error toggling user status", ex);
            System.out.println("❌ Error updating the user. Please try again.");
        }

        return true;
    }

    /**
     * Returns the title/headline of this UI screen.
     *
     * @return a string describing the UI's purpose
     */
    @Override
    public String headline() {
        return "Activate/Deactivate User";
    }
}
