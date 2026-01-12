package commands;

import protocol.*;
import auth.*;
import java.net.InetAddress;

public class LoginCommand implements Command {
    private final SessionManager sessionManager;
    private final InetAddress clientIP;

    public LoginCommand(SessionManager sessionManager, InetAddress clientIP) {
        this.sessionManager = sessionManager;
        this.clientIP = clientIP;
    }

    @Override
    public ProtocolMessage execute(ProtocolMessage request, AuthPrincipal principal) {
        // Parse credentials from request data (only username:password)
        String credentials = request.getDataAsString();
        String[] parts = credentials.split(":");

        if (parts.length != 2) { // username:password
            return new ProtocolMessage(OpCode.ERROR, "Invalid credentials format");
        }

        String username = parts[0];
        String password = parts[1];

        try {
            var loginResult = sessionManager.login(username, password, clientIP);

            if (loginResult.isPresent()) {
                return new ProtocolMessage(OpCode.SUCCESS, "Login successful");
            } else {
                return new ProtocolMessage(OpCode.UNAUTHORIZED, "Invalid credentials");
            }
        } catch (Exception e) {
            return new ProtocolMessage(OpCode.ERROR, "Login failed: " + e.getMessage());
        }
    }
}