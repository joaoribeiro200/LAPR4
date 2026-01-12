package com.shodrone.customermanagement.application;

import com.shodrone.customermanagement.DTO.CustomerRepresentativeDTO;
import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.domain.enums.RepresentativeStatus;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import com.shodrone.customermanagement.repositories.CustomerRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ListCustomerRepresentativesControllerTest {

    private AuthorizationService authz;
    private CustomerRepository customerRepo;
    private ListCustomerRepresentativesController controller;

    @BeforeEach
    void setUp() {
        authz = mock(AuthorizationService.class);
        customerRepo = mock(CustomerRepository.class);
        controller = new ListCustomerRepresentativesController(authz, customerRepo);
    }

    @Test
    void testListActiveRepresentativesByVat_ReturnsDTOList() {

        String vatStr = "123456789";
        VATNumber vat = VATNumber.valueOf(vatStr);
        Customer customer = mock(Customer.class);

        CustomerRepresentative rep1 = mock(CustomerRepresentative.class);
        CustomerRepresentative rep2 = mock(CustomerRepresentative.class);

        CustomerRepresentativeDTO dto1 = mock(CustomerRepresentativeDTO.class);
        CustomerRepresentativeDTO dto2 = mock(CustomerRepresentativeDTO.class);

        when(customerRepo.ofIdentity(vat)).thenReturn(Optional.of(customer));
        when(customer.findRepresentativesByStatus(RepresentativeStatus.ACTIVE))
                .thenReturn(Arrays.asList(rep1, rep2));
        when(rep1.toDTO()).thenReturn(dto1);
        when(rep2.toDTO()).thenReturn(dto2);

        List<CustomerRepresentativeDTO> result = controller.listActiveRepresentativesByVat(vatStr);

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        assertEquals(2, result.size());
        assertTrue(result.contains(dto1));
        assertTrue(result.contains(dto2));
    }

    @Test
    void testListActiveRepresentativesByVat_CustomerNotFound() {

        String vatStr = "000000000";
        VATNumber vat = VATNumber.valueOf(vatStr);
        when(customerRepo.ofIdentity(vat)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> controller.listActiveRepresentativesByVat(vatStr));
        assertEquals("Customer with VAT Number " + vat + " not found", ex.getMessage());
        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
    }

    @Test
    void testAllCustomers_ReturnsIterable() {

        Iterable<Customer> customers = mock(Iterable.class);
        when(customerRepo.findAll()).thenReturn(customers);

        Iterable<Customer> result = controller.allCustomers();

        assertEquals(customers, result);
    }
}

