package com.shodrone.presentation.proposal;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import eapli.framework.presentation.console.AbstractUI;
import server.TcpServerClient;
import protocol.OpCode;
import protocol.ProtocolMessage;
import java.io.IOException;
import java.util.List;

public class GetShowInfoUI extends AbstractUI {
    private final TcpServerClient tcpClient;
    private final ObjectMapper objectMapper;

    public GetShowInfoUI(TcpServerClient tcpClient) {
        this.tcpClient = tcpClient;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    protected boolean doShow() {
        System.out.println("== 📋 My Show Proposals ==");
        try {
            ProtocolMessage response = tcpClient.getShowInfo();
            if (response.getOpCode() != OpCode.SUCCESS) {
                System.out.println("Error: " + response.getDataAsString());
                return false;
            }
            // Use DTO for deserialization
            CollectionType listType = objectMapper.getTypeFactory().constructCollectionType(List.class, ShowProposalDTO.class);
            List<ShowProposalDTO> proposals = objectMapper.readValue(response.getDataAsString(), listType);
            boolean found = false;
            for (ShowProposalDTO proposal : proposals) {
                found = true;
                System.out.printf("ID: %d | ShowRequest: %d | # Drones: %d | Status: %s%n",
                        proposal.id,
                        proposal.showRequestId,
                        proposal.totalNumberOfDrones,
                        proposal.status);
                System.out.println("  Drone Models:");
                if (proposal.droneModels != null) {
                    for (ShowProposalDTO.DroneModelDTO model : proposal.droneModels) {
                        System.out.printf("    - %s (Qty: %d)%n", model.modelName, model.quantity);
                    }
                }
                System.out.println("  Figures:");
                if (proposal.figures != null) {
                    for (String fig : proposal.figures) {
                        System.out.printf("    - %s%n", fig);
                    }
                }
                System.out.printf("  Estimated duration: %s%n", proposal.duration);
                System.out.printf("  Template: %s%n", proposal.templateName != null ? proposal.templateName : "N/A");
                System.out.printf("  Simulation Video: %s%n", proposal.simulationVideoLink != null ? proposal.simulationVideoLink : "N/A");
                System.out.println("--------------------------------------------------");
            }
            if (!found) {
                System.out.println("There are no show proposals associated with your VAT.");
            }
        } catch (IOException e) {
            System.out.println("Error communicating with server: " + e.getMessage());
        }
        return false;
    }

    @Override
    public String headline() {
        return "My Show Proposals";
    }
}

// DTO for ShowProposal
class ShowProposalDTO {
    public Long id;
    public String status;
    public int totalNumberOfDrones;
    public Long showRequestId;
    public String duration;
    public String vatNumber;
    public List<DroneModelDTO> droneModels;
    public List<String> figures;
    public String templateName;
    public String simulationVideoLink;
    public String feedback;
    public String crmResponse;

    public static class DroneModelDTO {
        public String modelName;
        public int quantity;
    }
}
