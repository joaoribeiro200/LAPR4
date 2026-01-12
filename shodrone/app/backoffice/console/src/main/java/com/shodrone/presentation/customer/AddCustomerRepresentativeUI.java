package com.shodrone.presentation.customer;

import com.shodrone.customermanagement.DTO.CustomerRepresentativeDTO;
import com.shodrone.customermanagement.application.AddCustomerRepresentativeController;
import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.domain.enums.RepresentativeStatus;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import com.shodrone.infrastructure.persistence.PersistenceContext;

import java.util.Optional;

import static java.lang.Long.parseLong;

public class AddCustomerRepresentativeUI extends AbstractUI {

    private final AddCustomerRepresentativeController controller =
            new AddCustomerRepresentativeController(
                    AuthzRegistry.authorizationService(),
                    PersistenceContext.repositories().customers(),
                    PersistenceContext.repositories().customerRepresentative()
            );

    @Override
    protected boolean doShow() {
        System.out.println("== Add a Customer Representative to Customer ==");

        try {
            Iterable<Customer> customers = controller.customerRepository().findAll();
            if (!customers.iterator().hasNext()) {
                System.out.println("⚠️ No customers available.");
                return false;
            }

            System.out.println("\nAvailable Customers:");
            for (Customer customer : customers) {
                System.out.printf("VAT: %s | Name: %s%n", customer.vatNumber(), customer.name());
            }

            final String vatStr = Console.readLine("\nEnter VAT Number of the Customer: ");
            final VATNumber vat = VATNumber.valueOf(vatStr);
            Optional<Customer> customerOpt = controller.customerRepository().findByVATNumber(vat);

            if (customerOpt.isEmpty()) {
                System.out.println("❌ Customer with that VAT Number not found.");
                return false;
            }

            Iterable<CustomerRepresentativeDTO> availableReps = controller.listUnassignedActiveRepresentatives();
            if (!availableReps.iterator().hasNext()) {
                System.out.println("⚠️ No active representatives available.");
                return false;
            }

            System.out.println("\n✅ Available Registered Representatives:");
            System.out.printf("%-5s | %-25s | %-25s | %-15s | %-25s%n", "ID", "Name", "Email", "Phone", "Position");
            System.out.println("------------------------------------------------------------------------------------------------");

            for (CustomerRepresentativeDTO repDto : availableReps) {
                System.out.printf("%-5d | %-25s | %-30s | %-15s | %-25s%n",
                        repDto.getId(),
                        repDto.getName(),
                        repDto.getEmail(),
                        repDto.getPhoneNumber(),
                        repDto.getPosition()
                );
            }

            final String id = Console.readLine("\nEnter the ID of the Customer Representative to add: ");
            Optional<CustomerRepresentative> optionalRep = controller.representativeRepository().findById(parseLong(id));

            if (optionalRep.isEmpty()) {
                System.out.println("❌ Representative with that ID not found.");
                return false;
            }

            long representativeId;
            try {
                representativeId = Long.parseLong(id);
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid Representative ID format. Must be a number.");
                return false;
            }

            CustomerRepresentativeDTO assignedRepDto = controller.assignRepresentativeToCustomer(representativeId, vatStr);

            System.out.println("\n✅ Representative assigned to customer successfully!");
            System.out.println("   Representative Details:");
            System.out.println("   ID        : " + assignedRepDto.getId());
            System.out.println("   Name      : " + assignedRepDto.getName());
            System.out.println("   Customer VAT: " + vatStr);

        } catch (IllegalArgumentException | IllegalStateException ex) {
            System.out.println("❌ " + ex.getMessage());
        } catch (Exception ex) {
            System.out.println("❌ An unexpected error occurred: " + ex.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Add Representative to Customer";
    }
}
