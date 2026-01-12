package com.shodrone.usermanagement.application;

import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

/**
 * Controller for toggling the status of users within the Shodrone application.
 * This controller provides functionality to activate or deactivate users,
 * as well as retrieve a list of all users.
 *
 * It ensures that the actions are only performed by users with appropriate
 * roles, specifically ADMIN or POWER_USER, as authorized by the system.
 *
 * <p>It provides the following actions:</p>
 * <ul>
 *     <li>Retrieve all users.</li>
 *     <li>Deactivate a user.</li>
 *     <li>Activate a user.</li>
 * </ul>
 */
@UseCaseController
public class ToggleUserStatusController {

    /** Authorization service for checking user permissions. */
    private final AuthorizationService authz = AuthzRegistry.authorizationService();

    /** User management service for performing actions on users. */
    private final UserManagementService userSvc = AuthzRegistry.userService();

    /**
     * Retrieves all users from the system.
     * This method ensures that the user performing the action has either
     * the ADMIN or POWER_USER role.
     *
     * @return an iterable collection of all users
     */
    public Iterable<SystemUser> allUsers() {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
        return userSvc.allUsers(); // Assumes the service provides this method
    }

    /**
     * Deactivates a user in the system.
     * Only users with ADMIN or POWER_USER roles are allowed to deactivate other users.
     *
     * @param user the system user to deactivate
     * @return the deactivated user
     */
    public SystemUser deactivateUser(SystemUser user) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
        return userSvc.deactivateUser(user);
    }

    /**
     * Activates a previously deactivated user.
     * Only users with ADMIN or POWER_USER roles are allowed to activate other users.
     *
     * @param user the system user to activate
     * @return the activated user
     */
    public SystemUser activateUser(SystemUser user) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
        return userSvc.activateUser(user);
    }
}
