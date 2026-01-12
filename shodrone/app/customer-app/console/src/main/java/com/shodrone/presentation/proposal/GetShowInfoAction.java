package com.shodrone.presentation.proposal;

import eapli.framework.actions.Action;
import server.TcpServerClient;

public class GetShowInfoAction implements Action {
    private final TcpServerClient tcpClient;

    public GetShowInfoAction(TcpServerClient tcpClient) {
        this.tcpClient = tcpClient;
    }

    @Override
    public boolean execute() {
        return new GetShowInfoUI(tcpClient).show();
    }
}

