package commands;

import auth.AuthPrincipal;
import auth.SessionManager;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.repositories.CustomerRepository;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import protocol.ProtocolMessage;
import protocol.OpCode;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;

public class AcceptRejectProposalCommand implements Command {
    private static final Logger LOGGER = Logger.getLogger(AcceptRejectProposalCommand.class.getName());
    private final SessionManager sessionManager;
    private final InetAddress clientIP;
    private final ShowProposalRepository showProposalRepo;
    private final CustomerRepository customerRepo;
    private final ObjectMapper objectMapper;

    public AcceptRejectProposalCommand(SessionManager sessionManager, InetAddress clientIP) {
        this.sessionManager = sessionManager;
        this.clientIP = clientIP;
        this.showProposalRepo = PersistenceContext.repositories().showProposals();
        this.customerRepo = PersistenceContext.repositories().customers();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public ProtocolMessage execute(ProtocolMessage request, AuthPrincipal principal) {
        try {
            LOGGER.info("Executing AcceptRejectProposal for user: " + principal.userId());
            
            // Parse request data
            String[] parts = request.getDataAsString().split("\\|");
            if (parts.length != 3) {
                return new ProtocolMessage(OpCode.ERROR, "Invalid request format");
            }

            Long proposalId = Long.parseLong(parts[0]);
            String action = parts[1];
            String feedback = parts[2];

            Customer foundCustomer = null;
            List<Customer> allCustomers = new ArrayList<>();
            customerRepo.findAll().forEach(allCustomers::add);

            for (Customer customer : allCustomers) {
                for (CustomerRepresentative rep : customer.representatives()) {
                    if (rep.user().identity().toString().equals(principal.userId())) {
                        foundCustomer = customer;
                        break;
                    }
                }
                if (foundCustomer != null) break;
            }

            if (foundCustomer == null) {
                return new ProtocolMessage(OpCode.ERROR, "No customer found for the authenticated user.");
            }

            // Find and validate the proposal
            ShowProposal proposal = showProposalRepo.ofIdentity(proposalId)
                    .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));

            if (!proposal.originatingShowRequest().getVatCostumer().equals(foundCustomer.vatNumber())) {
                return new ProtocolMessage(OpCode.ERROR, "This representative cannot act on this proposal.");
            }

            // Process the action
            String usernameReference = principal.username();
            if ("ACCEPT".equals(action)) {
                proposal.markAsAcceptedByCustomer(feedback, usernameReference);
            } else if ("REJECT".equals(action)) {
                proposal.markAsRejectedByCustomer(feedback, usernameReference);
            } else {
                return new ProtocolMessage(OpCode.ERROR, "Invalid action. Must be ACCEPT or REJECT.");
            }

            showProposalRepo.save(proposal);
            return new ProtocolMessage(OpCode.SUCCESS, "Proposal " + action.toLowerCase() + "ed successfully.");

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in AcceptRejectProposal: " + e.getMessage(), e);
            return new ProtocolMessage(OpCode.ERROR, "Error processing proposal: " + e.getMessage());
        }
    }
} 