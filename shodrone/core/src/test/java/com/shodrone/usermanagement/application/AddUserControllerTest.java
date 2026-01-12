package com.shodrone.usermanagement.application;

import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.time.util.CurrentTimeCalendars;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.Calendar;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AddUserControllerTest {

    private AuthorizationService authz;
    private UserManagementService userSvc;
    private AddUserController controller;

    @BeforeEach
    void setUp() {
        authz = mock(AuthorizationService.class);
        userSvc = mock(UserManagementService.class);
    }

    @Test
    void shouldThrowExceptionWhenUserIsUnauthorized() {
        try (MockedStatic<AuthzRegistry> authzRegistryMock = mockStatic(AuthzRegistry.class)) {
            authzRegistryMock.when(AuthzRegistry::authorizationService).thenReturn(authz);
            authzRegistryMock.when(AuthzRegistry::userService).thenReturn(userSvc);

            doThrow(SecurityException.class)
                    .when(authz)
                    .ensureAuthenticatedUserHasAnyOf(ShodroneRoles.POWER_USER, ShodroneRoles.ADMIN);

            controller = new AddUserController();

            assertThrows(SecurityException.class, () -> controller.addUser(
                    "user1", "password", "First", "Last", "user@example.com", Set.of()
            ));
        }
    }

    @Test
    void shouldAddUserSuccessfullyWithCustomTimestamp() {
        try (MockedStatic<AuthzRegistry> authzRegistryMock = mockStatic(AuthzRegistry.class)) {
            authzRegistryMock.when(AuthzRegistry::authorizationService).thenReturn(authz);
            authzRegistryMock.when(AuthzRegistry::userService).thenReturn(userSvc);

            doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(any());

            controller = new AddUserController();

            Calendar createdOn = Calendar.getInstance();
            SystemUser mockUser = mock(SystemUser.class);

            when(userSvc.registerNewUser(
                    eq("user2"), eq("pass123"), eq("Alice"), eq("Smith"),
                    eq("alice@example.com"), anySet(), eq(createdOn))
            ).thenReturn(mockUser);

            SystemUser result = controller.addUser(
                    "user2", "pass123", "Alice", "Smith", "alice@example.com", Set.of(), createdOn
            );

            assertNotNull(result);
            assertEquals(mockUser, result);
        }
    }

    @Test
    void shouldAddUserSuccessfullyUsingCurrentTime() {
        try (MockedStatic<AuthzRegistry> authzRegistryMock = mockStatic(AuthzRegistry.class);
             MockedStatic<CurrentTimeCalendars> timeMock = mockStatic(CurrentTimeCalendars.class)) {

            authzRegistryMock.when(AuthzRegistry::authorizationService).thenReturn(authz);
            authzRegistryMock.when(AuthzRegistry::userService).thenReturn(userSvc);

            doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(any());

            Calendar now = Calendar.getInstance();
            timeMock.when(CurrentTimeCalendars::now).thenReturn(now);

            controller = new AddUserController();

            SystemUser mockUser = mock(SystemUser.class);

            when(userSvc.registerNewUser(
                    eq("johnny"), eq("pwd"), eq("Johnny"), eq("Bravo"),
                    eq("johnny@example.com"), anySet(), eq(now))
            ).thenReturn(mockUser);

            SystemUser result = controller.addUser(
                    "johnny", "pwd", "Johnny", "Bravo", "johnny@example.com", Set.of()
            );

            assertNotNull(result);
            assertEquals(mockUser, result);
        }
    }

}

