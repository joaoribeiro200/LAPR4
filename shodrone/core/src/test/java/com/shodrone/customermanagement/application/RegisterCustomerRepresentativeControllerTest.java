package com.shodrone.customermanagement.application;

import com.shodrone.customermanagement.DTO.CustomerRepresentativeDTO;
import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.domain.enums.RepresentativeStatus;
import com.shodrone.customermanagement.domain.valueobjects.Email;
import com.shodrone.customermanagement.domain.valueobjects.PhoneNumber;
import com.shodrone.customermanagement.repositories.CustomerRepresentativeRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.general.domain.model.EmailAddress;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RegisterCustomerRepresentativeControllerTest {

    private CustomerRepresentativeRepository representativeRepo;
    private AuthorizationService authz;
    private UserManagementService userSvc;
    private RegisterCustomerRepresentativeController controller;

    @BeforeEach
    void setUp() {
        representativeRepo = mock(CustomerRepresentativeRepository.class);
        authz = mock(AuthorizationService.class);
        userSvc = mock(UserManagementService.class);

        try (MockedStatic<AuthzRegistry> mockedRegistry = mockStatic(AuthzRegistry.class)) {
            mockedRegistry.when(AuthzRegistry::authorizationService).thenReturn(authz);
            mockedRegistry.when(AuthzRegistry::userService).thenReturn(userSvc);
            controller = new RegisterCustomerRepresentativeController(representativeRepo);
        }
    }

    @Test
    void testRegisterRepresentative_Success() {
        String usernameStr = "repUser";
        String phone = "910000000";
        String position = "Sales";

        Username username = Username.valueOf(usernameStr);
        EmailAddress emailAddress = EmailAddress.valueOf("rep@shodrone.com");
        Name name = Name.valueOf("Rep Name", "Last");
        SystemUser user = mock(SystemUser.class);
        CustomerRepresentative rep = mock(CustomerRepresentative.class);
        CustomerRepresentativeDTO dto = mock(CustomerRepresentativeDTO.class);

        when(userSvc.userOfIdentity(username)).thenReturn(Optional.of(user));
        when(user.hasAny(ShodroneRoles.REPRESENTATIVE)).thenReturn(true);
        when(representativeRepo.existsBySystemUser(user)).thenReturn(false);
        when(user.name()).thenReturn(name);
        when(user.email()).thenReturn(emailAddress);
        when(representativeRepo.save(any())).thenReturn(rep);
        when(rep.toDTO()).thenReturn(dto);

        CustomerRepresentativeDTO result = controller.registerRepresentative(usernameStr, phone, position);

        assertEquals(dto, result);
        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        verify(representativeRepo).save(any());
    }

    @Test
    void testRegisterRepresentative_UserNotFound() {
        when(userSvc.userOfIdentity(any())).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                controller.registerRepresentative("nonexistent", "910000000", "Manager"));
        assertTrue(ex.getMessage().contains("not found"));
    }

    @Test
    void testRegisterRepresentative_UserWithoutRepresentativeRole() {
        SystemUser user = mock(SystemUser.class);
        when(userSvc.userOfIdentity(any())).thenReturn(Optional.of(user));
        when(user.hasAny(ShodroneRoles.REPRESENTATIVE)).thenReturn(false);
        when(user.username()).thenReturn(Username.valueOf("badUser"));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                controller.registerRepresentative("badUser", "910000000", "Support"));
        assertTrue(ex.getMessage().contains("does not have the 'REPRESENTATIVE' role"));
    }

    @Test
    void testRegisterRepresentative_UserAlreadyRegistered() {
        SystemUser user = mock(SystemUser.class);
        when(userSvc.userOfIdentity(any())).thenReturn(Optional.of(user));
        when(user.hasAny(ShodroneRoles.REPRESENTATIVE)).thenReturn(true);
        when(representativeRepo.existsBySystemUser(user)).thenReturn(true);
        when(user.username()).thenReturn(Username.valueOf("alreadyReg"));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                controller.registerRepresentative("alreadyReg", "910000000", "Sales"));
        assertTrue(ex.getMessage().contains("already registered"));
    }

    @Test
    void testAllRepresentativeUsers_FiltersCorrectly() {
        SystemUser user1 = mock(SystemUser.class);
        SystemUser user2 = mock(SystemUser.class);

        when(user1.hasAny(ShodroneRoles.REPRESENTATIVE)).thenReturn(true);
        when(user2.hasAny(ShodroneRoles.REPRESENTATIVE)).thenReturn(true);

        when(representativeRepo.existsBySystemUser(user1)).thenReturn(false);
        when(representativeRepo.existsBySystemUser(user2)).thenReturn(true);

        when(userSvc.allUsers()).thenReturn(List.of(user1, user2));

        Iterable<SystemUser> result = controller.allRepresentativeUsers();

        assertNotNull(result);
        assertTrue(result.iterator().hasNext());
        assertEquals(user1, result.iterator().next());

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
    }
}
