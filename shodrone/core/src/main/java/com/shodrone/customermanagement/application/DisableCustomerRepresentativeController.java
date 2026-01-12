package com.shodrone.customermanagement.application;

import com.shodrone.customermanagement.DTO.CustomerRepresentativeDTO;
import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.domain.enums.RepresentativeStatus;
import com.shodrone.customermanagement.repositories.CustomerRepresentativeRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class DisableCustomerRepresentativeController {
    private final AuthorizationService authz;
    private final CustomerRepresentativeRepository representativeRepository;

    public DisableCustomerRepresentativeController(AuthorizationService authz, CustomerRepresentativeRepository repository) {
        this.authz = authz;
        this.representativeRepository = repository;
    }

    public CustomerRepresentativeDTO disableRepresentative(Long representativeId) {

        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);

        CustomerRepresentative representative = representativeRepository.findById(representativeId)
                .orElseThrow(() -> new IllegalArgumentException("Customer Representative with ID " + representativeId + " not found."));

        if (representative.status() == RepresentativeStatus.DISABLED) {
            throw new IllegalStateException("Customer Representative " + representative.name() + " (ID: " + representativeId + ") is already disabled.");
        }

        representative.disable();
        CustomerRepresentative savedRepresentative = representativeRepository.save(representative);

        return savedRepresentative.toDTO();
    }

    public Iterable<CustomerRepresentativeDTO> listAllActiveRepresentatives() {

        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);

        return StreamSupport.stream(representativeRepository.findAllActive().spliterator(), false)
                .map(CustomerRepresentative::toDTO)
                .collect(Collectors.toList());
    }
}
