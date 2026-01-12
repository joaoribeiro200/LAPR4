package com.shodrone.figuremanagement.application;

import com.shodrone.figuremanagement.domain.FigureCategory;
import com.shodrone.figuremanagement.domain.FigureCategoryStatus;
import com.shodrone.figuremanagement.domain.valueobjects.CategoryName;
import com.shodrone.figuremanagement.dto.FigureCategoryDTO;
import com.shodrone.figuremanagement.repositories.FigureCategoryRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.exceptions.UnauthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CreateFigureCategoryControllerTest {

    @Mock
    private AuthorizationService authz;
    @Mock
    private FigureCategoryRepository repository;
    private CreateFigureCategoryController victim;

    @BeforeEach
    void setUp() {
        authz = mock(AuthorizationService.class);
        repository = mock(FigureCategoryRepository.class);
        victim = new CreateFigureCategoryController(authz, repository);
    }

    @Test
    void shouldThrowUnauthorizedExceptionWhenUserIsNotAuthorized() {
        doThrow(UnauthorizedException.class).when(authz)
                .ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        FigureCategoryDTO dto = mock(FigureCategoryDTO.class);

        assertThrows(UnauthorizedException.class, () -> {
            victim.createFigureCategory(dto);
        });

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
    }

    @Test
    void shouldThrowIntegrityViolationExceptionWhenCategoryAlreadyExistsInRepository() {
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        CategoryName categoryNameVO = new CategoryName("Test Category");
        when(repository.findByName(categoryNameVO)).thenReturn(Optional.of(mock(FigureCategory.class)));

        FigureCategoryDTO dto = mock(FigureCategoryDTO.class);
        when(dto.getName()).thenReturn(categoryNameVO.name());

        assertThrows(IntegrityViolationException.class, () -> {
            victim.createFigureCategory(dto);
        });

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
        verify(repository).findByName(categoryNameVO);
    }

    @Test
    void shouldSuccessfullyCreateValidFigureCategory() {
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        CategoryName categoryNameVO = new CategoryName("Test Category");
        when(repository.findByName(categoryNameVO)).thenReturn(Optional.empty());

        FigureCategoryDTO dto = new FigureCategoryDTO(
                null,
                categoryNameVO.name(),
                "ACTIVE",
                null,
                null
        );

        FigureCategory savedEntity = new FigureCategory(categoryNameVO);
        savedEntity.status = FigureCategoryStatus.valueOf(dto.getStatus());
        when(repository.save(savedEntity)).thenReturn(savedEntity);

        FigureCategoryDTO result = victim.createFigureCategory(dto);

        assertEquals(categoryNameVO.name(), result.getName());
        assertEquals(FigureCategoryStatus.valueOf(dto.getStatus()), savedEntity.status);

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);
        verify(repository).findByName(categoryNameVO);
        verify(repository).save(savedEntity);
    }


}