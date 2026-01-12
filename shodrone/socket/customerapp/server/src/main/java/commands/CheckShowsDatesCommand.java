package commands;

import auth.AuthPrincipal;
import auth.SessionManager;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.shodrone.showProposalManagement.application.CheckShowsDatesController;
import com.shodrone.showProposalManagement.dto.ShowScheduleDTO;
import protocol.OpCode;
import protocol.ProtocolMessage;

import java.net.InetAddress;
import java.util.List;

/**
 * Command to handle CHECK_SHOWS_DATES requests from customer app.
 * Returns a list of scheduled shows for the authenticated customer.
 * Implements US372 - Check shows dates functionality.
 */
public class CheckShowsDatesCommand implements Command {
    private final SessionManager sessionManager;
    private final InetAddress clientIP;
    private final CheckShowsDatesController controller;
    private final ObjectMapper objectMapper;

    public CheckShowsDatesCommand(SessionManager sessionManager, InetAddress clientIP) {
        this.sessionManager = sessionManager;
        this.clientIP = clientIP;
        this.controller = new CheckShowsDatesController();
        this.objectMapper = new ObjectMapper();
        objectMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
    }

    @Override
    public ProtocolMessage execute(ProtocolMessage request, AuthPrincipal principal) {
        try {
            if (principal == null) {
                return new ProtocolMessage(OpCode.UNAUTHORIZED, "Authentication required");
            }

            // Get scheduled shows for the authenticated customer
            List<ShowScheduleDTO> scheduledShows = controller.getCustomerScheduledShows();
            
            // Convert to JSON
            String jsonResponse = objectMapper.writeValueAsString(scheduledShows);
            
            return new ProtocolMessage(OpCode.SUCCESS, jsonResponse);
            
        } catch (IllegalArgumentException e) {
            return new ProtocolMessage(OpCode.ERROR, "Invalid request: " + e.getMessage());
        } catch (Exception e) {
            return new ProtocolMessage(OpCode.ERROR, "Server error: " + e.getMessage());
        }
    }
}
