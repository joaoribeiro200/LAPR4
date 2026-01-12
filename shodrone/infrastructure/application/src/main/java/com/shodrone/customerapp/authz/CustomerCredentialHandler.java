package com.shodrone.customerapp.authz;

import auth.ClientAuthService;
import com.shodrone.common.authz.CredentialHandler;
import eapli.framework.infrastructure.authz.domain.model.Role;

public class CustomerCredentialHandler implements CredentialHandler {
    private static ClientAuthService authService; // Make it static to maintain connection across UI interactions

    public CustomerCredentialHandler() {
        if (authService == null) {
            authService = new ClientAuthService();
        }
    }

    @Override
    public boolean authenticated(String username, String password, Role... roles) {
        if (!authService.authenticate(username, password)) {
            return false;
        }

        // If specific roles are required
        // to include role validation on the server side
        if (roles == null || roles.length == 0) {
            return true; // No specific roles required, authentication is sufficient
        }

        return true;
    }

    // Provide access to the auth service for other parts of the application
    public static ClientAuthService getAuthService() {
        return authService;
    }

    // Method to cleanup when application closes
    public static void cleanup() {
        if (authService != null) {
            authService.logout();
        }
    }
}