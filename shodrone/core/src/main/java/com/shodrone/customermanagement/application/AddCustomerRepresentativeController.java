package com.shodrone.customermanagement.application;

import com.shodrone.customermanagement.DTO.CustomerRepresentativeDTO;
import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.domain.enums.RepresentativeStatus;
import com.shodrone.customermanagement.domain.valueobjects.Email;
import com.shodrone.customermanagement.domain.valueobjects.PhoneNumber;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import com.shodrone.customermanagement.repositories.CustomerRepository;
import com.shodrone.customermanagement.repositories.CustomerRepresentativeRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class AddCustomerRepresentativeController {
    private final AuthorizationService authz;
    private final CustomerRepository customerRepository;
    private final CustomerRepresentativeRepository representativeRepository;

    public CustomerRepository customerRepository() {
        return customerRepository;
    }

    public CustomerRepresentativeRepository representativeRepository() {
        return representativeRepository;
    }

    public AddCustomerRepresentativeController(AuthorizationService authz, CustomerRepository customerRepository,
                                               CustomerRepresentativeRepository representativeRepository) {
        this.authz = authz;
        this.customerRepository = customerRepository;
        this.representativeRepository = representativeRepository;
    }

    public CustomerRepresentativeDTO assignRepresentativeToCustomer(Long representativeId, String customerVatStr) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);

        final VATNumber customerVat = VATNumber.valueOf(customerVatStr);

        CustomerRepresentative rep = representativeRepository.findById(representativeId)
                .orElseThrow(() -> new IllegalArgumentException("Representative with ID " + representativeId + " not found."));

        Customer customer = customerRepository.findByVATNumber(customerVat)
                .orElseThrow(() -> new IllegalArgumentException("Customer with VAT " + customerVatStr + " not found."));

        if (rep.status() != RepresentativeStatus.ACTIVE) {
            throw new IllegalStateException("Representative " + rep.name() + " (ID: " + rep.identity() + ") is not active and cannot be assigned.");
        }

        if (rep.customer() != null && rep.customer().equals(customer)) {
            throw new IllegalStateException("Representative " + rep.name() + " (ID: " + rep.identity() + ") is already assigned to this customer (" + customer.vatNumber().toString() + ").");
        }

        if (rep.customer() != null && !rep.customer().equals(customer)) {
            throw new IllegalStateException("Representative " + rep.name() + " (ID: " + rep.identity() + ") is already assigned to another customer (" + rep.customer().vatNumber().toString() + ").");
        }


        rep.assignToCustomer(customer);
        CustomerRepresentative savedRep = representativeRepository.save(rep);

        return savedRep.toDTO();
    }

    public Iterable<CustomerRepresentativeDTO> listUnassignedActiveRepresentatives() {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        return StreamSupport.stream(representativeRepository.findUnassignedRepresentatives().spliterator(), false)
                .map(CustomerRepresentative::toDTO)
                .collect(Collectors.toList());
    }
}