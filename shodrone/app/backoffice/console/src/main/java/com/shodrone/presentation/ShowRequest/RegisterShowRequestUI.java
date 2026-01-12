
package com.shodrone.presentation.ShowRequest;

import com.shodrone.ShowRequestMangement.application.ShowRequestController;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import com.shodrone.customermanagement.domain.Customer;
import eapli.framework.io.util.Console;

public class RegisterShowRequestUI {

    private final ShowRequestController controller = new ShowRequestController();

    public boolean show() {
        System.out.println("\n--- Register Show Request ---");

        try {
            final String date = Console.readLine("Date (YYYY-MM-DD): ");
            final String time = Console.readLine("Time (HH:MM): ");
            final String proposal = Console.readLine("Proposal: ");
            final String location = Console.readLine("Location: ");
            final Long duration = Console.readLong("Duration (minutes): ");

            System.out.println("Available customers:");
            for (Customer c : controller.getCostumers()) {
                System.out.println("VAT: " + c.vatNumber() + " | Name: " + c.name());
            }
            final String vatInput = Console.readLine("Customer VAT: ");
            final VATNumber vat = VATNumber.valueOf(vatInput);

            controller.registerShowRequest(date, time, proposal, location, duration, vat);

            System.out.println("Show request registered successfully!");
            return true;
        } catch (Exception e) {
            System.out.println("Error registering show request: " + e.getMessage());
            return false;
        }
    }
}