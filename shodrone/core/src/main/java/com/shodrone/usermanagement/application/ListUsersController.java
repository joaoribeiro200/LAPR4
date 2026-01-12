package com.shodrone.usermanagement.application;

import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;

import java.util.Optional;

/**
 * Controller for listing users and retrieving user details in the Shodrone system.
 * <p>
 * This class provides methods to list all users and find a specific user by their username.
 * It ensures that only users with the required roles (Power User or Admin) can access the user list.
 * </p>
 */
@UseCaseController
public class ListUsersController {

    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final UserManagementService userSvc = AuthzRegistry.userService();

    /**
     * Retrieves all users from the system.
     * <p>
     * This method ensures that only authenticated users with roles of Power User or Admin
     * are allowed to retrieve the list of all users.
     * </p>
     *
     * @return an iterable list of all users in the system.
     * @throws IllegalStateException if the current user is not authorized to list users.
     */
    public Iterable<SystemUser> allUsers() {
        // Ensure the current user has the required roles to view all users
        // Return the list of all users from the UserService
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.POWER_USER, ShodroneRoles.ADMIN);
        return userSvc.allUsers();

    }

    /**
     * Finds a user in the system by their username.
     *
     * @param u the username of the user to be found.
     * @return an Optional containing the SystemUser if found, otherwise an empty Optional.
     * @throws IllegalStateException if the current user is not authorized to view user details.
     */
    public Optional<SystemUser> find(final Username u) {
        // Attempt to find a user by their username using the UserService
        return userSvc.userOfIdentity(u);
    }
}
