package com.shodrone.presentation.ShowProposal;

import com.shodrone.showProposalManagement.application.GenerateShowDescriptionController;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class GenerateShowDescriptionUI extends AbstractUI {
    private final GenerateShowDescriptionController controller;

    public GenerateShowDescriptionUI() {
        this.controller = new GenerateShowDescriptionController();
    }

    @Override
    protected boolean doShow() {
        try {
            // List accepted proposals
            List<ShowProposal> proposals = controller.listAcceptedProposals();
            
            if (proposals.isEmpty()) {
                System.out.println("No accepted proposals found.");
                return false;
            }

            // Display proposals
            System.out.println("\nAccepted Proposals:");
            for (ShowProposal proposal : proposals) {
                System.out.printf("ID: %d - Request ID: %d%n", 
                    proposal.getId(), 
                    proposal.originatingShowRequest().getId());
            }

            // Get proposal ID from user
            Long proposalId = Console.readLong("Enter the proposal ID to generate description: ");
            
            // Generate description
            String description = controller.generateShowDescription(proposalId);
            System.out.println("\nGenerated Description:");
            System.out.println(description);

            // Ask if user wants to save to file
            if (Console.readBoolean("Do you want to save the description to a file? (y/n) ")) {
                // Generate filename with proposal ID and current date
                String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
                String filename = String.format("show_%d_%s.showdsl", proposalId, currentDate);
                
                // Get directory path from user
                String directory = Console.readLine("Enter the directory path to save the file: ");
                
                // Combine directory and filename
                String outputPath = directory + "\\" + filename;
                
                controller.saveShowDescription(proposalId, outputPath);
                System.out.println("Description saved successfully to: " + outputPath);
            }

            return true;
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String headline() {
        return "Generate Show Description";
    }
} 