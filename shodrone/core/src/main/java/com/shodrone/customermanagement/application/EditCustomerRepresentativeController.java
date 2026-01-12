package com.shodrone.customermanagement.application;

import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.domain.enums.RepresentativeStatus;
import com.shodrone.customermanagement.domain.valueobjects.Email;
import com.shodrone.customermanagement.domain.valueobjects.PhoneNumber;
import com.shodrone.customermanagement.repositories.CustomerRepresentativeRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

import java.util.Optional;

public class EditCustomerRepresentativeController {
    private final AuthorizationService authz;
    private final CustomerRepresentativeRepository representativeRepository;

    public EditCustomerRepresentativeController(AuthorizationService authz,
                                                CustomerRepresentativeRepository representativeRepository) {
        this.authz = authz;
        this.representativeRepository = representativeRepository;
    }

    public void updateContactInfo(Long id, String newEmail, String newPhone) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);

        Optional<CustomerRepresentative> repOpt = representativeRepository.findById(id);
        if (repOpt.isEmpty()) {
            throw new IllegalArgumentException("Customer Representative not found");
        }

        CustomerRepresentative rep = repOpt.get();

        if (rep.status() == RepresentativeStatus.DISABLED) {
            throw new IllegalStateException("Customer Representative is not active.");
        }

        boolean updated = false;

        if (newEmail != null && !newEmail.isBlank()) {
            rep.updateEmail(new Email(newEmail));
            updated = true;
        }

        if (newPhone != null && !newPhone.isBlank()) {
            rep.updatePhoneNumber(new PhoneNumber(newPhone));
            updated = true;
        }

        if (!updated) {
            throw new IllegalArgumentException("No valid fields provided for update.");
        }

        representativeRepository.save(rep);
    }


    public Iterable<CustomerRepresentative> getAllRepresentatives() {
        return representativeRepository.findAllActive();
    }


}