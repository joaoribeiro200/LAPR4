package com.shodrone.figuremanagement.application;

import com.shodrone.figuremanagement.domain.FigureCategory;
import com.shodrone.figuremanagement.dto.FigureCategoryDTO;
import com.shodrone.figuremanagement.repositories.FigureCategoryRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ListFigureCategoryControllerTest {
    @Mock
    private AuthorizationService authz;
    @Mock
    private FigureCategoryRepository repository;
    private ListFigureCategoryController victim;

    @BeforeEach
    void setUp() {
        authz = mock(AuthorizationService.class);
        repository = mock(FigureCategoryRepository.class);
        victim = new ListFigureCategoryController(authz, repository);
    }
    @Test
    void shouldThrowUnauthorizedExceptionWhenUserIsNotAuthorized() {
        doThrow(new RuntimeException("Unauthorized")).when(authz)
                .ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        assertThrows(RuntimeException.class, () -> victim.listAllCategories());

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
        verifyNoInteractions(repository);
    }

    @Test
    void shouldReturnEmptyListWhenNoCategoriesExist() {
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        when(repository.findAll()).thenReturn(List.of());

        List<FigureCategoryDTO> result = victim.listAllCategories();

        assertTrue(result.isEmpty());
        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
        verify(repository).findAll();
    }

    @Test
    void shouldReturnListOfCategories() {
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        FigureCategory category1 = mock(FigureCategory.class);
        FigureCategory category2 = mock(FigureCategory.class);
        when(category1.toDTO()).thenReturn(new FigureCategoryDTO("1L", "Category 1", "ACTIVE", null, null));
        when(category2.toDTO()).thenReturn(new FigureCategoryDTO("2L", "Category 2", "INACTIVE", null, null));
        when(repository.findAll()).thenReturn(Arrays.asList(category1, category2));

        List<FigureCategoryDTO> result = victim.listAllCategories();

        assertEquals(2, result.size());
        assertEquals("Category 1", result.get(0).getName());
        assertEquals("Category 2", result.get(1).getName());
        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
        verify(repository).findAll();
    }
}