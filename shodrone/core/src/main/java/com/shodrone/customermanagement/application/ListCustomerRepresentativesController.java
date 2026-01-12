package com.shodrone.customermanagement.application;

import com.shodrone.customermanagement.DTO.CustomerRepresentativeDTO;
import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.enums.RepresentativeStatus;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import com.shodrone.customermanagement.repositories.CustomerRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

import java.util.List;
import java.util.stream.Collectors;

public class ListCustomerRepresentativesController {
    private final AuthorizationService authz;
    private final CustomerRepository customerRepo;

    public ListCustomerRepresentativesController(AuthorizationService authz, CustomerRepository customerRepo) {
        this.authz = authz;
        this.customerRepo = customerRepo;
    }

    public List<CustomerRepresentativeDTO> listActiveRepresentativesByVat(String vatStr) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);

        VATNumber vat = VATNumber.valueOf(vatStr);
        Customer customer = customerRepo.ofIdentity(vat)
                .orElseThrow(() -> new IllegalArgumentException("Customer with VAT Number " + vat + " not found"));

        return customer.findRepresentativesByStatus(RepresentativeStatus.ACTIVE)
                .stream()
                .map(rep -> rep.toDTO())
                .collect(Collectors.toList());
    }

    public Iterable<Customer> allCustomers() {
        return customerRepo.findAll();
    }
}
