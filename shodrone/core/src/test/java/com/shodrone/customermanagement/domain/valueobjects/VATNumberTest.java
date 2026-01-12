package com.shodrone.customermanagement.domain.valueobjects;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VATNumberTest {

    @Test
    void testValueOf_ValidVATNumber_CreatesObject() {
        String validVat = "PT123456789";
        VATNumber vatNumber = VATNumber.valueOf(validVat);

        assertNotNull(vatNumber);
        assertEquals(validVat, vatNumber.vatNumber());
        assertEquals(validVat, vatNumber.toString());
    }

    @Test
    void testValueOf_NullVAT_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> VATNumber.valueOf(null));
    }

    @Test
    void testValueOf_EmptyVAT_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> VATNumber.valueOf(""));
    }

    @Test
    void testEquals_SameVATNumber_ShouldBeEqual() {
        VATNumber vat1 = VATNumber.valueOf("PT123456789");
        VATNumber vat2 = VATNumber.valueOf("PT123456789");

        assertEquals(vat1, vat2);
        assertEquals(vat1.hashCode(), vat2.hashCode());
    }

    @Test
    void testEquals_DifferentVATNumbers_ShouldNotBeEqual() {
        VATNumber vat1 = VATNumber.valueOf("PT123456789");
        VATNumber vat2 = VATNumber.valueOf("PT987654321");

        assertNotEquals(vat1, vat2);
    }

    @Test
    void testCompareTo_LexicographicalOrder() {
        VATNumber vat1 = VATNumber.valueOf("PT123");
        VATNumber vat2 = VATNumber.valueOf("PT124");
        VATNumber vat3 = VATNumber.valueOf("PT123");

        assertTrue(vat1.compareTo(vat2) < 0);
        assertTrue(vat2.compareTo(vat1) > 0);
        assertEquals(0, vat1.compareTo(vat3));
    }

    @Test
    void testToString_ReturnsVatNumberString() {
        String vatString = "PT123456789";
        VATNumber vatNumber = VATNumber.valueOf(vatString);

        assertEquals(vatString, vatNumber.toString());
    }
}

