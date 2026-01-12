package com.shodrone.bootstrapers.demo;

import com.shodrone.ShowRequestMangement.application.ShowRequestController;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import eapli.framework.actions.Action;
import eapli.framework.domain.repositories.ConcurrencyException;
import eapli.framework.domain.repositories.IntegrityViolationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.transaction.TransactionSystemException;

public class ShowRequestBootstrapper implements Action {
    
    private static final Logger LOGGER = LogManager.getLogger(ShowRequestBootstrapper.class);
    
    private final ShowRequestController controller;
    
    public ShowRequestBootstrapper() {
        this.controller = new ShowRequestController();
    }
    
    @Override
    public boolean execute() {
        LOGGER.info("Bootstrapping Show Requests...");
        
        // Create show requests for ACME Corporation (VAT: 123456789)
        registerShowRequest(
                "2025-07-15",
                "18:00", 
                "Corporate Annual Gala - Grand Opening Ceremony",
                "ACME Headquarters Main Plaza",
                90L,
                VATNumber.valueOf("123456789")
        );
        
        registerShowRequest(
                "2025-08-20",
                "20:30",
                "Product Launch Event - New Technology Showcase",
                "ACME Innovation Center",
                60L,
                VATNumber.valueOf("123456789")
        );
        
        registerShowRequest(
                "2025-09-10",
                "19:00",
                "Annual Achievement Awards Ceremony",
                "ACME Convention Center",
                75L,
                VATNumber.valueOf("123456789")
        );
        
        // Create show requests for Global Logistics (VAT: 987654321)
        registerShowRequest(
                "2025-06-25",
                "17:00",
                "Logistics Excellence Summit Opening",
                "Global Logistics Warehouse Complex",
                45L,
                VATNumber.valueOf("987654321")
        );
        
        registerShowRequest(
                "2025-07-30",
                "21:00",
                "International Partnership Celebration",
                "Global Logistics Port Terminal",
                80L,
                VATNumber.valueOf("987654321")
        );
        
        registerShowRequest(
                "2025-08-12",
                "16:30",
                "Supply Chain Innovation Demo",
                "Global Logistics Training Center",
                50L,
                VATNumber.valueOf("987654321")
        );
        
        LOGGER.info("Show Request bootstrapping complete.");
        return true;
    }
    
    private void registerShowRequest(String date, String time, String proposal, 
                                   String location, Long duration, VATNumber vatNumber) {
        try {
            LOGGER.debug("Registering Show Request for customer VAT: {} on {}", vatNumber, date);
            controller.registerShowRequest(date, time, proposal, location, duration, vatNumber);
            LOGGER.info("Successfully registered Show Request: '{}' for customer VAT: {}", 
                       proposal, vatNumber);
        } catch (IllegalArgumentException e) {
            LOGGER.warn("Skipping Show Request registration for customer '{}': {} ({})",
                    vatNumber, e.getMessage(), e.getClass().getSimpleName());
            LOGGER.trace(e);
        } catch (IntegrityViolationException | ConcurrencyException | TransactionSystemException e) {
            LOGGER.warn("Persistence error while registering Show Request for customer '{}'. Assuming already exists or other issue ({}: {})",
                    vatNumber, e.getClass().getSimpleName(), e.getMessage());
            LOGGER.trace(e);
        } catch (Exception e) {
            LOGGER.error("Failed to register Show Request for customer '{}' due to an unexpected error: {} ({})",
                    vatNumber, e.getMessage(), e.getClass().getSimpleName());
            LOGGER.trace(e);
        }
    }
}
