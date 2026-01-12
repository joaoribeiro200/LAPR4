package com.shodrone.customermanagement.domain;

import com.shodrone.customermanagement.domain.enums.CustomerStatus;
import com.shodrone.customermanagement.domain.enums.RepresentativeStatus;
import com.shodrone.customermanagement.domain.valueobjects.*;
import eapli.framework.infrastructure.authz.domain.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomerTest {

    private VATNumber vatNumber;
    private Address address;
    private Customer customer;

    @BeforeEach
    void setUp() {
        vatNumber = VATNumber.valueOf("123456789");
        address = Address.valueOf("Main St");
        customer = new Customer(vatNumber, "Test Customer", address, CustomerStatus.CREATED);
    }


    @Test
    void validCustomerIsCreated() {
        assertEquals("Test Customer", customer.name());
        assertEquals(vatNumber, customer.vatNumber());
        assertEquals(address, customer.address());
        assertEquals(CustomerStatus.CREATED, customer.status());
    }

    @Test
    void nullArgumentsThrowException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Customer(null, "Name", address, CustomerStatus.CREATED));
        assertThrows(IllegalArgumentException.class,
                () -> new Customer(vatNumber, null, address, CustomerStatus.CREATED));
        assertThrows(IllegalArgumentException.class,
                () -> new Customer(vatNumber, "Name", null, CustomerStatus.CREATED));
        assertThrows(IllegalArgumentException.class,
                () -> new Customer(vatNumber, "Name", address, null));
    }

    @Test
    void addValidRepresentative() {
        SystemUser user = mock(SystemUser.class);
        Email email = new Email("rep@example.com");
        PhoneNumber phone = new PhoneNumber("123456789");
        CustomerRepresentative rep = customer.addRepresentativeLink(
                user, "Rep Name", email, phone, "Manager", RepresentativeStatus.ACTIVE);

        assertEquals(1, customer.representatives().size());
        assertEquals(rep, customer.representatives().get(0));
    }

    @Test
    void addingDuplicateRepresentativeThrowsException() {
        SystemUser user = mock(SystemUser.class);
        Email email = new Email("rep@example.com");
        PhoneNumber phone = new PhoneNumber("123456789");

        customer.addRepresentativeLink(user, "Rep Name", email, phone, "Manager", RepresentativeStatus.ACTIVE);

        assertThrows(IllegalArgumentException.class,
                () -> customer.addRepresentativeLink(user, "Rep Name", email, phone, "Manager", RepresentativeStatus.ACTIVE));
    }

    @Test
    void findRepresentativeByUserReturnsCorrectRep() {
        SystemUser user = mock(SystemUser.class);
        when(user.identity()).thenReturn(Username.valueOf("testuser"));

        Email email = new Email("rep@example.com");
        PhoneNumber phone = new PhoneNumber("123456789");
        customer.addRepresentativeLink(user, "Rep Name", email, phone, "Manager", RepresentativeStatus.ACTIVE);

        Optional<CustomerRepresentative> found = customer.findRepresentativeByUser(user);
        assertTrue(found.isPresent());
    }

    @Test
    void disableRepresentativeUpdatesStatus() {
        SystemUser user = mock(SystemUser.class);

        Email email = new Email("rep@example.com");
        PhoneNumber phone = new PhoneNumber("123456789");

        CustomerRepresentative rep = customer.addRepresentativeLink(user, "To Disable", email, phone, "Manager", RepresentativeStatus.ACTIVE);

        Optional<CustomerRepresentative> disabled = customer.disableRepresentative(user);

        assertTrue(disabled.isPresent());
        assertEquals(RepresentativeStatus.DISABLED, disabled.get().status());
    }
}

