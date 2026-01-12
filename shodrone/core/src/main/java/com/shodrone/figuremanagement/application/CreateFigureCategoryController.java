package com.shodrone.figuremanagement.application;

import com.shodrone.figuremanagement.domain.FigureCategory;
import com.shodrone.figuremanagement.domain.FigureCategoryStatus;
import com.shodrone.figuremanagement.domain.valueobjects.CategoryName;
import com.shodrone.figuremanagement.dto.FigureCategoryDTO;
import com.shodrone.figuremanagement.repositories.FigureCategoryRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

/**
 * Controller responsible for creating a new FigureCategory.
 */
@UseCaseController
public class CreateFigureCategoryController {

    private final AuthorizationService authz;
    private final FigureCategoryRepository repository;

    public CreateFigureCategoryController(AuthorizationService authz, FigureCategoryRepository repository) {
        this.authz = authz;
        this.repository = repository;
    }

    /**
     * Creates a new FigureCategory using a DTO.
     * @param dto DTO containing the data for the category
     * @return DTO of the persisted category
     */
    public FigureCategoryDTO createFigureCategory(final FigureCategoryDTO dto) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        // Validate if a category with the same name already exists
        CategoryName name = new CategoryName(dto.getName());
        if (repository.findByName(name).isPresent()) {
            throw new IntegrityViolationException("A category with this name already exists.");
        }

        FigureCategoryStatus status = FigureCategoryStatus.valueOf(dto.getStatus());

        // Create and save the new category
        final FigureCategory entity = new FigureCategory(name);
        entity.status = status;
        final FigureCategory saved = repository.save(entity);

        // Return the saved entity as a DTO
        return saved.toDTO();
    }
}