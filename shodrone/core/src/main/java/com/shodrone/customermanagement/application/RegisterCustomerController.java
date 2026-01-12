package com.shodrone.customermanagement.application;

import com.shodrone.customermanagement.DTO.RegisterCustomerDTO;
import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.CustomerBuilder;
import com.shodrone.customermanagement.domain.enums.CustomerStatus;
import com.shodrone.customermanagement.domain.enums.RepresentativeStatus;
import com.shodrone.customermanagement.domain.valueobjects.*;
import com.shodrone.customermanagement.repositories.CustomerRepository;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.infrastructure.persistence.RepositoryFactory;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import jakarta.transaction.Transactional;

import java.util.Collections;

/**
 * Application service responsible for handling the customer registration process.
 * <p>
 * This controller implements the {@link RegisterCustomerUseCase} and performs:
 * <ul>
 *     <li>Authentication and role authorization.</li>
 *     <li>Validation of input data.</li>
 *     <li>Uniqueness checks for customer VAT and representative username.</li>
 *     <li>Creation of a new {@link Customer} and linking an initial {@link SystemUser} as a representative.</li>
 * </ul>
 */
public class RegisterCustomerController implements RegisterCustomerUseCase {

    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final UserManagementService userSvc = AuthzRegistry.userService();

    private final RepositoryFactory repositoryFactory = PersistenceContext.repositories();
    private final CustomerRepository customerRepo = repositoryFactory.customers();


    /**
     * Registers a new customer along with an associated representative user account.
     *
     * @param dto the data transfer object containing customer and representative details
     * @return the newly created {@link Customer} entity
     * @throws IllegalArgumentException if required data is missing or if a customer/representative already exists
     * @throws IllegalStateException    if the user registration fails due to role or internal issues
     */
    @Override
    @Transactional
    public Customer registerCustomer(final RegisterCustomerDTO dto) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);

        validateCustomerDTO(dto);

        // Extract and convert customer details
        final VATNumber vatNumber = VATNumber.valueOf(dto.getVatNumber());
        final String customerName = dto.getCustomerName();
        final Address address = Address.valueOf(dto.getCustomerAddress());

        // Extract and convert representative details
        final String representativeEmailStr = dto.getRepresentativeEmail();
        final String representativePassword = dto.getRepresentativePassword();
        final String representativePosition = dto.getRepresentativePosition();
        final String representativeUsernameStr = dto.getRepresentativeUserName();

        final Username representativeUsername = Username.valueOf(representativeUsernameStr);
        final Email representativeEmail = new Email(representativeEmailStr);
        final String representativeName = dto.getRepresentativeName();
        final PhoneNumber representativePhone = PhoneNumber.valueOf(dto.getRepresentativePhoneNumber());

        // Ensure uniqueness
        if (customerRepo.ofIdentity(vatNumber).isPresent()) {
            throw new IllegalArgumentException("Customer with VAT Number " + vatNumber + " already exists.");
        }

        if (repositoryFactory.users().ofIdentity(representativeUsername).isPresent()) {
            throw new IllegalArgumentException("User with username " + representativeUsername + " already exists.");
        }

        // Extract representative name parts
        final String[] nameParts = representativeName.split(" ", 2);
        final String firstName = nameParts[0];
        final String lastName = nameParts.length > 1 ? nameParts[1] : "";

        // Register system user for representative
        final Role representativeRole = ShodroneRoles.REPRESENTATIVE;
        final SystemUser representativeUser = userSvc.registerNewUser(
                representativeUsername.toString(),
                representativePassword,
                firstName,
                lastName,
                representativeEmailStr,
                Collections.singleton(representativeRole)
        );
        if (representativeUser == null) {
            throw new IllegalStateException("Failed to register representative user.");
        }
        // Build customer entity
        final Customer newCustomer = new CustomerBuilder()
                .withVATNumber(vatNumber)
                .withCustomerName(customerName)
                .withAddress(address)
                .withStatus(dto.getCustomerStatus())
                .build();

        // Link representative to customer
        newCustomer.addRepresentativeLink(
                representativeUser,
                representativeName,
                representativeEmail,
                representativePhone,
                representativePosition,
                RepresentativeStatus.ACTIVE
        );

        return customerRepo.save(newCustomer);
    }

    /**
     * Validates the input {@link RegisterCustomerDTO} to ensure all required fields are present.
     *
     * @param dto the data transfer object to validate
     * @throws IllegalArgumentException if any required field is null
     */
    private void validateCustomerDTO(final RegisterCustomerDTO dto) {
        if (dto.getVatNumber() == null || dto.getVatNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("VAT Number is required.");
        }

        if (dto.getCustomerName() == null || dto.getCustomerName().trim().isEmpty()) {
            throw new IllegalArgumentException("Customer Name is required.");
        }

        if (dto.getCustomerAddress() == null || dto.getCustomerAddress().trim().isEmpty()) {
            throw new IllegalArgumentException("Customer Address is required.");
        }

        if (dto.getRepresentativeUserName() == null || dto.getRepresentativeUserName().trim().isEmpty()) {
            throw new IllegalArgumentException("Representative Username is required.");
        }
        if (!dto.getRepresentativeUserName().matches("^[a-zA-Z0-9._-]{3,}$")) {  // example username validation
            throw new IllegalArgumentException("Representative Username must be at least 3 characters and contain only letters, digits, dots, underscores, or hyphens.");
        }

        if (dto.getRepresentativeEmail() == null || dto.getRepresentativeEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Representative Email is required.");
        }
        if (!dto.getRepresentativeEmail().matches("^[\\w\\.-]+@[\\w\\.-]+\\.\\w{2,}$")) {
            throw new IllegalArgumentException("Representative Email format is invalid.");
        }

        if (dto.getRepresentativePhoneNumber() == null || dto.getRepresentativePhoneNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Representative Phone Number is required.");
        }
        if (!dto.getRepresentativePhoneNumber().matches("\\d{9,15}")) {
            throw new IllegalArgumentException("Representative Phone Number must be numeric and between 9 and 15 digits.");
        }

        if (dto.getRepresentativePassword() == null || dto.getRepresentativePassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Representative Password is required.");
        }
        // Optionally validate password strength here

        if (dto.getRepresentativeName() == null || dto.getRepresentativeName().trim().isEmpty()) {
            throw new IllegalArgumentException("Representative Name is required.");
        }

        if (dto.getRepresentativePosition() == null || dto.getRepresentativePosition().trim().isEmpty()) {
            throw new IllegalArgumentException("Representative Position is required.");
        }
    }

}
