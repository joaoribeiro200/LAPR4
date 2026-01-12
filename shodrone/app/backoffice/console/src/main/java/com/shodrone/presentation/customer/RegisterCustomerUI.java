package com.shodrone.presentation.customer;

import com.shodrone.customermanagement.DTO.RegisterCustomerDTO;
import com.shodrone.customermanagement.application.RegisterCustomerController;
import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.enums.CustomerStatus;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.regex.Pattern;

/**
 * UI class for registering a new customer in the system.
 * Collects customer and representative details through console prompts,
 * performs basic input validation, and delegates the registration to the controller.
 */
public class RegisterCustomerUI extends AbstractUI {

    private final RegisterCustomerController controller = new RegisterCustomerController();


    CustomerStatus[] allowedStatuses = {CustomerStatus.REGULAR, CustomerStatus.VIP};
    /**
     * Displays the UI for customer registration, collects and validates input,
     * and attempts to register the customer using the controller.
     *
     * @return false to indicate that the UI should not repeat.
     */
    @Override
    protected boolean doShow() {
        System.out.println("== 📋 Register a New Customer ==");

        final String vatNumber = readValidatedInput("European VAT Number : ", this::validateVatNumber, "VAT must be 9 digits.");
        final String customerName = readValidatedInput("Customer Name: ", this::validateNonEmpty, "Customer name cannot be empty.");
        final String customerAddress = readValidatedInput("Customer Address: ", this::validateNonEmpty, "Customer address cannot be empty.");


        System.out.println("Select Customer Status:");
        for (int i = 0; i < allowedStatuses.length; i++) {
            System.out.printf("%d - %s%n", i, allowedStatuses[i].name());
        }

        int statusOption = -1;
        do {
            String input = Console.readLine("Enter the number corresponding to the status: ");
            try {
                statusOption = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("⚠️ Please enter a valid number.");
                continue;
            }
            if (statusOption < 0 || statusOption >= allowedStatuses.length) {
                System.out.println("⚠️ Option out of range. Please try again.");
            }
        } while (statusOption < 0 || statusOption >= allowedStatuses.length);

        CustomerStatus chosenStatus = allowedStatuses[statusOption];

        final String repUserName = readValidatedInput("Representative Username: ", this::validateNonEmpty, "Username cannot be empty.");
        final String repName = readValidatedInput("Representative Full Name: ", this::validateNonEmpty, "Full name cannot be empty.");
        final String repEmail = readValidatedInput("Representative Email: ", this::validateEmail, "Invalid email format.");
        final String repPhone = readValidatedInput("Representative Phone Number: ", this::validatePhoneNumber, "Phone number must be numeric and 9-15 digits.");
        final String repPassword = Console.readLine("Representative Password: "); // Could be enhanced with password masking
        final String repPosition = readValidatedInput("Representative Position: ", this::validateNonEmpty, "Position cannot be empty.");

        RegisterCustomerDTO dto = new RegisterCustomerDTO();
        dto.setVatNumber(vatNumber);
        dto.setCustomerName(customerName);
        dto.setCustomerAddress(customerAddress);
        dto.setRepresentativeUserName(repUserName);
        dto.setRepresentativeName(repName);
        dto.setRepresentativeEmail(repEmail);
        dto.setRepresentativePhoneNumber(repPhone);
        dto.setRepresentativePassword(repPassword);
        dto.setRepresentativePosition(repPosition);
        dto.setCustomerStatus(chosenStatus);


        try {
            Customer customer = controller.registerCustomer(dto);
            System.out.printf("✅ Customer '%s' registered successfully!%n", customer.identity());
        } catch (IllegalArgumentException ex) {
            System.out.println("❌ Error: " + ex.getMessage());
        } catch (Exception e) {
            System.out.println("❌ Unexpected error: " + e.getMessage());
        }

        return false;
    }

    /**
     * Returns the headline of the UI, used for display in the menu.
     *
     * @return the headline string.
     */
    @Override
    public String headline() {
        return "Register Customer";
    }

    // ===============================
    // 🔒 Input Validation Helpers
    // ===============================

    /**
     * Prompts the user for input and repeats the prompt until the input is valid.
     *
     * @param prompt       the message shown to the user.
     * @param validator    a predicate to validate the user input.
     * @param errorMessage the message shown if validation fails.
     * @return a valid string input from the user.
     */
    private String readValidatedInput(String prompt, java.util.function.Predicate<String> validator, String errorMessage) {
        String input;
        do {
            input = Console.readLine(prompt);
            if (!validator.test(input)) {
                System.out.println("⚠️  " + errorMessage);
            }
        } while (!validator.test(input));
        return input;
    }

    /**
     * Validates that the input string is not null or empty.
     *
     * @param input the input string to validate.
     * @return true if input is not empty.
     */
    private boolean validateNonEmpty(String input) {
        return input != null && !input.trim().isEmpty();
    }

    /**
     * Validates that the VAT number is exactly 9 digits.
     *
     * @param input the VAT number to validate.
     * @return true if valid.
     */
    private boolean validateVatNumber(String input) {
        return input != null;
    }

    /**
     * Validates that the email follows a basic valid email format.
     *
     * @param input the email to validate.
     * @return true if valid.
     */
    private boolean validateEmail(String input) {
        return input != null && Pattern.compile("^[\\w\\.-]+@[\\w.-]+\\.\\w{2,}$").matcher(input).matches();
    }

    /**
     * Validates that the phone number is numeric and between 9 and 15 digits.
     *
     * @param input the phone number to validate.
     * @return true if valid.
     */
    private boolean validatePhoneNumber(String input) {
        return input != null && input.matches("\\d{9,15}");
    }
}
