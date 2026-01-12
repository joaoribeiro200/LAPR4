package com.shodrone.presentation.proposal;

import com.fasterxml.jackson.databind.ObjectMapper;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import server.TcpServerClient;
import protocol.OpCode;
import protocol.ProtocolMessage;

import java.io.IOException;

/**
 * UI for analyzing show proposals via access code/link.
 * Implements US370 - Analyse a proposal functionality.
 */
public class AnalyzeProposalUI extends AbstractUI {
    private final TcpServerClient tcpClient;
    private final ObjectMapper objectMapper;

    public AnalyzeProposalUI(TcpServerClient tcpClient) {
        this.tcpClient = tcpClient;
        this.objectMapper = new ObjectMapper();
    }    @Override
    protected boolean doShow() {
        try {

            String proposalCode = Console.readLine("Proposal Code/ID: ");

            if (proposalCode == null || proposalCode.trim().isEmpty()) {
                System.out.println("❌ Proposal code cannot be empty.");
                System.out.println("💡 Tip: Try using '📺 Show Info' first to see available proposal IDs");
                return false;
            }

            // Send request to analyze the proposal
            ProtocolMessage response = tcpClient.analyzeProposal(proposalCode.trim());

            if (response.getOpCode() != OpCode.SUCCESS) {
                System.out.println("❌ Error: " + response.getDataAsString());
                return false;
            }

            // Parse the response
            ProposalAnalysisDTO analysis = objectMapper.readValue(
                    response.getDataAsString(),
                    ProposalAnalysisDTO.class
            );

            displayProposalAnalysis(analysis);

            boolean downloadContent = Console.readBoolean("Would you like to view the downloadable proposal content? (y/n): ");
            if (downloadContent && analysis.downloadableContent != null) {
                System.out.println("\n" + "=".repeat(60));
                System.out.println("DOWNLOADABLE PROPOSAL CONTENT");
                System.out.println("=".repeat(60));
                System.out.println(analysis.downloadableContent);
                System.out.println("=".repeat(60));
            }

        } catch (IOException e) {
            System.out.println("❌ Error communicating with server: " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.out.println("❌ Unexpected error: " + e.getMessage());
            return false;
        }

        return false;
    }

    /**
     * Displays the detailed proposal analysis to the user.
     */
    private void displayProposalAnalysis(ProposalAnalysisDTO analysis) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("📋 PROPOSAL ANALYSIS");
        System.out.println("=".repeat(60));

        System.out.printf("Proposal ID       : %d%n", analysis.id);
        System.out.printf("Status            : %s%n", analysis.status);
        System.out.printf("Total Drones      : %d%n", analysis.totalNumberOfDrones);
        System.out.printf("Created At        : %s%n", analysis.createdAt);
        System.out.printf("Last Updated      : %s%n", analysis.updatedAt);

        if (analysis.showRequestId != null) {
            System.out.println("\n📍 SHOW REQUEST DETAILS:");
            System.out.printf("  Show Request ID : %d%n", analysis.showRequestId);
            System.out.printf("  Location        : %s%n", analysis.location != null ? analysis.location : "N/A");
            System.out.printf("  Date            : %s%n", analysis.date != null ? analysis.date : "N/A");
            System.out.printf("  Time            : %s%n", analysis.time != null ? analysis.time : "N/A");
            System.out.printf("  Duration        : %s minutes%n", analysis.duration != null ? analysis.duration : "N/A");
            System.out.printf("  Customer VAT    : %s%n", analysis.vatNumber != null ? analysis.vatNumber : "N/A");
        }

        if (analysis.templateName != null) {
            System.out.printf("\n📄 Template        : %s%n", analysis.templateName);
        }

        if (analysis.simulationVideoLink != null) {
            System.out.printf("🎬 Simulation Video: %s%n", analysis.simulationVideoLink);
        }

        if (analysis.feedback != null) {
            System.out.printf("\n💬 Customer Feedback: %s%n", analysis.feedback);
        }

        if (analysis.crmResponse != null) {
            System.out.printf("📞 CRM Response     : %s%n", analysis.crmResponse);
        }

        // Display drone models
        if (analysis.droneModels != null && !analysis.droneModels.isEmpty()) {
            System.out.println("\n🚁 DRONE MODELS:");
            for (ProposalAnalysisDTO.DroneModelDTO drone : analysis.droneModels) {
                System.out.printf("  • %s (Qty: %d)%n", drone.modelName, drone.quantity);
            }
        }

        // Display figures
        if (analysis.figures != null && !analysis.figures.isEmpty()) {
            System.out.println("\n🎭 FIGURES:");
            for (int i = 0; i < analysis.figures.size(); i++) {
                System.out.printf("  %d. %s%n", i + 1, analysis.figures.get(i));
            }
        }

        System.out.println("=".repeat(60));
    }

    @Override
    public String headline() {
        return "Analyze Show Proposal";
    }

    // DTO classes for deserialization
    public static class ProposalAnalysisDTO {
        public Long id;
        public String status;
        public int totalNumberOfDrones;
        public String createdAt;
        public String updatedAt;
        public Long showRequestId;
        public String location;
        public String date;
        public String time;
        public Long duration;
        public String vatNumber;
        public String simulationVideoLink;
        public String feedback;
        public String crmResponse;
        public String templateName;
        public java.util.List<DroneModelDTO> droneModels;
        public java.util.List<String> figures;
        public String downloadableContent;

        public static class DroneModelDTO {
            public String modelName;
            public int quantity;
        }
    }
}
