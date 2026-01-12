package commands;

import protocol.OpCode;
import auth.SessionManager;
import java.net.InetAddress;
import java.util.HashMap;
import java.util.Map;

public class CommandFactory {
    private final SessionManager sessionManager;

    public CommandFactory(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }    public Command getCommand(OpCode opCode, InetAddress clientIP) {
        switch (opCode) {
            case LOGIN:
                return new LoginCommand(sessionManager, clientIP);
            case LOGOUT:
                return new LogoutCommand(sessionManager, clientIP);
            case GET_SHOW_INFO:
                return new GetShowInfoCommand(sessionManager, clientIP);
            case ANALYZE_PROPOSAL:
                return new AnalyzeProposalCommand(sessionManager, clientIP);
            case CHECK_SHOWS_DATES:
                return new CheckShowsDatesCommand(sessionManager, clientIP);
            case ACCEPT_REJECT_PROPOSAL:
                return new AcceptRejectProposalCommand(sessionManager, clientIP);
            case GET_PROPOSALS_INFO:
                return new GetProposalsInfoCommand(sessionManager, clientIP);
            default:
                return null;
        }
    }

    public boolean requiresAuthentication(OpCode opCode) {
        return opCode != OpCode.LOGIN; // Only LOGIN doesn't require auth
    }
}
