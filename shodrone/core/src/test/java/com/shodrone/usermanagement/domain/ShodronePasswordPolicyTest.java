package com.shodrone.usermanagement.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShodronePasswordPolicyTest {

    private ShodronePasswordPolicy policy;

    @BeforeEach
    void setUp() {
        policy = new ShodronePasswordPolicy();
    }

    // Tests for isSatisfiedBy

    @Test
    void shouldFailIfPasswordIsNull() {
        assertFalse(policy.isSatisfiedBy(null));
    }

    @Test
    void shouldFailIfPasswordIsEmpty() {
        assertFalse(policy.isSatisfiedBy(""));
    }

    @Test
    void shouldFailIfPasswordIsTooShort() {
        assertFalse(policy.isSatisfiedBy("A1c")); // Length < 6
    }

    @Test
    void shouldFailIfPasswordDoesNotContainDigit() {
        assertFalse(policy.isSatisfiedBy("Abcdef"));
    }

    @Test
    void shouldFailIfPasswordDoesNotContainCapitalLetter() {
        assertFalse(policy.isSatisfiedBy("abc123"));
    }

    @Test
    void shouldPassValidPassword() {
        assertTrue(policy.isSatisfiedBy("Abc123"));
    }

    @Test
    void shouldPassAnotherValidPassword() {
        assertTrue(policy.isSatisfiedBy("Xyz987"));
    }

    // Tests for strength

    @Test
    void shouldReturnWeakForShortPasswords() {
        assertEquals(ShodronePasswordPolicy.PasswordStrength.WEAK, policy.strength("Ab1")); // < 8 chars
    }

    @Test
    void shouldReturnGoodForMinimumLengthPasswords() {
        assertEquals(ShodronePasswordPolicy.PasswordStrength.GOOD, policy.strength("Abcdef12")); // 8 chars
    }

    @Test
    void shouldReturnExcellentForLongPassword() {
        assertEquals(ShodronePasswordPolicy.PasswordStrength.EXCELLENT, policy.strength("Abcdefghijklmn123"));
    }

    @Test
    void shouldReturnExcellentForPasswordWithSymbols() {
        assertEquals(ShodronePasswordPolicy.PasswordStrength.EXCELLENT, policy.strength("Abcd123!"));
    }

    @Test
    void shouldReturnGoodIfNoSpecialCharsButLongEnough() {
        assertEquals(ShodronePasswordPolicy.PasswordStrength.GOOD, policy.strength("Abcdefgh"));
    }
}
