
package com.shodrone.presentation.ShowRequest;

import com.shodrone.ShowRequestMangement.application.ListShowRequestController;
import com.shodrone.ShowRequestMangement.application.ShowRequestController;
import com.shodrone.ShowRequestMangement.domain.ShowRequest;
import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import eapli.framework.io.util.Console;

import java.util.ArrayList;
import java.util.List;

public class ListShowRequestsUI {

    // ANSI color codes (may not work in all terminals)
    private static final String BLUE = "\u001B[34m";
    private static final String GRAY = "\u001B[90m";
    private static final String RESET = "\u001B[0m";
    private static final String SEPARATOR = GRAY + "--------------------------------------------------" + RESET;

    private final ListShowRequestController controller = new ListShowRequestController();
    private final ShowRequestController customerController = new ShowRequestController();

    public boolean show() {
        System.out.println(BLUE + "\n📋 List Show Requests by Customer" + RESET);
        System.out.println(SEPARATOR);
        try {
            List<Customer> customers = new ArrayList<>();
            int idx = 1;
            System.out.println("👤 Available customers:");
            for (Customer c : customerController.getCostumers()) {
                System.out.println("  " + idx + ". " + c.name() + " (VAT: " + c.vatNumber() + ")");
                customers.add(c);
                idx++;
            }
            if (customers.isEmpty()) {
                System.out.println(GRAY + "No customers found." + RESET);
                return false;
            }
            System.out.println(SEPARATOR);
            int option = Console.readInteger("Select a customer (number): ");
            if (option < 1 || option > customers.size()) {
                System.out.println("Invalid option.");
                return false;
            }
            VATNumber vat = customers.get(option - 1).vatNumber();

            Iterable<ShowRequest> requests = controller.showRequestsByCustomer(vat);

            System.out.println(SEPARATOR);
            System.out.println(BLUE + "📑 Show Requests:" + RESET);
            boolean found = false;
            for (ShowRequest req : requests) {
                System.out.print("Request");
                System.out.printf("    ID:        %s%n", req.getId());
                System.out.printf("    Data:      %s%n", req.getDate());
                System.out.printf("    Hour:      %s%n", req.getTime());
                System.out.printf("    Proposal:  %s%n", req.getProposal());
                System.out.printf("    Local:    %s%n", req.getLocation());
                System.out.printf("    Status:    %s%n", req.getStatus());
                System.out.printf("    Duration:   %s minutes%n", req.getDuration());
                found = true;
            }
            if (!found) {
                System.out.println(GRAY + "No show requests found for this customer." + RESET);
            }
            System.out.println(SEPARATOR);
            return true;
        } catch (Exception e) {
            System.out.println("Error listing show requests: " + e.getMessage());
            return false;
        }
    }
}