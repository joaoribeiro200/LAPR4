package com.shodrone.customermanagement.application;

import com.shodrone.customermanagement.DTO.CustomerRepresentativeDTO;
import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.domain.enums.RepresentativeStatus;
import com.shodrone.customermanagement.domain.valueobjects.Email;
import com.shodrone.customermanagement.domain.valueobjects.PhoneNumber;
import com.shodrone.customermanagement.repositories.CustomerRepresentativeRepository;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import com.shodrone.usermanagement.domain.ShodroneRoles;

import java.util.ArrayList;
import java.util.List;

public class RegisterCustomerRepresentativeController {

    private final CustomerRepresentativeRepository representativeRepo;
    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final UserManagementService userSvc = AuthzRegistry.userService();


    public RegisterCustomerRepresentativeController(CustomerRepresentativeRepository representativeRepo) {
        this.representativeRepo = representativeRepo;
    }

    /**
     * Registers a new customer representative.
     *
     * @param username    The username of the SystemUser to be registered as a representative.
     * @param phoneStr    The phone number of the representative.
     * @param positionStr The position of the representative.
     * @return CustomerRepresentativeDTO of the newly registered representative.
     * @throws IllegalArgumentException if the user is not found or data is invalid.
     */
    public CustomerRepresentativeDTO registerRepresentative(String username, String phoneStr, String positionStr) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);

        SystemUser user = userSvc.userOfIdentity(Username.valueOf(username))
                .orElseThrow(() -> new IllegalArgumentException("User with username " + username + " not found"));
        if (!user.hasAny(ShodroneRoles.REPRESENTATIVE)) {
            throw new IllegalArgumentException("User " + username + " does not have the 'REPRESENTATIVE' role and cannot be registered as a Customer Representative.");

        }
        if (representativeRepo.existsBySystemUser(user)) {
                throw new IllegalArgumentException("User " + username + " is already registered as a representative.");
            }

            PhoneNumber phone = PhoneNumber.valueOf(phoneStr);
            String name = user.name().toString();
            Email email = new Email(user.email().toString());

            CustomerRepresentative rep = new CustomerRepresentative(user, name, email, phone, positionStr, RepresentativeStatus.ACTIVE);
            CustomerRepresentative savedRep = representativeRepo.save(rep);
            return savedRep.toDTO();
    }


    public Iterable<SystemUser> allRepresentativeUsers() {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);

        List<SystemUser> representatives = new ArrayList<>();
        for (SystemUser user : userSvc.allUsers()) {
            boolean hasRepresentativeRole = user.hasAny(ShodroneRoles.REPRESENTATIVE);
            boolean alreadyRegistered = representativeRepo.existsBySystemUser(user);

            if (hasRepresentativeRole && !alreadyRegistered) {
                representatives.add(user);
            }
        }
        return representatives;
    }
}

