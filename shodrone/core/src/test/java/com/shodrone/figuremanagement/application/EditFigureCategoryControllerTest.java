package com.shodrone.figuremanagement.application;

import com.shodrone.figuremanagement.domain.FigureCategory;
import com.shodrone.figuremanagement.domain.valueobjects.CategoryName;
import com.shodrone.figuremanagement.dto.FigureCategoryDTO;
import com.shodrone.figuremanagement.repositories.FigureCategoryRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.exceptions.UnauthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EditFigureCategoryControllerTest {
    @Mock
    private AuthorizationService authz;
    @Mock
    private FigureCategoryRepository repository;
    private EditFigureCategoryController victim;

    @BeforeEach
    void setUp() {
        authz = mock(AuthorizationService.class);
        repository = mock(FigureCategoryRepository.class);
        victim = new EditFigureCategoryController(authz, repository);
    }

    @Test
    void shouldThrowUnauthorizedExceptionWhenUserIsNotAuthorized() {
        doThrow(UnauthorizedException.class).when(authz)
                .ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        FigureCategoryDTO dto = mock(FigureCategoryDTO.class);
        when(dto.getId()).thenReturn("1"); // Mock the ID to return a valid value
        when(dto.getName()).thenReturn("Test Name"); // Mock the name if needed

        assertThrows(UnauthorizedException.class, () -> {
            victim.editFigureCategoryName(Long.valueOf(dto.getId()), dto.getName());
        });

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
    }
    @Test
    void shouldThrowIllegalArgumentExceptionWhenCategoryNotFound() {
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        Long invalidId = 1L;
        when(repository.findById(invalidId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            victim.editFigureCategoryName(invalidId, "New Name");
        });

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
        verify(repository).findById(invalidId);
    }

    @Test
    void shouldSuccessfullyEditFigureCategoryName() {
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        Long validId = 1L;
        FigureCategory category = mock(FigureCategory.class);
        when(repository.findById(validId)).thenReturn(Optional.of(category));

        String newName = "Updated Name";
        doNothing().when(category).updateName(new CategoryName(newName));
        when(repository.save(category)).thenReturn(category);

        victim.editFigureCategoryName(validId, newName);

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
        verify(repository).findById(validId);
        verify(category).updateName(new CategoryName(newName));
        verify(repository).save(category);
    }

}