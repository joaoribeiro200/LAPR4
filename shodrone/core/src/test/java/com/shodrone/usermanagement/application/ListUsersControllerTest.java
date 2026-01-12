package com.shodrone.usermanagement.application;

import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ListUsersControllerTest {

    private AuthorizationService authz;
    private UserManagementService userSvc;
    private ListUsersController controller;

    @BeforeEach
    void setUp() {
        authz = mock(AuthorizationService.class);
        userSvc = mock(UserManagementService.class);
    }

    @Test
    void shouldThrowExceptionIfUserNotAuthorizedToListUsers() {
        try (MockedStatic<AuthzRegistry> authzRegistryMock = mockStatic(AuthzRegistry.class)) {
            authzRegistryMock.when(AuthzRegistry::authorizationService).thenReturn(authz);
            authzRegistryMock.when(AuthzRegistry::userService).thenReturn(userSvc);

            doThrow(SecurityException.class)
                    .when(authz)
                    .ensureAuthenticatedUserHasAnyOf(ShodroneRoles.POWER_USER, ShodroneRoles.ADMIN);

            controller = new ListUsersController();

            assertThrows(SecurityException.class, () -> controller.allUsers());
        }
    }

    @Test
    void shouldReturnAllUsersWhenAuthorized() {
        try (MockedStatic<AuthzRegistry> authzRegistryMock = mockStatic(AuthzRegistry.class)) {
            authzRegistryMock.when(AuthzRegistry::authorizationService).thenReturn(authz);
            authzRegistryMock.when(AuthzRegistry::userService).thenReturn(userSvc);

            doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(any());

            controller = new ListUsersController();

            SystemUser user1 = mock(SystemUser.class);
            SystemUser user2 = mock(SystemUser.class);

            when(userSvc.allUsers()).thenReturn(Arrays.asList(user1, user2));

            Iterable<SystemUser> result = controller.allUsers();

            assertNotNull(result);
            assertTrue(result.iterator().hasNext());
        }
    }

    @Test
    void shouldFindUserByUsername() {
        try (MockedStatic<AuthzRegistry> authzRegistryMock = mockStatic(AuthzRegistry.class)) {
            authzRegistryMock.when(AuthzRegistry::authorizationService).thenReturn(authz);
            authzRegistryMock.when(AuthzRegistry::userService).thenReturn(userSvc);

            Username username = Username.valueOf("testuser");
            SystemUser user = mock(SystemUser.class);

            when(userSvc.userOfIdentity(username)).thenReturn(Optional.of(user));

            controller = new ListUsersController();

            Optional<SystemUser> result = controller.find(username);

            assertTrue(result.isPresent());
            assertEquals(user, result.get());
        }
    }

    @Test
    void shouldReturnEmptyOptionalWhenUserNotFound() {
        try (MockedStatic<AuthzRegistry> authzRegistryMock = mockStatic(AuthzRegistry.class)) {
            authzRegistryMock.when(AuthzRegistry::authorizationService).thenReturn(authz);
            authzRegistryMock.when(AuthzRegistry::userService).thenReturn(userSvc);

            Username username = Username.valueOf("nonexistent");

            when(userSvc.userOfIdentity(username)).thenReturn(Optional.empty());

            controller = new ListUsersController();

            Optional<SystemUser> result = controller.find(username);

            assertTrue(result.isEmpty());
        }
    }
}
