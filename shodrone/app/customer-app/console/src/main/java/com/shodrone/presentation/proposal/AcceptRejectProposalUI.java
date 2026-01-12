package com.shodrone.presentation.proposal;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import org.springframework.security.core.parameters.P;
import server.TcpServerClient;
import protocol.OpCode;
import protocol.ProtocolMessage;

import java.io.IOException;
import java.util.List;

public class AcceptRejectProposalUI extends AbstractUI {
    private final TcpServerClient tcpClient;
    private final ObjectMapper objectMapper;
    private final ProposalNotificationService service;

    public AcceptRejectProposalUI(TcpServerClient tcpClient, ProposalNotificationService service) {
        this.tcpClient = tcpClient;
        this.objectMapper = new ObjectMapper();
        this.service = service;
    }

    @Override
    protected boolean doShow() {
        System.out.println("== 📋 Pending Proposals ==");
        try {
            // Get pending proposals
            ProtocolMessage response = tcpClient.getProposalsInfo();
            if (response.getOpCode() != OpCode.SUCCESS) {
                System.out.println("Error: " + response.getDataAsString());
                return false;
            }

            // Parse proposals
            CollectionType listType = objectMapper.getTypeFactory().constructCollectionType(List.class, ShowProposalDTO.class);
            List<ShowProposalDTO> proposals = objectMapper.readValue(response.getDataAsString(), listType);

            // Filter only pending proposals
            List<ShowProposalDTO> pendingProposals = proposals.stream()
                    .filter(p -> "SENT_TO_CUSTOMER".equals(p.status))
                    .toList();

            if (pendingProposals.isEmpty()) {
                System.out.println("⚠️ There are no pending proposals for your customer.");
                return false;
            }

            printProposalList(pendingProposals);

            final String input = promptNonEmptyWithExit("Enter the number of the proposal to process (or '0' to cancel): ");
            if (input == null) return cancel();

            ShowProposalDTO selected;
            try {
                int index = Integer.parseInt(input);
                if (index < 1 || index > pendingProposals.size()) {
                    System.out.println("❌ Invalid selection.");
                    return false;
                }
                selected = pendingProposals.get(index - 1);
            } catch (NumberFormatException e) {
                System.out.println("❌ Please enter a valid number.");
                return false;
            }

            int option;
            do {
                option = Console.readInteger("1 - Accept\n2 - Reject\nChoose an option: ");
                if (option != 1 && option != 2) {
                    System.out.println("❌ Invalid option. Please choose 1 or 2.");
                }
            } while (option != 1 && option != 2);

            final String feedback = Console.readLine("Feedback (optional): ");

            // Send accept/reject request to server
            String action = option == 1 ? "ACCEPT" : "REJECT";
            response = tcpClient.acceptRejectProposal(selected.id, action, feedback);

            if (response.getOpCode() == OpCode.SUCCESS) {
                service.removeKnownProposal(selected.id);
                System.out.println(option == 1 ? "✅ Proposal accepted." : "❌ Proposal rejected.");
            } else {
                System.out.println("Error: " + response.getDataAsString());
            }

        } catch (IOException e) {
            System.out.println("Error communicating with server: " + e.getMessage());
        }
        return false;
    }

    @Override
    public String headline() {
        return "Accept or Reject Proposal";
    }

    private void printProposalList(List<ShowProposalDTO> proposals) {
        System.out.println("\n--- Pending Proposals ---");
        int i = 1;
        for (ShowProposalDTO p : proposals) {
            System.out.printf("%d. ID: %d | From Request: %d | CRM Response: %s%n",
                    i++,
                    p.id,
                    p.showRequestId,
                    p.crmResponse != null ? p.crmResponse : "N/A");
            System.out.println("  Drone Models:");
            if (p.droneModels != null) {
                for (ShowProposalDTO.DroneModelDTO model : p.droneModels) {
                    System.out.printf("    - %s (Qty: %d)%n", model.modelName, model.quantity);
                }
            }
            System.out.println("  Figures:");
            if (p.figures != null) {
                for (String fig : p.figures) {
                    System.out.printf("    - %s%n", fig);
                }
            }
            System.out.println("--------------------------------------------------");
        }
    }

    private String promptNonEmptyWithExit(String message) {
        while (true) {
            final String input = Console.readLine(message).trim();
            if (input.equals("0")) return null;
            if (!input.isEmpty()) return input;
            System.out.println("⚠️ Input cannot be empty. Try again or type '0' to cancel.");
        }
    }

    private boolean cancel() {
        System.out.println("❎ Operation cancelled.");
        return false;
    }
}
