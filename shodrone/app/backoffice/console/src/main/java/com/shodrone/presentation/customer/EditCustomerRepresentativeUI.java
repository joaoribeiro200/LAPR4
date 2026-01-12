package com.shodrone.presentation.customer;

import com.shodrone.customermanagement.application.EditCustomerRepresentativeController;
import com.shodrone.customermanagement.domain.CustomerRepresentative;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import com.shodrone.infrastructure.persistence.PersistenceContext;

public class EditCustomerRepresentativeUI extends AbstractUI {

    private final EditCustomerRepresentativeController controller =
            new EditCustomerRepresentativeController(
                    AuthzRegistry.authorizationService(),
                    PersistenceContext.repositories().customerRepresentative()
            );

    @Override
    protected boolean doShow() {
        System.out.println("== Edit Customer Representative ==");

        Iterable<CustomerRepresentative> reps = controller.getAllRepresentatives();

        if (!reps.iterator().hasNext()) {
            System.out.println("⚠️ No customer representatives found.");
            return false;
        }

        System.out.println("Registered Customer Representatives:");
        for (CustomerRepresentative rep : reps) {
            System.out.printf("ID: %d | Name: %s | Email: %s%n",
                    rep.identity(),
                    rep.name(),
                    rep.email()
            );
        }

        final String id = Console.readLine("Enter the ID of the representative to edit: ");
        final String email = Console.readLine("New email (leave empty to skip): ");
        final String newPhoneNumber = Console.readLine("New phone number (leave empty to skip): ");

        try {
            if (email.isBlank() && newPhoneNumber.isBlank()) {
                System.out.println("⚠️ No fields were provided to update.");
                return false;
            }

            controller.updateContactInfo(Long.parseLong(id), email.isBlank() ? null : email,
                    newPhoneNumber.isBlank() ? null : newPhoneNumber);

            System.out.println("✅ Customer Representative updated successfully.");
        } catch (Exception e) {
            System.out.println("❌ Error editing representative: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Edit Customer Representative";
    }
}
