package com.shodrone.presentation.figures;

import com.shodrone.figuremanagement.application.EditFigureCategoryController;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;

public class EditFigureCategoryUI {
    private final EditFigureCategoryController controller = new EditFigureCategoryController(AuthzRegistry.authorizationService(),PersistenceContext.repositories().figureCategories());

    public boolean show() {
        System.out.println("\nEdit Figure Category");

        final Long id = Console.readLong("Category ID: ");
        final String newName = Console.readLine("New Category Name: ");

        try {
            // Call the controller to edit the category name
            controller.editFigureCategoryName(id, newName);

            System.out.println("Figure Category successfully updated.");
            return true;
        } catch (Exception e) {
            System.out.println("Error updating Figure Category: " + e.getMessage());
            return false;
        }
    }
}
