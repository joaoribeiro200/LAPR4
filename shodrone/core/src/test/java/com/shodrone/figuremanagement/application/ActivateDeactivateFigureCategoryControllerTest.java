package com.shodrone.figuremanagement.application;

import com.shodrone.figuremanagement.domain.FigureCategory;
import com.shodrone.figuremanagement.repositories.FigureCategoryRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.exceptions.UnauthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ActivateDeactivateFigureCategoryControllerTest {
    @Mock
    private AuthorizationService authz;
    @Mock
    private FigureCategoryRepository repository;
    private ActivateDeactivateFigureCategoryController victim;

    @BeforeEach
    void setUp() {
        authz = mock(AuthorizationService.class);
        repository = mock(FigureCategoryRepository.class);
        victim = new ActivateDeactivateFigureCategoryController(authz, repository);
    }

    @Test
    void shouldThrowUnauthorizedExceptionWhenUserIsNotAuthorized() {
        doThrow(UnauthorizedException.class).when(authz)
                .ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        assertThrows(UnauthorizedException.class, () -> victim.changeCategoryStatus(1L, "ACTIVE"));

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
        verifyNoInteractions(repository);
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenCategoryNotFound() {
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> victim.changeCategoryStatus(1L, "ACTIVE"));

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
        verify(repository).findById(1L);
    }

    @Test
    void shouldThrowIllegalArgumentExceptionForInvalidStatus() {
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        FigureCategory category = mock(FigureCategory.class);
        when(repository.findById(1L)).thenReturn(Optional.of(category));

        assertThrows(IllegalArgumentException.class, () -> victim.changeCategoryStatus(1L, "INVALID_STATUS"));

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
        verify(repository).findById(1L);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void shouldActivateCategorySuccessfully() {
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        FigureCategory category = mock(FigureCategory.class);
        when(repository.findById(1L)).thenReturn(Optional.of(category));

        victim.changeCategoryStatus(1L, "ACTIVE");

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
        verify(repository).findById(1L);
        verify(category).activate();
        verify(repository).save(category);
    }

    @Test
    void shouldDeactivateCategorySuccessfully() {
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        FigureCategory category = mock(FigureCategory.class);
        when(repository.findById(1L)).thenReturn(Optional.of(category));

        victim.changeCategoryStatus(1L, "INACTIVE");

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
        verify(repository).findById(1L);
        verify(category).deactivate();
        verify(repository).save(category);
    }
}