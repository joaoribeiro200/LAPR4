package com.shodrone.presentation.figures;

import com.shodrone.dronemanagement.domain.DroneType;
import com.shodrone.dronemanagement.repositories.DroneTypeRepository;
import com.shodrone.figuremanagement.application.FigureController;
import com.shodrone.figuremanagement.domain.Figure;
import com.shodrone.figuremanagement.domain.FigureCategory;
import com.shodrone.figuremanagement.repositories.FigureCategoryRepository;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.showProposalManagement.application.AcceptProposalAsCRMController;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.*;

public class RegisterFigureUI extends AbstractUI {

    public final FigureController controller = new FigureController(PersistenceContext.repositories().figures(),
            PersistenceContext.repositories().droneTypes(), PersistenceContext.repositories().figureCategories());

    @Override
    protected boolean doShow() {
        System.out.println("\n=== Register New Figure ===");

        try {
            FigureCategory category = inputCategory();
            if (category == null) {
                System.out.println("❌ Operation cancelled: No category selected.");
                return true;
            }

            System.out.println("Enter the description (type 'EOF' on a new line to finish):");
            Scanner scanner = new Scanner(System.in);
            StringBuilder descriptionBuilder = new StringBuilder();
            String line;

            while (scanner.hasNextLine()) {
                line = scanner.nextLine();
                if (line.equalsIgnoreCase("EOF")) {
                    break;
                }
                descriptionBuilder.append(line).append("\n");
            }

            String description = descriptionBuilder.toString().trim();
            boolean isExclusive = Console.readBoolean("Is the figure exclusive? (y/n)");

            Set<DroneType> droneTypes = inputDroneTypes();
            if (droneTypes.isEmpty()) {
                System.out.println("❌ Operation cancelled: No drone types selected.");
                return true;
            }

            Figure figure = controller.registerFigure(category, description, isExclusive, droneTypes);

            System.out.println("✅ Successfully registered figure:");

        } catch (IllegalArgumentException e) {
            System.out.println("❌ Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ An unexpected error occurred: " + e.getMessage());
        }

        return true;
    }

    private FigureCategory inputCategory() {
        Iterable<FigureCategory> categoriesIterable = controller.findAllCategories();
        List<FigureCategory> categories = new ArrayList<>();
        categoriesIterable.forEach(categories::add);

        if (categories.isEmpty()) {
            System.out.println("⚠️ No active categories found.");
            return null;
        }

        System.out.println("\nAvailable Categories:");
        for (int i = 0; i < categories.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, categories.get(i).getName());
        }

        int option = Console.readInteger("Select a category (enter number, 0 to cancel): ");
        if (option == 0) return null;
        if (option < 1 || option > categories.size()) {
            System.out.println("❌ Invalid option.");
            return null;
        }

        return categories.get(option - 1);
    }

    private Set<DroneType> inputDroneTypes() {
        Iterable<DroneType> typesIterable = controller.findAllDroneTypes();
        List<DroneType> types = new ArrayList<>();
        typesIterable.forEach(types::add);

        if (types.isEmpty()) {
            System.out.println("⚠️ No drone types found.");
            return Collections.emptySet();
        }

        System.out.println("\nAvailable Drone Types:");
        for (int i = 0; i < types.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, types.get(i).getName());
        }

        String input = Console.readLine("Select drone types (comma separated numbers, 0 to cancel): ");
        if (input.trim().equals("0")) return Collections.emptySet();

        Set<DroneType> selected = new HashSet<>();
        String[] parts = input.split(",");
        for (String part : parts) {
            try {
                int index = Integer.parseInt(part.trim());
                if (index >= 1 && index <= types.size()) {
                    selected.add(types.get(index - 1));
                } else {
                    System.out.println("⚠️ Ignored invalid index: " + part.trim());
                }
            } catch (NumberFormatException e) {
                System.out.println("⚠️ Ignored invalid input: " + part.trim());
            }
        }

        return selected;
    }

    @Override
    public String headline() {
        return "Register Figure";
    }
}
