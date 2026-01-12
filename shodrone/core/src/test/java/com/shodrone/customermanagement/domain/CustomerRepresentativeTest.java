package com.shodrone.customermanagement.domain;

import com.shodrone.customermanagement.DTO.CustomerRepresentativeDTO;
import com.shodrone.customermanagement.domain.enums.RepresentativeStatus;
import com.shodrone.customermanagement.domain.valueobjects.Email;
import com.shodrone.customermanagement.domain.valueobjects.PhoneNumber;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class CustomerRepresentativeTest {

    private SystemUser mockSystemUser;
    private Customer mockCustomer;
    private Email validEmail;
    private PhoneNumber validPhoneNumber;
    private String validName;
    private String validPosition;

    @BeforeEach
    void setUp() {
        mockSystemUser = Mockito.mock(SystemUser.class);
        Username mockUsername = Mockito.mock(Username.class);
        when(mockUsername.toString()).thenReturn("testuser");
        when(mockSystemUser.identity()).thenReturn(mockUsername);


        mockCustomer = Mockito.mock(Customer.class);
        validEmail = new Email("test@example.com");
        validPhoneNumber = new PhoneNumber("123456789");
        validName = "John Doe";
        validPosition = "Sales Manager";
    }

    @Test
    void ensureCustomerRepresentativeIsCreatedWithValidDataAndActiveStatus() {
        CustomerRepresentative rep = new CustomerRepresentative(
                mockSystemUser, validName, validEmail, validPhoneNumber, validPosition, RepresentativeStatus.ACTIVE
        );

        assertNotNull(rep);
        assertEquals(mockSystemUser, rep.user());
        assertEquals(validName, rep.name());
        assertEquals(validEmail, rep.email());
        assertEquals(validPhoneNumber, rep.phoneNumber());
        assertEquals(validPosition, rep.position());
        assertEquals(RepresentativeStatus.ACTIVE, rep.status());
        assertNull(rep.customer());
    }

    @Test
    void ensureCustomerRepresentativeCreationFailsWithNullSystemUser() {
        assertThrows(IllegalArgumentException.class, () ->
                new CustomerRepresentative(null, validName, validEmail, validPhoneNumber, validPosition, RepresentativeStatus.ACTIVE)
        );
    }

    @Test
    void ensureCustomerRepresentativeCreationFailsWithNullName() {
        assertThrows(IllegalArgumentException.class, () ->
                new CustomerRepresentative(mockSystemUser, null, validEmail, validPhoneNumber, validPosition, RepresentativeStatus.ACTIVE)
        );
    }

    @Test
    void ensureCustomerRepresentativeCreationFailsWithNullEmail() {
        assertThrows(IllegalArgumentException.class, () ->
                new CustomerRepresentative(mockSystemUser, validName, null, validPhoneNumber, validPosition, RepresentativeStatus.ACTIVE)
        );
    }

    @Test
    void ensureCustomerRepresentativeCreationFailsWithNullPosition() {
        assertThrows(IllegalArgumentException.class, () ->
                new CustomerRepresentative(mockSystemUser, validName, validEmail, validPhoneNumber, null, RepresentativeStatus.ACTIVE)
        );
    }

    @Test
    void ensureCustomerRepresentativeCanBeCreatedWithNullPhoneNumber() {

        CustomerRepresentative rep = new CustomerRepresentative(
                mockSystemUser, validName, validEmail, null, validPosition, RepresentativeStatus.ACTIVE
        );
        assertNotNull(rep);
        assertNull(rep.phoneNumber());
    }


    @Test
    void ensureDisableChangesStatusToDisabled() {
        CustomerRepresentative rep = new CustomerRepresentative(
                mockSystemUser, validName, validEmail, validPhoneNumber, validPosition, RepresentativeStatus.ACTIVE
        );
        rep.disable();
        assertEquals(RepresentativeStatus.DISABLED, rep.status());
    }

    @Test
    void ensureActivateChangesStatusToActive() {
        CustomerRepresentative rep = new CustomerRepresentative(
                mockSystemUser, validName, validEmail, validPhoneNumber, validPosition, RepresentativeStatus.ACTIVE
        );
        rep.disable();
        rep.activate();
        assertEquals(RepresentativeStatus.ACTIVE, rep.status());
    }

    @Test
    void ensureUpdateEmailChangesEmail() {
        CustomerRepresentative rep = new CustomerRepresentative(
                mockSystemUser, validName, validEmail, validPhoneNumber, validPosition, RepresentativeStatus.ACTIVE
        );
        Email newEmail = new Email("new@example.com");
        rep.updateEmail(newEmail);
        assertEquals(newEmail, rep.email());
    }

    @Test
    void ensureUpdatePhoneNumberChangesPhoneNumber() {
        CustomerRepresentative rep = new CustomerRepresentative(
                mockSystemUser, validName, validEmail, validPhoneNumber, validPosition, RepresentativeStatus.ACTIVE
        );
        PhoneNumber newPhoneNumber = new PhoneNumber("987654321");
        rep.updatePhoneNumber(newPhoneNumber);
        assertEquals(newPhoneNumber, rep.phoneNumber());
    }

    @Test
    void ensureAssignToCustomerSetsCustomer() {
        CustomerRepresentative rep = new CustomerRepresentative(
                mockSystemUser, validName, validEmail, validPhoneNumber, validPosition, RepresentativeStatus.ACTIVE
        );
        rep.assignToCustomer(mockCustomer);
        assertEquals(mockCustomer, rep.customer());
    }

    @Test
    void ensureSetCustomerSetsCustomer() {
        CustomerRepresentative rep = new CustomerRepresentative(
                mockSystemUser, validName, validEmail, validPhoneNumber, validPosition, RepresentativeStatus.ACTIVE
        );
        rep.setCustomer(mockCustomer);
        assertEquals(mockCustomer, rep.customer());
    }

    @Test
    void ensureToDTOCreatesCorrectDTO() {
        CustomerRepresentative rep = new CustomerRepresentative(
                mockSystemUser, validName, validEmail, validPhoneNumber, validPosition, RepresentativeStatus.ACTIVE
        );

        CustomerRepresentativeDTO dto = rep.toDTO();

        assertNull(dto.getId());
        assertEquals(validName, dto.getName());
        assertEquals(validEmail.toString(), dto.getEmail());
        assertEquals(validPhoneNumber.toString(), dto.getPhoneNumber());
        assertEquals(validPosition, dto.getPosition());
        assertEquals(RepresentativeStatus.ACTIVE.name(), dto.getStatus());
        assertEquals(mockSystemUser.identity().toString(), dto.getUsername());
    }

    @Test
    void ensureToDTOHandlesNullPhoneNumberCorrectly() {
        CustomerRepresentative rep = new CustomerRepresentative(
                mockSystemUser, validName, validEmail, null, validPosition, RepresentativeStatus.ACTIVE
        );
        CustomerRepresentativeDTO dto = rep.toDTO();
        assertNull(dto.getPhoneNumber());
    }

    @Test
    void ensureEqualsAndHashCode() {
        CustomerRepresentative rep1 = new CustomerRepresentative(
                mockSystemUser, validName, validEmail, validPhoneNumber, validPosition, RepresentativeStatus.ACTIVE
        );

        CustomerRepresentative rep2 = new CustomerRepresentative(
                mockSystemUser, validName, validEmail, validPhoneNumber, validPosition, RepresentativeStatus.ACTIVE
        );


        assertTrue(rep1.sameAs(rep2), "sameAs should be true for representatives with same business attributes");
        assertEquals(rep1.hashCode(), rep2.hashCode(), "Hash codes should be equal for representatives with same business attributes if sameAs is true");


        Email differentEmail = new Email("diff@example.com");
        CustomerRepresentative rep3 = new CustomerRepresentative(
                mockSystemUser, validName, differentEmail, validPhoneNumber, validPosition, RepresentativeStatus.ACTIVE
        );
        assertEquals(rep1, rep1);
        assertTrue(rep1.sameAs(rep1));

        assertNotEquals(null, rep1);
        assertFalse(rep1.sameAs(null));

        assertNotEquals(rep1, new Object());
        assertFalse(rep1.sameAs(new Object()));
    }
}
