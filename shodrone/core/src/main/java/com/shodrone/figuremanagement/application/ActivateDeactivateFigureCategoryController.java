package com.shodrone.figuremanagement.application;

import com.shodrone.figuremanagement.domain.FigureCategory;
import com.shodrone.figuremanagement.dto.FigureCategoryDTO;
import com.shodrone.figuremanagement.repositories.FigureCategoryRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class ActivateDeactivateFigureCategoryController {
    private final AuthorizationService authz;

    private final FigureCategoryRepository repository;

    public ActivateDeactivateFigureCategoryController(AuthorizationService authz, FigureCategoryRepository repository) {
        this.authz = authz;
        this.repository = repository;
    }

    public List<FigureCategoryDTO> listAllCategories() {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        List<FigureCategory> categories = StreamSupport.stream(repository.findAll().spliterator(), false)
                .collect(Collectors.toList());
        return categories.stream()
                .map(FigureCategory::toDTO)
                .collect(Collectors.toList());
    }
    public void changeCategoryStatus(Long id, String newStatus) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        Optional<FigureCategory> optionalCategory = repository.findById(id);
        if (optionalCategory.isEmpty()) {
            throw new IllegalArgumentException("Figure category not found.");
        }

        FigureCategory category = optionalCategory.get();

        if ("ACTIVE".equalsIgnoreCase(newStatus)) {
            category.activate();
        } else if ("INACTIVE".equalsIgnoreCase(newStatus)) {
            category.deactivate();
        } else {
            throw new IllegalArgumentException("Invalid status. Allowed values are: ACTIVE, INACTIVE.");
        }

        repository.save(category);
    }
}
