package com.shodrone.usermanagement.domain;

import eapli.framework.infrastructure.authz.domain.model.Role;

public class CustomerRoles {

    /** Role representing a power user with high-level permissions. */
    public static final Role POWER_USER = Role.valueOf("POWER_USER");


    /** Role representing a regular user with basic access permissions. */
    public static final Role USER = Role.valueOf("USER");


    /** Role for customer representatives who manage customer interactions. */
    public static final Role REPRESENTATIVE = Role.valueOf("CUSTOMER REPRESENTATIVE");



    /**
     * Returns an array of roles that are considered non-user roles,
     * typically assigned to users with elevated access.
     *
     * @return an array of roles for non-user accounts
     */
    public static Role[] nonUserValues() {
        return new Role[] { POWER_USER, REPRESENTATIVE};
    }
}
