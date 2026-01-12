package com.shodrone.presentation.customer;

import com.shodrone.customermanagement.DTO.CustomerRepresentativeDTO;
import com.shodrone.customermanagement.application.ListCustomerRepresentativesController;
import com.shodrone.customermanagement.domain.Customer;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import com.shodrone.infrastructure.persistence.PersistenceContext;

public class ListCustomerRepresentativesUI extends AbstractUI {

    private final ListCustomerRepresentativesController controller =
            new ListCustomerRepresentativesController(
                    AuthzRegistry.authorizationService(),
                    PersistenceContext.repositories().customers()
            );

    @Override
    protected boolean doShow() {
        System.out.println("== List of Customer Representatives ==");

        Iterable<Customer> customers = controller.allCustomers();

        if (!customers.iterator().hasNext()) {
            System.out.println("⚠️ No customers found.");
            return false;
        }

        System.out.println("Available Customers:");
        for (Customer customer : customers) {
            System.out.printf("VAT: %s | Name: %s%n", customer.vatNumber(), customer.name());
        }

        final String vat = Console.readLine("Enter VAT number of the customer to view representatives: ");

        try {
            Iterable<CustomerRepresentativeDTO> reps = controller.listActiveRepresentativesByVat(vat);

            if (!reps.iterator().hasNext()) {
                System.out.println("⚠️ This customer has no active representatives.");
                return false;
            }

            System.out.println("\n✅ Active Customer Representatives:");
            System.out.printf("%-5s | %-25s | %-25s | %-15s | %-25s%n", "ID", "Name", "Email", "Phone", "Position");
            System.out.println("------------------------------------------------------------------------------------------------");

            for (CustomerRepresentativeDTO rep : reps) {
                System.out.printf("%-5d | %-25s | %-25s | %-15s | %-25s%n",
                        rep.getId(),
                        rep.getName(),
                        rep.getEmail(),
                        rep.getPhoneNumber(),
                        rep.getPosition()
                );
            }

        } catch (IllegalArgumentException ex) {
            System.out.println("❌ Error: " + ex.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "List Customer Representatives";
    }
}
