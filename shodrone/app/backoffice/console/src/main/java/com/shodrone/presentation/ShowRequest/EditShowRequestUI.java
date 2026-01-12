
package com.shodrone.presentation.ShowRequest;

import com.shodrone.ShowRequestMangement.application.EditShowRequestController;
import com.shodrone.ShowRequestMangement.application.ShowRequestController;
import com.shodrone.ShowRequestMangement.domain.ShowRequest;
import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import eapli.framework.io.util.Console;

import java.util.ArrayList;
import java.util.List;

public class EditShowRequestUI {

    private final EditShowRequestController controller = new EditShowRequestController();
    private final ShowRequestController customerController = new ShowRequestController();

    public boolean show() {
        System.out.println("\n--- Edit Show Request ---");
        try {
            List<Customer> customers = new ArrayList<>();
            int idx = 1;
            System.out.println("Available customers:");
            for (Customer c : customerController.getCostumers()) {
                System.out.println(idx + ". VAT: " + c.vatNumber() + " | Name: " + c.name());
                customers.add(c);
                idx++;
            }
            if (customers.isEmpty()) {
                System.out.println("No customers found.");
                return false;
            }
            int option = Console.readInteger("Select a customer (number): ");
            if (option < 1 || option > customers.size()) {
                System.out.println("Invalid option.");
                return false;
            }
            VATNumber vat = customers.get(option - 1).vatNumber();

            List<ShowRequest> editableRequests = new ArrayList<>();
            idx = 1;
            System.out.println("Editable show requests (without proposal):");
            for (ShowRequest req : controller.showRequestsByCustomer(vat)) {
                if (req.getProposal() == null || req.getProposal().isEmpty()) {
                    System.out.println(idx + ". ID: " + req.getId() + " | Date: " + req.getDate() + " | Location: " + req.getLocation());
                    editableRequests.add(req);
                    idx++;
                }
            }
            if (editableRequests.isEmpty()) {
                System.out.println("No editable show requests for this customer.");
                return false;
            }
            int reqOption = Console.readInteger("Select a show request to edit (number): ");
            if (reqOption < 1 || reqOption > editableRequests.size()) {
                System.out.println("Invalid option.");
                return false;
            }
            ShowRequest req = editableRequests.get(reqOption - 1);

            String newDate = Console.readLine("New date (YYYY-MM-DD) [" + req.getDate() + "]: ");
            String newTime = Console.readLine("New time (HH:MM) [" + req.getTime() + "]: ");
            String newLocation = Console.readLine("New location [" + req.getLocation() + "]: ");
            Long newDuration = Console.readLong("New duration (minutes) [" + req.getDuration() + "]: ");

            boolean success = controller.editShowRequest(
                    req.getId(),
                    newDate.isEmpty() ? req.getDate() : newDate,
                    newTime.isEmpty() ? req.getTime() : newTime,
                    newLocation.isEmpty() ? req.getLocation() : newLocation,
                    newDuration == null ? req.getDuration() : newDuration
            );
            if (success) {
                System.out.println("Show request edited successfully!");
            } else {
                System.out.println("Could not edit show request (maybe it already has a proposal).");
            }
            return success;
        } catch (Exception e) {
            System.out.println("Error editing show request: " + e.getMessage());
            return false;
        }
    }
}