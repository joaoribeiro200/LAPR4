package com.shodrone.customermanagement.domain.valueobjects;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AddressTest {

    @Test
    void testValidAddressCreation() {
        Address address = Address.valueOf("Rua das Flores 123");
        assertNotNull(address);
        assertEquals("Rua das Flores 123", address.toString());
    }

    @Test
    void testNullAddressThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> Address.valueOf(null));
    }

    @Test
    void testEmptyAddressThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> Address.valueOf(""));
    }

    @Test
    void testEqualsAndHashCode() {
        Address a1 = Address.valueOf("Av. Liberdade 45");
        Address a2 = Address.valueOf("Av. Liberdade 45");
        Address a3 = Address.valueOf("Rua Nova 88");

        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());
        assertNotEquals(a1, a3);
    }

    @Test
    void testToString() {
        Address address = Address.valueOf("Rua A, nº 10");
        assertEquals("Rua A, nº 10", address.toString());
    }
}

