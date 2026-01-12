package com.shodrone.presentation.proposal;

import eapli.framework.actions.Action;
import server.TcpServerClient;

/**
 * Action for analyzing show proposals.
 * Implements US370 - Analyse a proposal functionality.
 */
public class AnalyzeProposalAction implements Action {
    private final TcpServerClient tcpClient;

    public AnalyzeProposalAction(TcpServerClient tcpClient) {
        this.tcpClient = tcpClient;
    }

    @Override
    public boolean execute() {
        return new AnalyzeProposalUI(tcpClient).show();
    }
}
