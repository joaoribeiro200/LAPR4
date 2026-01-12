package com.shodrone.presentation.customer;

import com.shodrone.customermanagement.DTO.CustomerRepresentativeDTO;
import com.shodrone.customermanagement.application.DisableCustomerRepresentativeController;
import com.shodrone.customermanagement.domain.CustomerRepresentative;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import com.shodrone.infrastructure.persistence.PersistenceContext;

public class DisableCustomerRepresentativeUI extends AbstractUI {

    private final DisableCustomerRepresentativeController controller =
            new DisableCustomerRepresentativeController(
                    AuthzRegistry.authorizationService(),
                    PersistenceContext.repositories().customerRepresentative()
            );

    @Override
    protected boolean doShow() {
        System.out.println("== Disable Customer Representative ==");

        Iterable<CustomerRepresentativeDTO> activeReps = controller.listAllActiveRepresentatives();

        if (!activeReps.iterator().hasNext()) {
            System.out.println("⚠️ No customer representatives found.");
            return false;
        }

        System.out.println("\nActive Customer Representatives (available for disabling):");
        System.out.printf("%-5s | %-25s | %-30s | %-10s%n", "ID", "Name", "Email", "Status");
        System.out.println("-------------------------------------------------------------------------");
        for (CustomerRepresentativeDTO repDto : activeReps) {
            System.out.printf("%-5d | %-25s | %-30s | %-10s%n",
                    repDto.getId(),
                    repDto.getName(),
                    repDto.getEmail(),
                    repDto.getStatus()
            );
        }

        final String id = Console.readLine("Enter the ID of the representative to disable: ");

        long representativeId;
        try {
            representativeId = Long.parseLong(id);
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid Representative ID format. Must be a number.");
            return false;
        }

        try {
            CustomerRepresentativeDTO disabledRepDto = controller.disableRepresentative(representativeId);
            System.out.println("\n✅ Customer representative disabled successfully!");
            System.out.println("   Details of disabled representative:");
            System.out.println("   ID    : " + disabledRepDto.getId());
            System.out.println("   Name  : " + disabledRepDto.getName());
            System.out.println("   Status: " + disabledRepDto.getStatus());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            System.out.println("❌ Error: " + ex.getMessage());
        } catch (Exception ex) {
            System.out.println("❌ An unexpected error occurred: " + ex.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Disable Customer Representative";
    }
}
