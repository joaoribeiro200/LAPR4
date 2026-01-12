package com.shodrone.customermanagement.application;

import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.domain.enums.RepresentativeStatus;
import com.shodrone.customermanagement.repositories.CustomerRepresentativeRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EditCustomerRepresentativeControllerTest {

    private AuthorizationService authz;
    private CustomerRepresentativeRepository representativeRepo;
    private EditCustomerRepresentativeController controller;

    @BeforeEach
    void setUp() {
        authz = mock(AuthorizationService.class);
        representativeRepo = mock(CustomerRepresentativeRepository.class);
        controller = new EditCustomerRepresentativeController(authz, representativeRepo);
    }

    @Test
    void testUpdateContactInfo_EmailAndPhoneUpdatedSuccessfully() {
        Long repId = 1L;
        String newEmail = "new@example.com";
        String newPhone = "123456789";

        CustomerRepresentative rep = mock(CustomerRepresentative.class);

        when(rep.status()).thenReturn(RepresentativeStatus.ACTIVE);
        when(representativeRepo.findById(repId)).thenReturn(Optional.of(rep));

        controller.updateContactInfo(repId, newEmail, newPhone);

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        verify(rep).updateEmail(any());
        verify(rep).updatePhoneNumber(any());
        verify(representativeRepo).save(rep);
    }

    @Test
    void testUpdateContactInfo_OnlyEmailUpdated() {
        Long repId = 2L;
        String newEmail = "onlyemail@example.com";

        CustomerRepresentative rep = mock(CustomerRepresentative.class);

        when(rep.status()).thenReturn(RepresentativeStatus.ACTIVE);
        when(representativeRepo.findById(repId)).thenReturn(Optional.of(rep));

        controller.updateContactInfo(repId, newEmail, null);

        verify(rep).updateEmail(any());
        verify(rep, never()).updatePhoneNumber(any());
        verify(representativeRepo).save(rep);
    }

    @Test
    void testUpdateContactInfo_OnlyPhoneUpdated() {
        Long repId = 3L;
        String newPhone = "987654321";

        CustomerRepresentative rep = mock(CustomerRepresentative.class);

        when(rep.status()).thenReturn(RepresentativeStatus.ACTIVE);
        when(representativeRepo.findById(repId)).thenReturn(Optional.of(rep));

        controller.updateContactInfo(repId, "", newPhone);

        verify(rep, never()).updateEmail(any());
        verify(rep).updatePhoneNumber(any());
        verify(representativeRepo).save(rep);
    }

    @Test
    void testUpdateContactInfo_NoValidFieldsProvided() {
        Long repId = 4L;

        CustomerRepresentative rep = mock(CustomerRepresentative.class);

        when(rep.status()).thenReturn(RepresentativeStatus.ACTIVE);
        when(representativeRepo.findById(repId)).thenReturn(Optional.of(rep));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                controller.updateContactInfo(repId, "   ", null));
        assertEquals("No valid fields provided for update.", ex.getMessage());

        verify(representativeRepo, never()).save(any());
    }

    @Test
    void testUpdateContactInfo_RepresentativeNotFound() {
        Long repId = 99L;
        when(representativeRepo.findById(repId)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                controller.updateContactInfo(repId, "a@b.com", "123"));
        assertEquals("Customer Representative not found", ex.getMessage());
    }

    @Test
    void testUpdateContactInfo_RepresentativeDisabled() {
        Long repId = 5L;
        CustomerRepresentative rep = mock(CustomerRepresentative.class);

        when(rep.status()).thenReturn(RepresentativeStatus.DISABLED);
        when(representativeRepo.findById(repId)).thenReturn(Optional.of(rep));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                controller.updateContactInfo(repId, "a@b.com", "123"));
        assertEquals("Customer Representative is not active.", ex.getMessage());
    }

    @Test
    void testGetAllRepresentatives_ReturnsIterable() {
        Iterable<CustomerRepresentative> expected = mock(Iterable.class);
        when(representativeRepo.findAllActive()).thenReturn(expected);

        Iterable<CustomerRepresentative> result = controller.getAllRepresentatives();

        assertEquals(expected, result);
    }
}

