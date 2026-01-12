package com.shodrone.presentation.figures;

import com.shodrone.figuremanagement.application.CreateFigureCategoryController;
import com.shodrone.figuremanagement.domain.FigureCategoryStatus;
import com.shodrone.figuremanagement.dto.FigureCategoryDTO;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;

public class RegisterFigureCategoryUI {

    private final CreateFigureCategoryController controller = new CreateFigureCategoryController(AuthzRegistry.authorizationService(), PersistenceContext.repositories().figureCategories());

    public boolean show() {
        System.out.println("\nRegister New Figure Category");

        // Read input from the user
        final String name = Console.readLine("Category Name: ");
        final FigureCategoryStatus status = selectStatus();

        try {
            FigureCategoryDTO dto = new FigureCategoryDTO(null, name, status.name(), null, null);
            FigureCategoryDTO createdCategory = controller.createFigureCategory(dto);

            System.out.println("Figure Category successfully created: " + createdCategory.getName());
            return true;
        } catch (Exception e) {
            System.out.println("Error creating Figure Category: " + e.getMessage());
            return false;
        }
    }

    private FigureCategoryStatus selectStatus() {
        System.out.println("Select Status:");
        FigureCategoryStatus[] statuses = FigureCategoryStatus.values();
        for (int i = 0; i < statuses.length; i++) {
            System.out.printf("%d - %s%n", i + 1, statuses[i].name());
        }

        int choice;
        do {
            choice = Console.readInteger("Enter the number corresponding to the status: ");
        } while (choice < 1 || choice > statuses.length);
        return statuses[choice - 1];
    }

}