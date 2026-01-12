package com.shodrone.customermanagement.application;

import com.shodrone.customermanagement.DTO.CustomerRepresentativeDTO;
import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.domain.enums.RepresentativeStatus;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import com.shodrone.customermanagement.repositories.CustomerRepository;
import com.shodrone.customermanagement.repositories.CustomerRepresentativeRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AddCustomerRepresentativeControllerTest {

    private AuthorizationService authz;
    private CustomerRepository customerRepo;
    private CustomerRepresentativeRepository representativeRepo;
    private AddCustomerRepresentativeController controller;

    @BeforeEach
    void setUp() {
        authz = mock(AuthorizationService.class);
        customerRepo = mock(CustomerRepository.class);
        representativeRepo = mock(CustomerRepresentativeRepository.class);
        controller = new AddCustomerRepresentativeController(authz, customerRepo, representativeRepo);
    }

    @Test
    void testAssignRepresentativeToCustomer_Success() {
        Long repId = 1L;
        String vatStr = "PT123456789";

        VATNumber vat = VATNumber.valueOf(vatStr);
        Customer customer = mock(Customer.class);
        CustomerRepresentative representative = mock(CustomerRepresentative.class);
        CustomerRepresentativeDTO dto = mock(CustomerRepresentativeDTO.class);

        when(representativeRepo.findById(repId)).thenReturn(Optional.of(representative));
        when(customerRepo.findByVATNumber(vat)).thenReturn(Optional.of(customer));
        when(representative.status()).thenReturn(RepresentativeStatus.ACTIVE);
        when(representative.customer()).thenReturn(null);
        when(representative.toDTO()).thenReturn(dto);
        when(representativeRepo.save(representative)).thenReturn(representative);

        CustomerRepresentativeDTO result = controller.assignRepresentativeToCustomer(repId, vatStr);

        assertEquals(dto, result);
        verify(representative).assignToCustomer(customer);
        verify(representativeRepo).save(representative);
        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
    }

    @Test
    void testAssignRepresentativeToCustomer_RepNotFound() {
        when(representativeRepo.findById(anyLong())).thenReturn(Optional.empty());

        Exception ex = assertThrows(IllegalArgumentException.class, () ->
                controller.assignRepresentativeToCustomer(99L, "PT999999999"));
        assertTrue(ex.getMessage().contains("Representative with ID 99 not found."));
    }

    @Test
    void testAssignRepresentativeToCustomer_CustomerNotFound() {
        Long repId = 2L;
        String vatStr = "PT000000000";

        CustomerRepresentative rep = mock(CustomerRepresentative.class);
        when(representativeRepo.findById(repId)).thenReturn(Optional.of(rep));
        when(customerRepo.findByVATNumber(VATNumber.valueOf(vatStr))).thenReturn(Optional.empty());

        Exception ex = assertThrows(IllegalArgumentException.class, () ->
                controller.assignRepresentativeToCustomer(repId, vatStr));
        assertTrue(ex.getMessage().contains("Customer with VAT PT000000000 not found."));
    }

    @Test
    void testAssignRepresentativeToCustomer_RepNotActive() {
        Long repId = 3L;
        String vatStr = "PT111111111";

        CustomerRepresentative rep = mock(CustomerRepresentative.class);
        Customer customer = mock(Customer.class);

        when(rep.status()).thenReturn(RepresentativeStatus.DISABLED);
        when(rep.name()).thenReturn("Maria Silva");
        when(rep.identity()).thenReturn(repId);
        when(rep.customer()).thenReturn(null);

        when(representativeRepo.findById(repId)).thenReturn(Optional.of(rep));
        when(customerRepo.findByVATNumber(VATNumber.valueOf(vatStr))).thenReturn(Optional.of(customer));

        Exception ex = assertThrows(IllegalStateException.class, () ->
                controller.assignRepresentativeToCustomer(repId, vatStr));
        assertTrue(ex.getMessage().contains("is not active and cannot be assigned"));
    }

    @Test
    void testAssignRepresentativeToCustomer_AlreadyAssignedToSameCustomer() {
        Long repId = 4L;
        String vatStr = "PT222222222";

        Customer customer = mock(Customer.class);
        CustomerRepresentative rep = mock(CustomerRepresentative.class);

        when(rep.status()).thenReturn(RepresentativeStatus.ACTIVE);
        when(rep.customer()).thenReturn(customer);
        when(customer.vatNumber()).thenReturn(VATNumber.valueOf(vatStr));
        when(rep.name()).thenReturn("João Silva");
        when(rep.identity()).thenReturn(repId);

        when(representativeRepo.findById(repId)).thenReturn(Optional.of(rep));
        when(customerRepo.findByVATNumber(VATNumber.valueOf(vatStr))).thenReturn(Optional.of(customer));

        Exception ex = assertThrows(IllegalStateException.class, () ->
                controller.assignRepresentativeToCustomer(repId, vatStr));
        assertTrue(ex.getMessage().contains("already assigned to this customer"));
    }

    @Test
    void testAssignRepresentativeToCustomer_AlreadyAssignedToOtherCustomer() {
        Long repId = 5L;
        String vatStr = "PT333333333";

        Customer customerA = mock(Customer.class);
        Customer customerB = mock(Customer.class);
        when(customerA.vatNumber()).thenReturn(VATNumber.valueOf("PT000000000"));
        when(customerB.vatNumber()).thenReturn(VATNumber.valueOf(vatStr));

        CustomerRepresentative rep = mock(CustomerRepresentative.class);
        when(rep.status()).thenReturn(RepresentativeStatus.ACTIVE);
        when(rep.customer()).thenReturn(customerA);
        when(rep.name()).thenReturn("Carlos Santos");
        when(rep.identity()).thenReturn(repId);

        when(representativeRepo.findById(repId)).thenReturn(Optional.of(rep));
        when(customerRepo.findByVATNumber(VATNumber.valueOf(vatStr))).thenReturn(Optional.of(customerB));

        Exception ex = assertThrows(IllegalStateException.class, () ->
                controller.assignRepresentativeToCustomer(repId, vatStr));
        assertTrue(ex.getMessage().contains("already assigned to another customer"));
    }

    @Test
    void testListUnassignedActiveRepresentatives() {
        CustomerRepresentative rep1 = mock(CustomerRepresentative.class);
        CustomerRepresentative rep2 = mock(CustomerRepresentative.class);
        CustomerRepresentativeDTO dto1 = mock(CustomerRepresentativeDTO.class);
        CustomerRepresentativeDTO dto2 = mock(CustomerRepresentativeDTO.class);

        when(rep1.toDTO()).thenReturn(dto1);
        when(rep2.toDTO()).thenReturn(dto2);
        when(representativeRepo.findUnassignedRepresentatives()).thenReturn(List.of(rep1, rep2));

        Iterable<CustomerRepresentativeDTO> result = controller.listUnassignedActiveRepresentatives();

        assertNotNull(result);
        assertTrue(result.iterator().hasNext());
        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
    }
}

