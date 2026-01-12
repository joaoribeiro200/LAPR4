package com.shodrone.figuremanagement.application;

import com.shodrone.figuremanagement.domain.FigureCategory;
import com.shodrone.figuremanagement.dto.FigureCategoryDTO;
import com.shodrone.figuremanagement.repositories.FigureCategoryRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class ListFigureCategoryController {
    private final AuthorizationService authz;

    private final FigureCategoryRepository repository;

    public ListFigureCategoryController(AuthorizationService authz, FigureCategoryRepository repository) {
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
}