package com.shodrone.customermanagement.domain.valueobjects;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PhoneNumberTest {

    @Test
    void testValidPhoneNumber_CreatesObjectSuccessfully() {
        String validNumber = "+351912345678";
        PhoneNumber phoneNumber = new PhoneNumber(validNumber);

        assertEquals(validNumber, phoneNumber.toString());
    }

    @Test
    void testValueOf_CreatesEqualObject() {
        String number = "123456789";
        PhoneNumber fromConstructor = new PhoneNumber(number);
        PhoneNumber fromFactory = PhoneNumber.valueOf(number);

        assertEquals(fromConstructor, fromFactory);
    }

    @Test
    void testInvalidPhoneNumber_EmptyString_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new PhoneNumber(""));
    }

    @Test
    void testInvalidPhoneNumber_Null_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new PhoneNumber(null));
    }

    @Test
    void testEquality_SameValue_ShouldBeEqual() {
        PhoneNumber a = new PhoneNumber("999999999");
        PhoneNumber b = new PhoneNumber("999999999");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void testInequality_DifferentValues_ShouldNotBeEqual() {
        PhoneNumber a = new PhoneNumber("111111111");
        PhoneNumber b = new PhoneNumber("222222222");

        assertNotEquals(a, b);
    }

    @Test
    void testToString_ReturnsCorrectValue() {
        String input = "123456789";
        PhoneNumber phoneNumber = new PhoneNumber(input);

        assertEquals(input, phoneNumber.toString());
    }
}

