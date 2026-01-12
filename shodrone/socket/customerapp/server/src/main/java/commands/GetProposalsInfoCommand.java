package commands;

import auth.AuthPrincipal;
import auth.SessionManager;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.repositories.CustomerRepository;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.dto.ShowProposalDTO;
import com.shodrone.showProposalManagement.enums.ProposalStatus;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import protocol.ProtocolMessage;
import protocol.OpCode;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.stream.Collectors;

public class GetProposalsInfoCommand implements Command {
    private static final Logger LOGGER = Logger.getLogger(GetShowInfoCommand.class.getName());
    private final SessionManager sessionManager;
    private final InetAddress clientIP;
    private final ShowProposalRepository showProposalRepo;
    private final CustomerRepository customerRepo;
    private final ObjectMapper objectMapper;

    public GetProposalsInfoCommand(SessionManager sessionManager, InetAddress clientIP) {
        this.sessionManager = sessionManager;
        this.clientIP = clientIP;
        this.showProposalRepo = PersistenceContext.repositories().showProposals();
        this.customerRepo = PersistenceContext.repositories().customers();

        // Configure ObjectMapper to handle Hibernate
        this.objectMapper = new ObjectMapper();
        objectMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
    }

    @Override
    public ProtocolMessage execute(ProtocolMessage request, AuthPrincipal principal) {
        try {
            LOGGER.info("Executing GetShowInfo for user: " + principal.userId() + " (username: " + principal.username() + ")");

            // Find the customer associated with the authenticated user
            Customer foundCustomer = null;
            List<Customer> allCustomers = new ArrayList<>();
            customerRepo.findAll().forEach(allCustomers::add);

            for (Customer customer : allCustomers) {
                List<CustomerRepresentative> representatives = new ArrayList<>();
                customer.representatives().forEach(representatives::add);

                for (CustomerRepresentative rep : representatives) {
                    String repUserId = rep.user().identity().toString();

                    if (repUserId.equals(principal.userId())) {
                        foundCustomer = customer;
                        break;
                    }
                }
                if (foundCustomer != null) break;
            }

            if (foundCustomer == null) {
                LOGGER.warning("No customer found for user: " + principal.userId());
                return new ProtocolMessage(OpCode.ERROR, "No customer found for the authenticated user.");
            }

            // Query show proposals for the customerAdd commentMore actions
            List<ShowProposal> proposals = new ArrayList<>();
            for (ShowProposal proposal : showProposalRepo.findAll()) {
                if (proposal.originatingShowRequest() != null &&
                        proposal.originatingShowRequest().getVatCostumer().equals(foundCustomer.vatNumber())) {
                    proposals.add(proposal);
                    LOGGER.info("Found proposal: " + proposal.getId());
                }
            }

            // Convert proposals to DTOs before serialization
            List<ShowProposalDTO> proposalDTOs = proposals.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

            // Serialize DTOs to JSON
            String jsonResponse = objectMapper.writeValueAsString(proposalDTOs);
            LOGGER.info("Returning " + proposals.size() + " proposals");
            return new ProtocolMessage(OpCode.SUCCESS, jsonResponse);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in GetShowInfo: " + e.getMessage(), e);
            return new ProtocolMessage(OpCode.ERROR, "Error retrieving show info: " + e.getMessage());
        }
    }

    private ShowProposalDTO convertToDTO(ShowProposal proposal) {
        ShowProposalDTO dto = new ShowProposalDTO();
        dto.id = proposal.getId();
        dto.status = proposal.getStatus().toString();
        dto.totalNumberOfDrones = proposal.getTotalNumberOfDrones();

        if (proposal.originatingShowRequest() != null) {
            dto.showRequestId = proposal.originatingShowRequest().getId();
            dto.duration = proposal.originatingShowRequest().getDuration().toString();
            dto.vatNumber = proposal.originatingShowRequest().getVatCostumer().toString();
        }

        // Convert drone models
        dto.droneModels = proposal.getProposedDroneModels().stream()
                .map(cfg -> {
                    DroneModelDTO modelDTO = new DroneModelDTO();
                    modelDTO.modelName = cfg.getDroneModel().getModelName();
                    modelDTO.quantity = cfg.getQuantity();
                    return modelDTO;
                })
                .collect(Collectors.toList());

        // Convert figures
        dto.figures = proposal.getFigures().stream()
                .map(fig -> fig.getFigureId().toString())
                .collect(Collectors.toList());

        if (proposal.getTemplate() != null) {
            dto.templateName = proposal.getTemplate().getTemplateName();
        }

        dto.simulationVideoLink = proposal.getSimulationVideoLink();
        dto.crmResponse = proposal.getCrmResponse();

        return dto;
    }

    // DTO classes for serialization
    private static class ShowProposalDTO {
        public Long id;
        public String status;
        public int totalNumberOfDrones;
        public Long showRequestId;
        public String duration;
        public String vatNumber;
        public List<DroneModelDTO> droneModels;
        public List<String> figures;
        public String templateName;
        public String simulationVideoLink;
        public String crmResponse;
    }

    private static class DroneModelDTO {
        public String modelName;
        public int quantity;
    }
}
