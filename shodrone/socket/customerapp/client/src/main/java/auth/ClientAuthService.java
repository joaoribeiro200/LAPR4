package auth;
import lombok.Getter;
import protocol.OpCode;
import protocol.ProtocolMessage;
import server.TcpServerClient;

import java.io.IOException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ClientAuthService {
    private static final Logger LOGGER = Logger.getLogger(ClientAuthService.class.getName());
    @Getter
    private final TcpServerClient client;
    private boolean authenticated = false;
    private String currentUsername;

    public ClientAuthService() {
        this.client = new TcpServerClient();
    }

    public boolean authenticate(String username, String password) {
        try {
            // Connect to server if not already connected
            if (!client.isConnected()) {
                if (!client.connect()) {
                    LOGGER.severe("Failed to connect to server");
                    return false;
                }
            }

            // Send login request
            ProtocolMessage response = client.login(username, password);

            if (response.getOpCode() == OpCode.SUCCESS) {
                authenticated = true;
                currentUsername = username;
                LOGGER.info("Authentication successful for user: " + username);
                return true;
            } else {
                LOGGER.log(Level.WARNING, "Authentication failed. Server response: {0} - {1}",
                        new Object[]{response.getOpCode(), response.getDataAsString()});
                return false;
            }

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Communication error during authentication: " + e.getMessage(), e);
            return false;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error during authentication: " + e.getMessage(), e);
            return false;
        }
    }

    public boolean isAuthenticated() {
        return authenticated && client.isConnected();
    }

    public Optional<String> getCurrentUsername() {
        return authenticated ? Optional.of(currentUsername) : Optional.empty();
    }

    public void logout() {
        try {
            if (client.isConnected()) {
                client.disconnect();
            }
        } finally {
            authenticated = false;
            currentUsername = null;
        }
    }

    // Method to send commands after authentication
    public ProtocolMessage sendCommand(OpCode opCode, String data) throws IOException {
        if (!isAuthenticated()) {
            throw new IOException("Not authenticated");
        }
        return client.sendCommand(opCode, data);
    }
}