package com.shodrone.usermanagement.domain;

import eapli.framework.infrastructure.authz.domain.model.PlainTextEncoder;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.SystemUserBuilder;
import eapli.framework.util.Utility;

/**
 * A utility class that provides a helper method for creating a {@link SystemUserBuilder}.
 * This builder can be used to construct {@link SystemUser} objects while enforcing the
 * custom password policy defined in {@link ShodronePasswordPolicy}.
 *
 * This class is designed to be used as a utility, ensuring that all the necessary
 * components for user creation (e.g., password policy, encoder) are included by default.
 *
 */
@Utility
public class UserBuilderHelper {

    /**
     * Private constructor to prevent instantiation, as this is a utility class.
     */
    private UserBuilderHelper() {
        // Ensure utility class cannot be instantiated.
    }

    /**
     * Provides a configured instance of {@link SystemUserBuilder} with the necessary
     * password policy and encoder.
     *
     * This builder can be used to construct a {@link SystemUser} with custom attributes
     * like username, password, roles, etc., while enforcing the password policy and encoding.
     *
     * @return a configured instance of {@link SystemUserBuilder}
     */
    public static SystemUserBuilder builder() {
        return new SystemUserBuilder(new ShodronePasswordPolicy(), new PlainTextEncoder());
    }
}
