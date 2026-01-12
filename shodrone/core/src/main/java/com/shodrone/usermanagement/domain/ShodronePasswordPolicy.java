package com.shodrone.usermanagement.domain;

import eapli.framework.infrastructure.authz.domain.model.PasswordPolicy;
import eapli.framework.strings.util.StringPredicates;

/**
 *
 * This class enforces a password policy where passwords must be at least 6 characters long,
 * contain at least one digit, and one capital letter.
 * It also provides functionality to determine the strength of a given password.
 *
 * The password strength is categorized into three levels:
 * <ul>
 *     <li>WEAK</li>
 *     <li>GOOD</li>
 *     <li>EXCELLENT</li>
 * </ul>
 *
 */
public class ShodronePasswordPolicy implements PasswordPolicy {

    /**
     * Checks whether the provided password meets the policy requirements.
     * <p>
     * The password must be at least 6 characters long, contain at least one digit,
     * and at least one capital letter.
     * </p>
     *
     * @param rawPassword the password to be checked
     * @return {@code true} if the password meets the policy requirements, otherwise {@code false}
     */
    @Override
    public boolean isSatisfiedBy(final String rawPassword) {
        // Ensure the password is not null or empty
        // Check that the password is at least 6 characters long and contains at least one digit
        if (StringPredicates.isNullOrEmpty(rawPassword) || (rawPassword.length() < 6) || !StringPredicates.containsDigit(rawPassword)) {
            return false;
        }

        // Ensure the password contains at least one capital letter
        return StringPredicates.containsCapital(rawPassword);
    }

    /**
     * Determines the strength of a password based on its length and character composition.
     * <p>
     * Password strength is categorized as follows:
     * <ul>
     *     <li>EXCELLENT: If the password length is 12 or more characters, or 8+ characters with special symbols</li>
     *     <li>GOOD: If the password is at least 8 characters long</li>
     *     <li>WEAK: If the password length is less than 8 characters</li>
     * </ul>
     * </p>
     *
     * @param rawPassword the password whose strength is to be determined
     * @return the strength of the password
     */
    public PasswordStrength strength(final String rawPassword) {
        PasswordStrength passwordStrength;

        // Excellent password: long length or contains special characters
        if (rawPassword.length() >= 12
                || (rawPassword.length() >= 8 && StringPredicates.containsAny(rawPassword, "$#!%&?"))) {
            passwordStrength = PasswordStrength.EXCELLENT;
        }
        // Good password: at least 8 characters long
        else if (rawPassword.length() >= 8) {
            passwordStrength = PasswordStrength.GOOD;
        }
        // Weak password: less than 8 characters
        else {
            passwordStrength = PasswordStrength.WEAK;
        }

        return passwordStrength;
    }

    /**
     * Enum representing the strength levels of a password.
     */
    public enum PasswordStrength {
        WEAK, GOOD, EXCELLENT,
    }
}
