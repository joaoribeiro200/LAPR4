package com.shodrone.figuremanagement.application;

import com.shodrone.figuremanagement.domain.FigureCategory;
import com.shodrone.figuremanagement.domain.valueobjects.CategoryName;
import com.shodrone.figuremanagement.repositories.FigureCategoryRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

import java.util.Optional;

public class EditFigureCategoryController {
    private final AuthorizationService authz;

    private final FigureCategoryRepository repository;

    public EditFigureCategoryController(AuthorizationService authz, FigureCategoryRepository repository) {
        this.authz = authz;
        this.repository = repository;
    }

    public void editFigureCategoryName(Long id, String newName) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        Optional<FigureCategory> optionalCategory = repository.findById(id);
        if (optionalCategory.isEmpty()) {
            throw new IllegalArgumentException("Figure category not found.");
        }

        FigureCategory category = optionalCategory.get();
        category.updateName(new CategoryName(newName));
        repository.save(category);
    }
}
