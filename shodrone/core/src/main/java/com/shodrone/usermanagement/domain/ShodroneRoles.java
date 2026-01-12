package com.shodrone.usermanagement.domain;

import eapli.framework.infrastructure.authz.domain.model.Role;

/**
 * This class defines the roles available in the Shodrone application.
 * The roles represent different user types and access levels within the system.
 * These roles are used for authorization purposes, controlling what each user
 * is allowed to do within the application.
 *
 * Roles include:
 * <ul>
 *     <li>POWER_USER</li>
 *     <li>ADMIN</li>
 *     <li>USER</li>
 *     <li>DRONE_TECH</li>
 *     <li>CRM_COLLABORATOR</li>
 *     <li>CUSTOMER_REPRESENTATIVE</li>
 * </ul>
 *
 * The class also provides a method to return a list of roles that are not associated with
 * a regular user, for specific authorization checks.
 */
public class ShodroneRoles {

    /** Role representing a power user with high-level permissions. */
    public static final Role POWER_USER = Role.valueOf("POWER_USER");

    /** Role representing an admin user with administrative access. */
    public static final Role ADMIN = Role.valueOf("ADMIN");

    /** Role representing a regular user with basic access permissions. */
    public static final Role USER = Role.valueOf("USER");

    /** Role for drone technicians with access to technical systems. */
    public static final Role DRONE_TECH = Role.valueOf("DRONE TECH");

    /** Role for CRM collaborators who work with customer relationship management. */
    public static final Role CRM_COLLABORATOR = Role.valueOf("CRM COLLABORATOR");

    /** Role for customer representatives who manage customer interactions. */
    public static final Role REPRESENTATIVE = Role.valueOf("CUSTOMER REPRESENTATIVE");

    /** Role for CRM Manager who work with customer relationship management. */
    public static final Role CRM_MANAGER = Role.valueOf("CRM MANAGER");

    /** Role for Show designer who work with design magement */
    public static final Role SHOW_DESIGNER = Role.valueOf("SHOW DESIGNER");
    /** Role representing a power user with high-level permissions. */
    public static final Role CUSTOMER = Role.valueOf("CUSTOMER");

    /**
     * Returns an array of roles that are considered non-user roles,
     * typically assigned to users with elevated access.
     *
     * @return an array of roles for non-user accounts
     */
    public static Role[] nonUserValues() {
        return new Role[] { ADMIN, POWER_USER, DRONE_TECH, CRM_COLLABORATOR, REPRESENTATIVE, SHOW_DESIGNER };
    }
}
