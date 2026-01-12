package com.shodrone.customermanagement.application;

import com.shodrone.customermanagement.DTO.CustomerRepresentativeDTO;
import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.domain.enums.RepresentativeStatus;
import com.shodrone.customermanagement.repositories.CustomerRepresentativeRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DisableCustomerRepresentativeControllerTest {

    private AuthorizationService authz;
    private CustomerRepresentativeRepository representativeRepo;
    private DisableCustomerRepresentativeController controller;

    @BeforeEach
    void setUp() {
        authz = mock(AuthorizationService.class);
        representativeRepo = mock(CustomerRepresentativeRepository.class);
        controller = new DisableCustomerRepresentativeController(authz, representativeRepo);
    }

    @Test
    void testDisableRepresentative_Successful() {

        Long repId = 1L;
        CustomerRepresentative representative = mock(CustomerRepresentative.class);
        CustomerRepresentativeDTO dto = mock(CustomerRepresentativeDTO.class);

        when(representativeRepo.findById(repId)).thenReturn(Optional.of(representative));
        when(representative.status()).thenReturn(RepresentativeStatus.ACTIVE);
        when(representative.name()).thenReturn("John Doe");
        when(representativeRepo.save(representative)).thenReturn(representative);
        when(representative.toDTO()).thenReturn(dto);

        CustomerRepresentativeDTO result = controller.disableRepresentative(repId);

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        verify(representative).disable();
        verify(representativeRepo).save(representative);
        assertEquals(dto, result);
    }

    @Test
    void testDisableRepresentative_NotFound() {

        Long repId = 999L;
        when(representativeRepo.findById(repId)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> controller.disableRepresentative(repId));
        assertTrue(ex.getMessage().contains("Customer Representative with ID " + repId + " not found."));
        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
    }

    @Test
    void testDisableRepresentative_AlreadyDisabled() {

        Long repId = 5L;
        CustomerRepresentative representative = mock(CustomerRepresentative.class);
        when(representativeRepo.findById(repId)).thenReturn(Optional.of(representative));
        when(representative.status()).thenReturn(RepresentativeStatus.DISABLED);
        when(representative.name()).thenReturn("Jane Doe");

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> controller.disableRepresentative(repId));
        assertTrue(ex.getMessage().contains("is already disabled"));
        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        verify(representative, never()).disable();
        verify(representativeRepo, never()).save(any());
    }

    @Test
    void testListAllActiveRepresentatives_ReturnsDTOList() {

        CustomerRepresentative rep1 = mock(CustomerRepresentative.class);
        CustomerRepresentative rep2 = mock(CustomerRepresentative.class);
        CustomerRepresentativeDTO dto1 = mock(CustomerRepresentativeDTO.class);
        CustomerRepresentativeDTO dto2 = mock(CustomerRepresentativeDTO.class);

        when(rep1.toDTO()).thenReturn(dto1);
        when(rep2.toDTO()).thenReturn(dto2);
        when(representativeRepo.findAllActive()).thenReturn(Arrays.asList(rep1, rep2));

        Iterable<CustomerRepresentativeDTO> result = controller.listAllActiveRepresentatives();

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        assertInstanceOf(Iterable.class, result);
        assertTrue(((List<?>) result).containsAll(Arrays.asList(dto1, dto2)));
    }
}

