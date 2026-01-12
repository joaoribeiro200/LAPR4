package com.shodrone.customermanagement.application;

import com.shodrone.customermanagement.DTO.RegisterCustomerDTO;
import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.enums.CustomerStatus;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import com.shodrone.customermanagement.repositories.CustomerRepository;
import com.shodrone.infrastructure.persistence.RepositoryFactory;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RegisterCustomerControllerTest {

    private AuthorizationService authz;
    private UserManagementService userSvc;
    private CustomerRepository customerRepo;
    private RepositoryFactory repositoryFactory;
    private UserRepository userRepo;

    private RegisterCustomerController controller;

    @BeforeEach
    void setUp() {
        authz = mock(AuthorizationService.class);
        userSvc = mock(UserManagementService.class);
        customerRepo = mock(CustomerRepository.class);
        repositoryFactory = mock(RepositoryFactory.class);
        userRepo = mock(UserRepository.class);

        when(repositoryFactory.customers()).thenReturn(customerRepo);
        when(repositoryFactory.users()).thenReturn(userRepo);
    }

    @Test
    void shouldThrowUnauthorizedExceptionWhenUserNotAuthorized() {
        try (MockedStatic<AuthzRegistry> authzRegistryMock = mockStatic(AuthzRegistry.class);
             MockedStatic<com.shodrone.infrastructure.persistence.PersistenceContext> persistenceMock = mockStatic(com.shodrone.infrastructure.persistence.PersistenceContext.class)) {

            authzRegistryMock.when(AuthzRegistry::authorizationService).thenReturn(authz);
            authzRegistryMock.when(AuthzRegistry::userService).thenReturn(userSvc);
            persistenceMock.when(com.shodrone.infrastructure.persistence.PersistenceContext::repositories).thenReturn(repositoryFactory);

            doThrow(RuntimeException.class).when(authz)
                    .ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.CRM_MANAGER, ShodroneRoles.POWER_USER);

            controller = new RegisterCustomerController();

            RegisterCustomerDTO dto = mock(RegisterCustomerDTO.class);

            assertThrows(RuntimeException.class, () -> controller.registerCustomer(dto));
            verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        }
    }

    @Test
    void shouldThrowIllegalArgumentExceptionIfCustomerAlreadyExists() {
        try (MockedStatic<AuthzRegistry> authzRegistryMock = mockStatic(AuthzRegistry.class);
             MockedStatic<com.shodrone.infrastructure.persistence.PersistenceContext> persistenceMock = mockStatic(com.shodrone.infrastructure.persistence.PersistenceContext.class)) {

            authzRegistryMock.when(AuthzRegistry::authorizationService).thenReturn(authz);
            authzRegistryMock.when(AuthzRegistry::userService).thenReturn(userSvc);
            persistenceMock.when(com.shodrone.infrastructure.persistence.PersistenceContext::repositories).thenReturn(repositoryFactory);

            doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(any());

            controller = new RegisterCustomerController();

            RegisterCustomerDTO dto = mock(RegisterCustomerDTO.class);
            when(dto.getVatNumber()).thenReturn("123456789");
            when(dto.getCustomerName()).thenReturn("Test Customer");
            when(dto.getCustomerAddress()).thenReturn("Test Address");
            when(dto.getRepresentativeUserName()).thenReturn("repuser");
            when(dto.getRepresentativeEmail()).thenReturn("rep@example.com");
            when(dto.getRepresentativePhoneNumber()).thenReturn("123456789");
            when(dto.getRepresentativePassword()).thenReturn("password");
            when(dto.getRepresentativeName()).thenReturn("John Doe");
            when(dto.getRepresentativePosition()).thenReturn("Manager");
            when(dto.getCustomerStatus()).thenReturn(CustomerStatus.REGULAR);

            when(customerRepo.ofIdentity(VATNumber.valueOf("123456789"))).thenReturn(Optional.of(mock(Customer.class)));

            assertThrows(IllegalArgumentException.class, () -> controller.registerCustomer(dto));
        }
    }

    @Test
    void shouldRegisterCustomerSuccessfully() {
        try (MockedStatic<AuthzRegistry> authzRegistryMock = mockStatic(AuthzRegistry.class);
             MockedStatic<com.shodrone.infrastructure.persistence.PersistenceContext> persistenceMock = mockStatic(com.shodrone.infrastructure.persistence.PersistenceContext.class)) {

            authzRegistryMock.when(AuthzRegistry::authorizationService).thenReturn(authz);
            authzRegistryMock.when(AuthzRegistry::userService).thenReturn(userSvc);
            persistenceMock.when(com.shodrone.infrastructure.persistence.PersistenceContext::repositories).thenReturn(repositoryFactory);

            doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(any());

            controller = new RegisterCustomerController();

            RegisterCustomerDTO dto = mock(RegisterCustomerDTO.class);
            when(dto.getVatNumber()).thenReturn("123456789");
            when(dto.getCustomerName()).thenReturn("Test Customer");
            when(dto.getCustomerAddress()).thenReturn("Test Address");
            when(dto.getRepresentativeUserName()).thenReturn("repuser");
            when(dto.getRepresentativeEmail()).thenReturn("rep@example.com");
            when(dto.getRepresentativePhoneNumber()).thenReturn("123456789");
            when(dto.getRepresentativePassword()).thenReturn("password");
            when(dto.getRepresentativeName()).thenReturn("John Doe");
            when(dto.getRepresentativePosition()).thenReturn("Manager");
            when(dto.getCustomerStatus()).thenReturn(CustomerStatus.REGULAR);

            when(customerRepo.ofIdentity(any())).thenReturn(Optional.empty());
            when(userRepo.ofIdentity(any())).thenReturn(Optional.empty());

            SystemUser systemUser = mock(SystemUser.class);
            when(userSvc.registerNewUser(
                    anyString(), anyString(), anyString(), anyString(), anyString(), anySet())
            ).thenReturn(systemUser);

            when(customerRepo.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

            Customer result = controller.registerCustomer(dto);

            assertNotNull(result);
            assertEquals(CustomerStatus.REGULAR, result.status());
            verify(customerRepo).save(any());
        }
    }
}
