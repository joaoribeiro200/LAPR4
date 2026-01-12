package commands;

import auth.AuthPrincipal;
import auth.SessionManager;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.showProposalManagement.application.AnalyzeProposalController;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import protocol.OpCode;
import protocol.ProtocolMessage;

import java.net.InetAddress;

/**
 * Command to handle proposal analysis requests.
 * Implements US370 - Analyse a proposal functionality.
 */
public class AnalyzeProposalCommand implements Command {
    private final SessionManager sessionManager;
    private final InetAddress clientIP;
    private final AnalyzeProposalController controller;
    private final ObjectMapper objectMapper;

    public AnalyzeProposalCommand(SessionManager sessionManager, InetAddress clientIP) {
        this.sessionManager = sessionManager;
        this.clientIP = clientIP;
        this.controller = new AnalyzeProposalController();
        this.objectMapper = new ObjectMapper();
        objectMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
    }@Override
    public ProtocolMessage execute(ProtocolMessage request, AuthPrincipal principal) {
        try {
            if (principal == null) {
                return new ProtocolMessage(OpCode.UNAUTHORIZED, "Authentication required");
            }

            // Get the proposal code from the request data
            String proposalCode = request.getDataAsString().trim();
            if (proposalCode.isEmpty()) {
                return new ProtocolMessage(OpCode.ERROR, "Proposal code is required");
            }

            // Analyze the proposal
            ShowProposal proposal = controller.analyzeProposal(proposalCode);
            
            // Create a detailed DTO for the proposal analysis
            ProposalAnalysisDTO analysisDto = createAnalysisDTO(proposal);
            
            // Convert to JSON
            String jsonResponse = objectMapper.writeValueAsString(analysisDto);
            
            return new ProtocolMessage(OpCode.SUCCESS, jsonResponse);
            
        } catch (IllegalArgumentException e) {
            return new ProtocolMessage(OpCode.ERROR, "Invalid request: " + e.getMessage());
        } catch (Exception e) {
            return new ProtocolMessage(OpCode.ERROR, "Server error: " + e.getMessage());
        }
    }

    /**
     * Creates a detailed DTO for proposal analysis.
     */
    private ProposalAnalysisDTO createAnalysisDTO(ShowProposal proposal) {
        ProposalAnalysisDTO dto = new ProposalAnalysisDTO();
        dto.id = proposal.getId();
        dto.status = proposal.getStatus().toString();
        dto.totalNumberOfDrones = proposal.getTotalNumberOfDrones();
        dto.createdAt = proposal.getCreatedAt().toString();
        dto.updatedAt = proposal.getUpdatedAt().toString();
        
        if (proposal.getOriginatingShowRequest() != null) {
            dto.showRequestId = proposal.getOriginatingShowRequest().getId();
            dto.location = proposal.getOriginatingShowRequest().getLocation();
            dto.date = proposal.getOriginatingShowRequest().getDate();
            dto.time = proposal.getOriginatingShowRequest().getTime();
            dto.duration = proposal.getOriginatingShowRequest().getDuration();
            dto.vatNumber = proposal.getOriginatingShowRequest().getVatCostumer().toString();
        }
        
        dto.simulationVideoLink = proposal.getSimulationVideoLink();
        dto.feedback = proposal.getFeedback();
        dto.crmResponse = proposal.getCrmResponse();
        
        if (proposal.getTemplate() != null) {
            dto.templateName = proposal.getTemplate().getTemplateName();
        }
        
        // Add drone models
        dto.droneModels = proposal.getProposedDroneModels().stream()
            .map(cfg -> {
                ProposalAnalysisDTO.DroneModelDTO droneDto = new ProposalAnalysisDTO.DroneModelDTO();
                droneDto.modelName = cfg.getDroneModel().getModelName();
                droneDto.quantity = cfg.getQuantity();
                return droneDto;
            })
            .toList();
        
        // Add figures
        dto.figures = proposal.getFigures().stream()
            .map(figure -> figure.getDescription())
            .toList();
            
        // Generate downloadable content
        dto.downloadableContent = controller.generateProposalDownloadContent(proposal);
        
        return dto;
    }

    /**
     * DTO for proposal analysis response.
     */
    public static class ProposalAnalysisDTO {
        public Long id;
        public String status;
        public int totalNumberOfDrones;
        public String createdAt;
        public String updatedAt;
        public Long showRequestId;
        public String location;
        public String date;
        public String time;
        public Long duration;
        public String vatNumber;
        public String simulationVideoLink;
        public String feedback;
        public String crmResponse;
        public String templateName;
        public java.util.List<DroneModelDTO> droneModels;
        public java.util.List<String> figures;
        public String downloadableContent;

        public static class DroneModelDTO {
            public String modelName;
            public int quantity;
        }
    }
}
