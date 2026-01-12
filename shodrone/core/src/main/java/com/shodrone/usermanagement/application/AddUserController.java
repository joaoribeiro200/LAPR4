package com.shodrone.usermanagement.application;

import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.time.util.CurrentTimeCalendars;

import java.util.Calendar;
import java.util.Set;

/**
 * Controller class for adding new users in the Shodrone system.
 * <p>
 * This class manages the logic for adding users, ensuring that only users with the appropriate permissions
 * (either a Power User or Admin) can create new users. It also provides methods to retrieve available RoleTypes.
 * </p>
 */
@UseCaseController
public class AddUserController {

    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final UserManagementService userSvc = AuthzRegistry.userService();

    /**
     * Retrieves all available non-user RoleTypes that can be assigned to new users.
     *
     * @return an array of RoleTypes that are available for assignment to users.
     */
    public Role[] getRoleTypes() {
        return ShodroneRoles.nonUserValues();
    }

    /**
     * Adds a new user to the system with the provided user information and roles.
     * This method ensures that only authenticated users with appropriate roles can create new users.
     *
     * @param username  the username of the new user to be created.
     * @param password  the password for the new user.
     * @param firstName the first name of the new user.
     * @param lastName  the last name of the new user.
     * @param email     the email address of the new user.
     * @param roles     the roles assigned to the new user.
     * @param createdOn the creation date and time of the new user.
     * @return the newly created SystemUser object.
     * @throws IllegalArgumentException if the authenticated user doesn't have the necessary roles to create a user.
     */
    public SystemUser addUser(final String username, final String password, final String firstName,
                              final String lastName,
                              final String email, final Set<Role> roles, final Calendar createdOn) {
        // Ensure that the current user has the necessary roles to add a new user
        // Call the UserService to register the new user
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.POWER_USER, ShodroneRoles.ADMIN);

        return userSvc.registerNewUser(username, password, firstName, lastName, email, roles, createdOn);
    }

    /**
     * Adds a new user to the system with the provided user information and roles.
     * This method uses the current date and time for user creation.
     *
     * @param username  the username of the new user to be created.
     * @param password  the password for the new user.
     * @param firstName the first name of the new user.
     * @param lastName  the last name of the new user.
     * @param email     the email address of the new user.
     * @param roles     the roles assigned to the new user.
     * @return the newly created SystemUser object.
     */
    public SystemUser addUser(final String username, final String password, final String firstName,
                              final String lastName,
                              final String email, final Set<Role> roles) {
        // Call the other addUser method, passing the current time as the creation time
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.POWER_USER, ShodroneRoles.ADMIN);

        return addUser(username, password, firstName, lastName, email, roles, CurrentTimeCalendars.now());
    }
}
