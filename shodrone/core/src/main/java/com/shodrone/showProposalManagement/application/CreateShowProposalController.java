package com.shodrone.showProposalManagement.application;

import com.shodrone.ShowRequestMangement.domain.ShowRequest;
import com.shodrone.ShowRequestMangement.repository.ShowRequestRepository;
import com.shodrone.figuremanagement.domain.FigureCategory;
import com.shodrone.figuremanagement.domain.FigureCategoryStatus;
import com.shodrone.figuremanagement.domain.valueobjects.CategoryName;
import com.shodrone.figuremanagement.dto.FigureCategoryDTO;
import com.shodrone.figuremanagement.repositories.FigureCategoryRepository;
import com.shodrone.showProposalManagement.domain.ProposalTemplate;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.infrastructure.persistence.RepositoryFactory;
import com.shodrone.showProposalManagement.dto.ShowProposalDTO;
import com.shodrone.showProposalManagement.repository.ProposalTemplateRepository;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import jakarta.transaction.Transactional;

import java.util.Optional;

/**
 * Application service responsible for handling the show proposal creation process (US310).
 * <p>
 * This controller implements the {@link CreateShowProposalUseCase} (interface a ser criada) and performs:
 * <ul>
 *     <li>Authentication and role authorization.</li>
 *     <li>Validation of input data from the DTO.</li>
 *     <li>Retrieval of referenced entities (ShowRequest, ProposalTemplate).</li>
 *     <li>Uniqueness check to ensure a ShowRequest does not have multiple proposals.</li>
 *     <li>Creation and persistence of a new {@link ShowProposal}.</li>
 * </ul>
 */
@UseCaseController
public class CreateShowProposalController implements CreateShowProposalUseCase {

    private AuthorizationService authz;
    private RepositoryFactory repositoryFactory;
    private ShowProposalRepository showProposalRepo;
    private ShowRequestRepository showRequestRepo;
    private ProposalTemplateRepository templateRepo;
    final String defaultTemplateName = "Default";

    // Construtor padrão (produção)
    public CreateShowProposalController() {
        this.authz = AuthzRegistry.authorizationService();
        this.repositoryFactory = PersistenceContext.repositories();
        this.showProposalRepo = repositoryFactory.showProposals();
        this.showRequestRepo = repositoryFactory.showRequests();
        this.templateRepo = repositoryFactory.proposalTemplates();
    }

    public CreateShowProposalController(AuthorizationService authz, ProposalTemplateRepository templateRepo) {
        this.authz = authz;
        this.templateRepo = templateRepo;
    }

    // Construtor para testes (injeção de mocks)
    public CreateShowProposalController(
            AuthorizationService authz,
            ShowProposalRepository showProposalRepo,
            ShowRequestRepository showRequestRepo,
            ProposalTemplateRepository templateRepo
    ) {
        this.authz = authz;
        this.repositoryFactory = null;
        this.showProposalRepo = showProposalRepo;
        this.showRequestRepo = showRequestRepo;
        this.templateRepo = templateRepo;
    }

    /**
     * Creates a new show proposal based on an existing show request and a proposal template.
     *
     * @param dto the data transfer object containing the necessary IDs and details.
     * @return the newly created {@link ShowProposal} entity.
     * @throws IllegalArgumentException if required data is missing, invalid, or referenced entities are not found.
     * @throws IllegalStateException    if a proposal already exists for the given show request.
     */
    @Override
    @Transactional
    public ShowProposal createShowProposal(final ShowProposalDTO dto) {

        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);


        validateCreateProposalDTO(dto);


        final Long showRequestId = dto.getOriginatingShowRequestId();
        final ShowRequest originatingShowRequest = showRequestRepo.ofIdentity(showRequestId)
                .orElseThrow(() -> new IllegalArgumentException("ShowRequest with ID " + showRequestId + " not found."));

        Optional<ShowProposal> existingProposal = showProposalRepo.findByOriginatingShowRequest_Id(originatingShowRequest.getId()); // Ou um método específico no seu repo
        if (existingProposal.isPresent()) {
            throw new IllegalStateException("A ShowProposal already exists for ShowRequest ID " + originatingShowRequest.getId() +
                    ". Proposal ID: " + existingProposal.get().getId());
        }

        ProposalTemplate defaultTemplate = templateRepo.findByTemplateName(defaultTemplateName)
                .orElseGet(() -> {

                    ProposalTemplate created = new ProposalTemplate(defaultTemplateName, "Conteúdo padrão do template");
                    return templateRepo.save(created);
                });

        final ShowProposal newShowProposal = new ShowProposal(
                originatingShowRequest,
                dto.getTotalNumberOfDrones()
        );
        newShowProposal.setTemplate(defaultTemplate);


        return showProposalRepo.save(newShowProposal);
    }

    public ProposalTemplate createProposalTemplate(final ProposalTemplate proposalTemplate) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.ADMIN, ShodroneRoles.POWER_USER);

        final ProposalTemplate entity = new ProposalTemplate(proposalTemplate.getTemplateName(),proposalTemplate.getTemplateContent());
        final ProposalTemplate saved = templateRepo.save(entity);

        return saved;
    }

    /**
     * Validates the input {@link ShowProposalDTO} to ensure all required fields are present and valid.
     *
     * @param dto the data transfer object to validate.
     * @throws IllegalArgumentException if any required field is missing or invalid.
     */
    private void validateCreateProposalDTO(final ShowProposalDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Input DTO cannot be null.");
        }
        if (dto.getOriginatingShowRequestId() == null) {
            throw new IllegalArgumentException("Originating ShowRequest ID is required.");
        }
        if (dto.getTotalNumberOfDrones() <= 0) {
            throw new IllegalArgumentException("Total number of drones must be a positive integer.");
        }
    }
}