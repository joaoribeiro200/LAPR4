package com.shodrone.presentation.figures;

import com.shodrone.figuremanagement.application.ActivateDeactivateFigureCategoryController;
import com.shodrone.figuremanagement.dto.FigureCategoryDTO;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.List;
import java.util.Scanner;

public class ActivateDeactivateFigureCategoryUI {
    private final ActivateDeactivateFigureCategoryController controller =
            new ActivateDeactivateFigureCategoryController(AuthzRegistry.authorizationService(), PersistenceContext.repositories().figureCategories());

    public boolean show() {
        System.out.println("\nList of Figure Categories:");

        try {
            List<FigureCategoryDTO> categories = controller.listAllCategories();
            if (categories.isEmpty()) {
                System.out.println("No figure categories found.");
                return false;
            }

            // Display the list of categories
            for (FigureCategoryDTO category : categories) {
                System.out.printf("ID: %s, Name: %s, Status: %s, Created By: %s, Created On: %s%n",
                        category.getId(), category.getName(), category.getStatus(),
                        category.getLastUpdatedOn(), category.getCreatedOn());
            }

            // Get user input for category ID
            Scanner scanner = new Scanner(System.in);
            System.out.print("\nEnter the ID of the category to change its status: ");
            Long id = scanner.nextLong();
            scanner.nextLine(); // Consume newline

            // Get user input for the new status
            System.out.print("Enter the new status (ACTIVE/INACTIVE): ");
            String newStatus = scanner.nextLine().toUpperCase();

            // Change the status
            controller.changeCategoryStatus(id, newStatus);
            System.out.println("Category status updated successfully.");
            return true;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }
}
