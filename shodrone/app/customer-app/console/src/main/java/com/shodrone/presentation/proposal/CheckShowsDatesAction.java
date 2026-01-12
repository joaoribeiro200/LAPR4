package com.shodrone.presentation.proposal;

import eapli.framework.actions.Action;
import server.TcpServerClient;

/**
 * Action for checking scheduled shows dates.
 */
public class CheckShowsDatesAction implements Action {
    private final TcpServerClient tcpClient;

    public CheckShowsDatesAction(TcpServerClient tcpClient) {
        this.tcpClient = tcpClient;
    }

    @Override
    public boolean execute() {
        return new CheckShowsDatesUI(tcpClient).show();
    }
}
