package com.shodrone.presentation.customer;

import com.shodrone.customermanagement.DTO.CustomerRepresentativeDTO;
import com.shodrone.customermanagement.application.RegisterCustomerRepresentativeController;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class RegisterCustomerRepresentativeUI extends AbstractUI {

    private final RegisterCustomerRepresentativeController controller =
            new RegisterCustomerRepresentativeController(
                    PersistenceContext.repositories().customerRepresentative());

    @Override
    protected boolean doShow() {
        System.out.println("== Register a New Customer Representative ==");

        Iterable<SystemUser> users = controller.allRepresentativeUsers();

        if (!users.iterator().hasNext()) {
            System.out.println("⚠️ No users with role 'REPRESENTATIVE' found.");
            return false;
        }

        System.out.println("\nAvailable Users with Role 'REPRESENTATIVE':");
        System.out.printf("%-20s | %-25s | %-30s%n", "Username", "Name", "Email");
        System.out.println("----------------------------------------------------------------------------");

        for (SystemUser user : users) {
            System.out.printf("%-20s | %-25s | %-30s%n",
                    user.identity(),
                    user.name(),
                    user.email());
        }

        final String username = Console.readLine("\nEnter username of a User to register: ");
        final String phone = Console.readLine("Enter phone number: ");
        final String position = Console.readLine("Enter position: ");

        try {
            CustomerRepresentativeDTO registeredRepDto = controller.registerRepresentative(username, phone, position);
            System.out.println("\n✅ Representative registered successfully!");
            System.out.println("   ID        : " + registeredRepDto.getId());
            System.out.println("   Username  : " + registeredRepDto.getUsername());
            System.out.println("   Name      : " + registeredRepDto.getName());
            System.out.println("   Email     : " + registeredRepDto.getEmail());
            System.out.println("   Phone     : " + (registeredRepDto.getPhoneNumber()));
            System.out.println("   Position  : " + registeredRepDto.getPosition());
            System.out.println("   Status    : " + registeredRepDto.getStatus());
        } catch (IllegalArgumentException ex) {
            System.out.println("\n❌ Error: " + ex.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Register Customer Representative";
    }
}
