package server;

import protocol.OpCode;
import protocol.ProtocolMessage;
import java.io.*;
import java.net.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TcpServerClient {
    private static final Logger LOGGER = Logger.getLogger(TcpServerClient.class.getName());
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 9999;
    private static final int MAX_RECONNECT_ATTEMPTS = 3;
    private static final int RECONNECT_DELAY_MS = 1000;

    private Socket socket;
    private DataInputStream dataIn;
    private DataOutputStream dataOut;
    private boolean connected = false;

    public TcpServerClient() {
    }

    public boolean connect() {
        int attempts = 0;
        while (attempts < MAX_RECONNECT_ATTEMPTS) {
            try {
                socket = new Socket(SERVER_HOST, SERVER_PORT);
                dataIn = new DataInputStream(socket.getInputStream());
                dataOut = new DataOutputStream(socket.getOutputStream());
                connected = true;
                LOGGER.info("Connected to server at " + SERVER_HOST + ":" + SERVER_PORT);
                return true;
            } catch (IOException e) {
                attempts++;
                LOGGER.log(Level.WARNING, "Connection attempt " + attempts + " failed: " + e.getMessage());
                if (attempts < MAX_RECONNECT_ATTEMPTS) {
                    try {
                        Thread.sleep(RECONNECT_DELAY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }
        LOGGER.log(Level.SEVERE, "Failed to connect to server after " + MAX_RECONNECT_ATTEMPTS + " attempts");
        return false;
    }

    public void disconnect() {
        try {
            if (connected) {
                // Send logout message
                try {
                    ProtocolMessage logoutMsg = new ProtocolMessage(OpCode.LOGOUT, "");
                    logoutMsg.writeTo(dataOut);
                } catch (IOException e) {
                    LOGGER.log(Level.WARNING, "Failed to send logout message: " + e.getMessage());
                }

                connected = false;
                if (dataIn != null) dataIn.close();
                if (dataOut != null) dataOut.close();
                if (socket != null) socket.close();
                LOGGER.info("Disconnected from server");
            }
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Error during disconnect: " + e.getMessage(), e);
        }
    }

    public ProtocolMessage sendMessage(ProtocolMessage message) throws IOException {
        if (!connected) {
            // Try to reconnect if not connected
            if (!connect()) {
                throw new IOException("Not connected to server and reconnection failed");
            }
        }

        try {
            // Send message
            message.writeTo(dataOut);
            LOGGER.fine("Message sent successfully: " + message.getOpCode());

            // Read response
            try {
                ProtocolMessage response = ProtocolMessage.readFrom(dataIn);
                LOGGER.fine("Response received successfully: " + response.getOpCode());
                
                // Don't disconnect for INVALID_OPERATION responses
                if (response.getOpCode() == OpCode.INVALID_OPERATION) {
                    LOGGER.warning("Received INVALID_OPERATION response: " + response.getDataAsString());
                    return response;
                }
                
                return response;
            } catch (IOException e) {
                LOGGER.log(Level.SEVERE, "Failed to read response from server: " + e.getMessage(), e);
                connected = false;
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to send message to server: " + e.getMessage(), e);
            connected = false;
            return new ProtocolMessage(OpCode.ERROR, "Failed to send message: " + e.getMessage());
        }
        return new ProtocolMessage(OpCode.ERROR, "Uknown error occurred while sending message");
    }

    public boolean isConnected() {
        return connected && socket != null && !socket.isClosed();
    }

    // Convenience method for login
    public ProtocolMessage login(String username, String password) throws IOException {
        if (username == null || password == null) {
            throw new IllegalArgumentException("Username and password cannot be null");
        }
        String credentials = username + ":" + password;
        ProtocolMessage loginMsg = new ProtocolMessage(OpCode.LOGIN, credentials);
        return sendMessage(loginMsg);
    }

    // Convenience method for GetShowInfo
    public ProtocolMessage getShowInfo() throws IOException {
        return sendCommand(OpCode.GET_SHOW_INFO, "");
    }

    public ProtocolMessage getProposalsInfo() throws IOException {
        return sendCommand(OpCode.GET_PROPOSALS_INFO, "");
    }

    // Convenience method for AcceptRejectProposal
    public ProtocolMessage acceptRejectProposal(Long proposalId, String action, String feedback) throws IOException {
        if (proposalId == null) {
            throw new IllegalArgumentException("Proposal ID cannot be null");
        }
        if (action == null || (!action.equals("ACCEPT") && !action.equals("REJECT"))) {
            throw new IllegalArgumentException("Action must be either 'ACCEPT' or 'REJECT'");
        }
        String data = proposalId + "|" + action + "|" + (feedback != null ? feedback : "");
        return sendCommand(OpCode.ACCEPT_REJECT_PROPOSAL, data);
    }

    public ProtocolMessage analyzeProposal(String proposalCode) throws IOException {
        if (proposalCode == null || proposalCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Proposal code cannot be null or empty");
        }
        return sendCommand(OpCode.ANALYZE_PROPOSAL, proposalCode.trim());
    }

    public ProtocolMessage checkShowsDates() throws IOException {
        return sendCommand(OpCode.CHECK_SHOWS_DATES, "");
    }

    // Convenience method for other operations
    public ProtocolMessage sendCommand(OpCode opCode, String data) throws IOException {
        if (opCode == null) {
            throw new IllegalArgumentException("OpCode cannot be null");
        }
        ProtocolMessage message = new ProtocolMessage(opCode, data);
        return sendMessage(message);
    }
}