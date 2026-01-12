package com.shodrone.bootstrapers.demo;

import com.shodrone.customermanagement.DTO.RegisterCustomerDTO;
import com.shodrone.customermanagement.application.RegisterCustomerController;
import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.enums.CustomerStatus;
import eapli.framework.actions.Action;
import eapli.framework.domain.repositories.ConcurrencyException;
import eapli.framework.domain.repositories.IntegrityViolationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.transaction.TransactionSystemException;

public class CustomerBootstrapper implements Action {
    private static final Logger LOGGER = LogManager.getLogger(CustomerBootstrapper.class);

    private final RegisterCustomerController controller;

    public CustomerBootstrapper() {
        this.controller = new RegisterCustomerController();
    }

    @Override
    public boolean execute() {
        LOGGER.info("Bootstrapping Customers...");

        registerCustomer(
                "123456789",
                "ACME Corporation",
                "123 Main",
                CustomerStatus.CREATED,
                "rep1",
                "rep1@acme.com",
                "John Doe",
                "234567890",
                "Password1!",
                "IT Manager"
        );


        registerCustomer(
                "987654321",
                "Global Logistics",
                "99 Commerce Rd, Freightville",
                CustomerStatus.CREATED,
                "rep2",
                "rep2@globallogistics.com",
                "Jane Smith",
                "987654321",
                "Password2!",
                "Logistics Coordinator"
        );

        LOGGER.info("Customer bootstrapping complete.");
        return true;
    }

    private void registerCustomer(String vatNumber, String customerName, String customerAddress,
                                  CustomerStatus customerStatus,
                                  String repUserName, String repEmail, String repName,
                                  String repPhone, String repPassword, String repPosition) {
        RegisterCustomerDTO dto = new RegisterCustomerDTO();
        dto.setVatNumber(vatNumber);
        dto.setCustomerName(customerName);
        dto.setCustomerAddress(customerAddress);
        dto.setCustomerStatus(customerStatus);
        dto.setRepresentativeUserName(repUserName);
        dto.setRepresentativeEmail(repEmail);
        dto.setRepresentativeName(repName);
        dto.setRepresentativePhoneNumber(repPhone);
        dto.setRepresentativePassword(repPassword);
        dto.setRepresentativePosition(repPosition);

        try {
            LOGGER.debug("Registering Customer with VAT {}", dto.getVatNumber());
            Customer customer = controller.registerCustomer(dto);
            LOGGER.info("Successfully registered Customer: {}", customer.name());
        } catch (IntegrityViolationException
                 | ConcurrencyException
                 | TransactionSystemException e) {
            LOGGER.warn("Assuming Customer already exists ({}: {})",
                    e.getClass().getSimpleName(), e.getMessage());
            LOGGER.trace(e);
        } catch (IllegalArgumentException e) {
            LOGGER.error("Failed to register Customer: {} ({})", e.getMessage(), e.getClass().getSimpleName());
            LOGGER.trace(e);
        }
    }
}
