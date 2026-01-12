package com.shodrone.presentation.proposal;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import server.TcpServerClient;
import protocol.OpCode;
import protocol.ProtocolMessage;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ProposalNotificationService {
    private final TcpServerClient tcpClient;
    private final ObjectMapper objectMapper;
    private final ScheduledExecutorService scheduler;
    private final Set<Long> knownProposalIds;
    private boolean isRunning;

    public ProposalNotificationService(TcpServerClient tcpClient) {
        this.tcpClient = tcpClient;
        this.objectMapper = new ObjectMapper();
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
        this.knownProposalIds = ConcurrentHashMap.newKeySet();
        this.isRunning = false;
    }

    public void start() {
        if (!isRunning) {
            isRunning = true;

            scheduler.scheduleAtFixedRate(this::checkNewProposals, 0, 15, TimeUnit.SECONDS);
        }
    }

    public void stop() {
        if (isRunning) {
            isRunning = false;
            scheduler.shutdown();
        }
    }

    private void checkNewProposals() {
        try {
            ProtocolMessage response = tcpClient.getProposalsInfo();
            if (response.getOpCode() != OpCode.SUCCESS) {
                return;
            }

            CollectionType listType = objectMapper.getTypeFactory().constructCollectionType(List.class, ShowProposalDTO.class);
            List<ShowProposalDTO> proposals = objectMapper.readValue(response.getDataAsString(), listType);

            // Filter only pending proposals
            List<ShowProposalDTO> pendingProposals = proposals.stream()
                    .filter(p -> "SENT_TO_CUSTOMER".equals(p.status))
                    .toList();
            // Check for new proposals
            for (ShowProposalDTO proposal : pendingProposals) {
                if (!knownProposalIds.contains(proposal.id)) {
                    knownProposalIds.add(proposal.id);
                    displayNotification(proposal);
                }
            }

        } catch (IOException e) {
            System.err.println("Error checking for new proposals: " + e.getMessage());
        }
    }

    public void removeKnownProposal(Long proposalId){
        knownProposalIds.remove(proposalId);
    }

    private void displayNotification(ShowProposalDTO proposal) {
        String message = String.format(
                "\r\n🔔 NEW PROPOSAL RECEIVED! ID: %d | CRM Response: %s%n> ",
                proposal.id,
                proposal.crmResponse != null ? proposal.crmResponse : "N/A"
        );
        System.out.print(message);
    }

    public int getPendingCount() {
        return knownProposalIds.size();
    }
} 