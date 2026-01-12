package com.shodrone.presentation.proposal;

import eapli.framework.actions.Action;
import server.TcpServerClient;

public class AcceptRejectProposalAction implements Action {
    private final TcpServerClient tcpClient;
    private final ProposalNotificationService service;

    public AcceptRejectProposalAction(TcpServerClient tcpClient, ProposalNotificationService service) {
        this.tcpClient = tcpClient;
        this.service = service;
    }

    @Override
    public boolean execute() {
        return new AcceptRejectProposalUI(tcpClient, service).show();
    }
}
