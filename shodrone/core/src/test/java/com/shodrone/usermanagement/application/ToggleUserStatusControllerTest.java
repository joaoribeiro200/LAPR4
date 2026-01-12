package com.shodrone.usermanagement.application;

import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ToggleUserStatusControllerTest {

    private AuthorizationService authz;
    private UserManagementService userSvc;
    private ToggleUserStatusController controller;

    @BeforeEach
    void setUp() {
        authz = mock(AuthorizationService.class);
        userSvc = mock(UserManagementService.class);
    }

    @Test
    void shouldThrowExceptionWhenUserNotAuthorizedToListUsers() {
        try (MockedStatic<AuthzRegistry> authzMock = mockStatic(AuthzRegistry.class)) {
            authzMock.when(AuthzRegistry::authorizationService).thenReturn(authz);
            authzMock.when(AuthzRegistry::userService).thenReturn(userSvc);

            doThrow(SecurityException.class)
                    .when(authz)
                    .ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

            controller = new ToggleUserStatusController();

            assertThrows(SecurityException.class, () -> controller.allUsers());
        }
    }

    @Test
    void shouldReturnAllUsersWhenAuthorized() {
        try (MockedStatic<AuthzRegistry> authzMock = mockStatic(AuthzRegistry.class)) {
            authzMock.when(AuthzRegistry::authorizationService).thenReturn(authz);
            authzMock.when(AuthzRegistry::userService).thenReturn(userSvc);

            doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(any());

            SystemUser user1 = mock(SystemUser.class);
            SystemUser user2 = mock(SystemUser.class);

            when(userSvc.allUsers()).thenReturn(Arrays.asList(user1, user2));

            controller = new ToggleUserStatusController();

            Iterable<SystemUser> result = controller.allUsers();

            assertNotNull(result);
            assertTrue(result.iterator().hasNext());
        }
    }

    @Test
    void shouldDeactivateUserSuccessfully() {
        try (MockedStatic<AuthzRegistry> authzMock = mockStatic(AuthzRegistry.class)) {
            authzMock.when(AuthzRegistry::authorizationService).thenReturn(authz);
            authzMock.when(AuthzRegistry::userService).thenReturn(userSvc);

            SystemUser user = mock(SystemUser.class);
            when(userSvc.deactivateUser(user)).thenReturn(user);
            doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(any());

            controller = new ToggleUserStatusController();

            SystemUser result = controller.deactivateUser(user);

            assertNotNull(result);
            verify(userSvc).deactivateUser(user);
        }
    }

    @Test
    void shouldActivateUserSuccessfully() {
        try (MockedStatic<AuthzRegistry> authzMock = mockStatic(AuthzRegistry.class)) {
            authzMock.when(AuthzRegistry::authorizationService).thenReturn(authz);
            authzMock.when(AuthzRegistry::userService).thenReturn(userSvc);

            SystemUser user = mock(SystemUser.class);
            when(userSvc.activateUser(user)).thenReturn(user);
            doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(any());

            controller = new ToggleUserStatusController();

            SystemUser result = controller.activateUser(user);

            assertNotNull(result);
            verify(userSvc).activateUser(user);
        }
    }

    @Test
    void shouldThrowExceptionIfNotAuthorizedToDeactivateUser() {
        try (MockedStatic<AuthzRegistry> authzMock = mockStatic(AuthzRegistry.class)) {
            authzMock.when(AuthzRegistry::authorizationService).thenReturn(authz);
            authzMock.when(AuthzRegistry::userService).thenReturn(userSvc);

            SystemUser user = mock(SystemUser.class);

            doThrow(SecurityException.class)
                    .when(authz)
                    .ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

            controller = new ToggleUserStatusController();

            assertThrows(SecurityException.class, () -> controller.deactivateUser(user));
        }
    }

    @Test
    void shouldThrowExceptionIfNotAuthorizedToActivateUser() {
        try (MockedStatic<AuthzRegistry> authzMock = mockStatic(AuthzRegistry.class)) {
            authzMock.when(AuthzRegistry::authorizationService).thenReturn(authz);
            authzMock.when(AuthzRegistry::userService).thenReturn(userSvc);

            SystemUser user = mock(SystemUser.class);

            doThrow(SecurityException.class)
                    .when(authz)
                    .ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

            controller = new ToggleUserStatusController();

            assertThrows(SecurityException.class, () -> controller.activateUser(user));
        }
    }
}
