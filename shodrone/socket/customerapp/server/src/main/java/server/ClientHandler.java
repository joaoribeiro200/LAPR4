package server;

import protocol.*;
import commands.*;
import auth.*;
import java.io.*;
import java.net.*;
import java.util.logging.Logger;
import java.util.logging.Level;

public class ClientHandler implements Runnable {
    private static final Logger LOGGER = Logger.getLogger(ClientHandler.class.getName());
    private static final int MAX_CONSECUTIVE_ERRORS = 3;
    
    private final Socket clientSocket;
    private final CommandFactory commandFactory;
    private final SessionManager sessionManager;
    private DataInputStream dataIn;
    private DataOutputStream dataOut;
    private int consecutiveErrors = 0;

    public ClientHandler(Socket clientSocket, CommandFactory commandFactory, SessionManager sessionManager) {
        this.clientSocket = clientSocket;
        this.commandFactory = commandFactory;
        this.sessionManager = sessionManager;
    }

    @Override
    public void run() {
        InetAddress clientIP = clientSocket.getInetAddress();
        LOGGER.info("New client connection from " + clientIP.getHostAddress() +
                ", port: " + clientSocket.getPort());

        try {
            dataIn = new DataInputStream(clientSocket.getInputStream());
            dataOut = new DataOutputStream(clientSocket.getOutputStream());

            while (!clientSocket.isClosed()) {
                try {
                    ProtocolMessage request = ProtocolMessage.readFrom(dataIn);
                    LOGGER.fine("Received request from client: " + request.getOpCode());
                    
                    ProtocolMessage response = processRequest(request, clientIP);
                    response.writeTo(dataOut);
                    LOGGER.fine("Sent response to client: " + response.getOpCode());

                    // Reset error counter on successful request
                    consecutiveErrors = 0;

                    // Close connection on logout
                    if (request.getOpCode() == OpCode.LOGOUT) {
                        LOGGER.info("Client requested logout, closing connection");
                        break;
                    }

                } catch (EOFException e) {
                    LOGGER.info("Client disconnected (EOF)");
                    break;
                } catch (IOException e) {
                    consecutiveErrors++;
                    LOGGER.log(Level.WARNING, "Error processing client request (" + consecutiveErrors + 
                            " consecutive errors): " + e.getMessage());
                    
                    if (consecutiveErrors >= MAX_CONSECUTIVE_ERRORS) {
                        LOGGER.severe("Too many consecutive errors, closing connection");
                        break;
                    }
                    
                    // Try to send error response to client
                    try {
                        new ProtocolMessage(OpCode.ERROR, "Server error: " + e.getMessage())
                            .writeTo(dataOut);
                    } catch (IOException ex) {
                        LOGGER.log(Level.SEVERE, "Failed to send error response to client", ex);
                        break;
                    }
                }
            }

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error setting up client streams: " + e.getMessage(), e);
        } finally {
            cleanup(clientIP);
        }
    }

    private ProtocolMessage processRequest(ProtocolMessage request, InetAddress clientIP) {
        OpCode opCode = request.getOpCode();
        LOGGER.fine("Processing request: " + opCode + " from " + clientIP.getHostAddress());

        try {
            // Check if operation requires authentication
            if (commandFactory.requiresAuthentication(opCode) && !sessionManager.isAuthenticated(clientIP)) {
                LOGGER.warning("Unauthorized access attempt for operation: " + opCode);
                return new ProtocolMessage(OpCode.UNAUTHORIZED, "Authentication required");
            }

            // Get command and execute (pass clientIP to factory)
            Command command = commandFactory.getCommand(opCode, clientIP);
            if (command == null) {
                LOGGER.warning("Unknown operation requested: " + opCode);
                return new ProtocolMessage(OpCode.INVALID_OPERATION, "Unknown operation");
            }

            AuthPrincipal principal = sessionManager.getSession(clientIP).orElse(null);
            return command.execute(request, principal);
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error processing request: " + e.getMessage(), e);
            return new ProtocolMessage(OpCode.ERROR, "Internal server error: " + e.getMessage());
        }
    }

    private void cleanup(InetAddress clientIP) {
        try {
            sessionManager.logout(clientIP);
            if (dataIn != null) dataIn.close();
            if (dataOut != null) dataOut.close();
            clientSocket.close();
            LOGGER.info("Client " + clientIP.getHostAddress() + " disconnected");
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Error during cleanup: " + e.getMessage(), e);
        }
    }
}