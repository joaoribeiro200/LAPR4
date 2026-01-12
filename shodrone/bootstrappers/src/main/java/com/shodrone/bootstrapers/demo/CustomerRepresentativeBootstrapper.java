package com.shodrone.bootstrapers.demo;
import com.shodrone.customermanagement.DTO.CustomerRepresentativeDTO;
import com.shodrone.customermanagement.application.RegisterCustomerRepresentativeController;
import com.shodrone.customermanagement.repositories.CustomerRepresentativeRepository;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.actions.Action;
import eapli.framework.domain.repositories.ConcurrencyException;
import eapli.framework.domain.repositories.IntegrityViolationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.transaction.TransactionSystemException;

public class CustomerRepresentativeBootstrapper implements Action {
    private static final Logger LOGGER = LogManager.getLogger(CustomerRepresentativeBootstrapper.class);

    private final RegisterCustomerRepresentativeController controller;

    public CustomerRepresentativeBootstrapper() {
        CustomerRepresentativeRepository repo = PersistenceContext.repositories().customerRepresentative();
        this.controller = new RegisterCustomerRepresentativeController(repo);
    }

    @Override
    public boolean execute() {
        LOGGER.info("Bootstrapping Customer Representatives...");

        registerRepresentative(
                "customerRepresentative",
                "910000111",
                "Senior Account Manager"
        );

        registerRepresentative(
                "customerRepresentative2",
                "920000222",
                "Technical Sales Specialist"
        );

        registerRepresentative(
                "customerRepresentative3",
                "930000333",
                "Intern"
        );

        LOGGER.info("Customer Representative bootstrapping complete.");
        return true;
    }

    private void registerRepresentative(String username, String phoneNumber, String position) {
        try {
            LOGGER.debug("Attempting to register Customer Representative for user: {}", username);
            CustomerRepresentativeDTO representativeDTO = controller.registerRepresentative(username, phoneNumber, position);
            LOGGER.info("Successfully registered Customer Representative: {} for user {}", representativeDTO.getName(), representativeDTO.getUsername());
        } catch (IllegalArgumentException e) {
            LOGGER.warn("Skipping registration of representative for user '{}': {} ({})",
                    username, e.getMessage(), e.getClass().getSimpleName());
            LOGGER.trace(e);
        } catch (IntegrityViolationException | ConcurrencyException | TransactionSystemException e) {
            LOGGER.warn("Persistence error while registering representative for user '{}'. Assuming already exists or other issue ({}: {})",
                    username, e.getClass().getSimpleName(), e.getMessage());
            LOGGER.trace(e);
        } catch (Exception e) {
            LOGGER.error("Failed to register Customer Representative for user '{}' due to an unexpected error: {} ({})",
                    username, e.getMessage(), e.getClass().getSimpleName());
            LOGGER.trace(e);
        }
    }
}