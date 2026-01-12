package com.shodrone.showProposalManagement.application;

import com.shodrone.DSL.proposal.ProposalGenerator;
import com.shodrone.ShowRequestMangement.domain.ShowRequest;
import com.shodrone.ShowRequestMangement.repository.ShowRequestRepository;
import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import com.shodrone.customermanagement.repositories.CustomerRepository;
import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.figuremanagement.domain.Figure;
import com.shodrone.showProposalManagement.domain.ProposalTemplate;
import com.shodrone.showProposalManagement.domain.ProposedDroneConfiguration;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.domain.ShowProposalFigure;
import com.shodrone.showProposalManagement.enums.ProposalStatus;
import com.shodrone.showProposalManagement.repository.ProposalTemplateRepository;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import com.shodrone.showProposalManagement.domain.*;
import com.shodrone.figuremanagement.domain.Figure;
import com.shodrone.dronemanagement.domain.DroneModel;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.StreamSupport;

public class SendShowProposalAsCRMCToCustomerController {
    private final ShowProposalRepository proposalRepo;
    private final ProposalTemplateRepository proposalTemplateRepo;
    private final ShowRequestRepository requestRepo;
    private final CustomerRepository customerRepo;
    private final AuthorizationService authz;

    public SendShowProposalAsCRMCToCustomerController(final AuthorizationService authz, final ShowProposalRepository proposalRepo,
                                                      final ShowRequestRepository requestRepo,
                                                      final CustomerRepository customerRepo,
                                                      final ProposalTemplateRepository proposalTemplateRepo) {
        this.authz = authz;
        this.proposalRepo = proposalRepo;
        this.requestRepo = requestRepo;
        this.customerRepo = customerRepo;
        this.proposalTemplateRepo = proposalTemplateRepo;
    }

    public List<ShowProposal> listShowProposalsByStatus() {
        Iterable<ShowProposal> iterable = proposalRepo.findByStatus(ProposalStatus.DRAFT);
        return StreamSupport.stream(iterable.spliterator(), false).toList();
    }

    public Optional<Customer> findCustomerByVat(VATNumber vatNumber) {
        return customerRepo.ofIdentity(vatNumber); // standard JPA repo method
    }

    public Optional<ShowProposal> findProposalById(Long id) {
        return proposalRepo.ofIdentity(id);
    }

    public Optional<ProposalTemplate> findProposalTemplateById(Long id) {
        return proposalTemplateRepo.findByID(id);
    }

    /**
     * 1 Vai pegar no proposal escolhido vai a bd buscar o template do proposal done
     * 2 Vai meter no proposal generator
     * 3 vai pegar no template content
     * 4 vai usar o proposal data e o generateproposal
     * 5 vai dar mensagem de sucesso
     *
     * @param
     */
    public void sendProposalToCustomer(Long proposalID) {
        // vai buscar proposal
        Optional<ShowProposal> proposal = findProposalById(proposalID);
        if (proposal == null) throw new IllegalArgumentException("Proposal cannot be null.");
        //get template
        Optional<ProposalTemplate> proTemplate = findProposalTemplateById(proposal.get().getTemplate().getId());
        if (proTemplate == null) throw new IllegalArgumentException("Proposal Template cannot be null.");

        // generate proposal with filled in data
      //  Map<String, String> placeHoldersValue=buildDynamicPlaceholders(proposal,) ;


       // proposal.sendToCustomerAccepted();  // domain logic
        // proposalRepo.save(proposal); // persist status change
    }
/**
    public static Map<String, String> buildDynamicPlaceholders(
            ShowProposal proposal,
            ShowRequest request,

    ) {
        Map<String, String> placeholders = new LinkedHashMap<>();

        // 1. Basic fields
        placeholders.put("[Customer Representative Name]", representative.name());
        placeholders.put("[Company name]", customer.name());
        placeholders.put("[Address with postal code and country]", customer.address().toString());
        placeholders.put("[VAT Number]", customer.vatNumber().toString());

        placeholders.put("[proposal number]", proposal.identity().toString());
        placeholders.put("[show proposal number]", proposal.identity().toString());
        placeholders.put("[date]", proposal.getCreatedAt().toLocalDate().toString());
        placeholders.put("[link to show video]", Optional.ofNullable(proposal.getSimulationVideoLink()).orElse("https://shodrone.com/unavailable"));
        placeholders.put("[insurance amount]", insuranceAmount);
        placeholders.put("[CRM Manager Name]", crmManagerName);

        // 2. Event details
        ShowRequest request = proposal.getOriginatingShowRequest();
        placeholders.put("[GPS coordinates of the location]", request.getLocation());
        placeholders.put("[date of the event]", request.getDate());
        placeholders.put("[time of the event]", request.getTime());
        placeholders.put("[duration]", request.getDuration().toString());

        // 3. Dynamic list of drones
        StringBuilder droneList = new StringBuilder();
        for (ProposedDroneConfiguration config : proposal.getProposedDroneModels()) {
            DroneModel model = config.getDroneModel();
            droneList.append(model.modelName()).append(" – ").append(config.getQuantity()).append(" units.\n");
        }
        placeholders.put("[model] – [quantity] units.", droneList.toString().trim());

        // 4. Dynamic list of figures
        StringBuilder figureList = new StringBuilder();
        for (ShowProposalFigure spf : proposal.getConfiguredFigures()) {
            Figure fig = spf.getFigure();
            figureList.append(spf.getPositionInShow()).append(" – ").append(fig.getDescription()).append("\n");
        }
        placeholders.put("[position in show] – [figure name]", figureList.toString().trim());

        return placeholders;
    }
**/


}