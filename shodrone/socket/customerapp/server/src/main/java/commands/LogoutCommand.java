package commands;

import auth.AuthPrincipal;
import auth.SessionManager;
import protocol.OpCode;
import protocol.ProtocolMessage;

import java.net.InetAddress;

public class LogoutCommand implements Command {
    private final SessionManager sessionManager;
    private final InetAddress clientIP;

    public LogoutCommand(SessionManager sessionManager, InetAddress clientIP) {
        this.sessionManager = sessionManager;
        this.clientIP = clientIP;
    }

    @Override
    public ProtocolMessage execute(ProtocolMessage request, AuthPrincipal principal) {
        sessionManager.logout(clientIP);
        return new ProtocolMessage(OpCode.SUCCESS, "Logged out successfully");
    }
}