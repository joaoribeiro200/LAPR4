package com.shodrone.common.authz;

import eapli.framework.infrastructure.authz.domain.model.Role;

public interface CredentialHandler {
    /**
     * Authenticates a user with the given credentials and roles.
     *
     * @param username the username to authenticate
     * @param password the password to authenticate
     * @param roles the roles required for authentication
     * @return true if authentication is successful, false otherwise
     */
    boolean authenticated(String username, String password, Role... roles);
}
