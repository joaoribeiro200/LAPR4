package com.shodrone.customermanagement.domain.valueobjects;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EmailTest {

    @Test
    void testValidEmail() {
        String validEmail = "user@example.com";
        Email email = new Email(validEmail);
        assertEquals(validEmail, email.toString());
    }

    @Test
    void testInvalidEmail_ThrowsException() {
        String invalidEmail = "invalid-email";

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Email(invalidEmail)
        );

        assertTrue(exception.getMessage().contains("Invalid E-mail format"));
    }



    @Test
    void testEmailEquality() {
        Email email1 = new Email("same@example.com");
        Email email2 = new Email("same@example.com");
        Email email3 = new Email("different@example.com");

        assertEquals(email1, email2);
        assertNotEquals(email1, email3);
    }

    @Test
    void testToStringReturnsCorrectValue() {
        String emailString = "check@domain.com";
        Email email = new Email(emailString);

        assertEquals(emailString, email.toString());
    }
}

