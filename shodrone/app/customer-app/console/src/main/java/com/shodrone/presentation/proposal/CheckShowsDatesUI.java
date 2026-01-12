package com.shodrone.presentation.proposal;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shodrone.showProposalManagement.dto.ShowScheduleDTO;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import server.TcpServerClient;
import protocol.ProtocolMessage;
import protocol.OpCode;

import java.util.List;

/**
 * UI for checking scheduled shows dates.
 * Displays a list of scheduled shows for the authenticated customer.
 */
public class CheckShowsDatesUI extends AbstractUI {

    private final TcpServerClient client;
    private final ObjectMapper objectMapper;

    public CheckShowsDatesUI(TcpServerClient tcplient) {
        this.client = tcplient;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    protected boolean doShow() {
        System.out.println("=== 📅 Check Scheduled Shows ===");
        System.out.println();

        try {
            // Request scheduled shows from server
            ProtocolMessage response = client.checkShowsDates();

            if (response.getOpCode() == OpCode.SUCCESS) {
                String jsonData = response.getDataAsString();
                List<ShowScheduleDTO> scheduledShows = objectMapper.readValue(
                    jsonData, 
                    new TypeReference<List<ShowScheduleDTO>>() {}
                );

                if (scheduledShows.isEmpty()) {
                    System.out.println("📭 No scheduled shows found for your company.");
                    System.out.println("Shows will appear here once proposals are accepted and scheduled.");
                } else {
                    System.out.println("🎆 Your Scheduled Shows:");
                    System.out.println("─".repeat(80));
                    System.out.printf("%-12s %-8s %-20s %-8s %-8s %-12s%n", 
                                    "Date", "Time", "Location", "Duration", "Drones", "Status");
                    System.out.println("─".repeat(80));

                    for (ShowScheduleDTO show : scheduledShows) {
                        System.out.printf("%-12s %-8s %-20s %-8s %-8s %-12s%n",
                                        show.getDate(),
                                        show.getTime(),
                                        truncateString(show.getLocation(), 18),
                                        show.getDuration() + "min",
                                        show.getTotalDrones(),
                                        show.getStatus());
                    }
                    System.out.println("─".repeat(80));
                    System.out.println("📊 Total scheduled shows: " + scheduledShows.size());
                }

            } else if (response.getOpCode() == OpCode.UNAUTHORIZED) {
                System.out.println("❌ Unauthorized: " + response.getData());
                System.out.println("Please ensure you are logged in as a customer representative.");
            } else {
                System.out.println("❌ Error retrieving scheduled shows: " + response.getData());
            }

        } catch (Exception ex) {
            System.out.println("❌ Failed to retrieve scheduled shows: " + ex.getMessage());
            ex.printStackTrace();
        }

        System.out.println();
        Console.readLine("Press Enter to continue...");
        return false;
    }

    @Override
    public String headline() {
        return "Check Scheduled Shows";
    }

    /**
     * Truncates a string to the specified length and adds "..." if truncated.
     */
    private String truncateString(String str, int maxLength) {
        if (str == null) return "";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength - 3) + "...";
    }
}
