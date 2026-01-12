package com.shodrone.presentation.figures;

import com.shodrone.figuremanagement.application.ListFigureCategoryController;
import com.shodrone.figuremanagement.dto.FigureCategoryDTO;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.List;

public class ListFigureCategoriesUI {
    private final ListFigureCategoryController controller = new ListFigureCategoryController(AuthzRegistry.authorizationService(),PersistenceContext.repositories().figureCategories());

    public boolean show() {
        System.out.println("\nList of Figure Categories:");

        try {
            List<FigureCategoryDTO> categories = controller.listAllCategories();
            if (categories.isEmpty()) {
                System.out.println("No figure categories found.");
            } else {
                for (FigureCategoryDTO category : categories) {
                    System.out.printf("ID: %s, Name: %s, Status: %s, Created By: %s, Created On: %s%n",
                            category.getId(), category.getName(), category.getStatus(),
                            category.getLastUpdatedOn(), category.getCreatedOn());
                }
            }
            return true; // Return true if the operation is successful
        } catch (Exception e) {
            System.out.println("Error retrieving figure categories: " + e.getMessage());
            return false; // Return false if an exception occurs
        }
    }
}
