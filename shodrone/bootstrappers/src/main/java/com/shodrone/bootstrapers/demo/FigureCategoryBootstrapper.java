package com.shodrone.bootstrapers.demo;

import com.shodrone.figuremanagement.application.CreateFigureCategoryController;
import com.shodrone.figuremanagement.dto.FigureCategoryDTO;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.actions.Action;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Optional;

public class FigureCategoryBootstrapper implements Action {
    private static final Logger LOGGER = LogManager.getLogger(FigureCategoryBootstrapper.class);

    private final CreateFigureCategoryController controller =
            new CreateFigureCategoryController(
                    AuthzRegistry.authorizationService(),
                    PersistenceContext.repositories().figureCategories()
            );

    @Override
    public boolean execute() {
        LOGGER.info("Bootstrapping Figure categories...");

        addFigureCategories("Category A", "ACTIVE");
        addFigureCategories("Category B", "ACTIVE");
        addFigureCategories("Category C", "ACTIVE");

        LOGGER.info("Figure categories bootstrapping complete.");
        return true;
    }

    private Optional<FigureCategoryDTO> addFigureCategories(final String categoryName, final String status) {
        try {
            LOGGER.debug("Adding figure category {}", categoryName);
            FigureCategoryDTO dto = new FigureCategoryDTO(null, categoryName, status, null, null);
            FigureCategoryDTO created = controller.createFigureCategory(dto);
            LOGGER.info("-> Added figure category {} (id={})", categoryName, created.getId());
            return Optional.of(created);
        } catch (IntegrityViolationException e) {
            LOGGER.warn("Assuming figure category {} already exists ({}: {})",
                    categoryName, e.getClass().getSimpleName(), e.getMessage());
            return Optional.empty();
        } catch (IllegalArgumentException e) {
            LOGGER.error("Failed to add figure category {}: {}",
                    categoryName, e.getMessage());
            return Optional.empty();
        }
    }
}