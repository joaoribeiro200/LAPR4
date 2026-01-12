package com.shodrone.showProposalManagement.application;

import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.domain.DroneType;
import com.shodrone.figuremanagement.domain.Figure;
import com.shodrone.figuremanagement.repositories.FigureRepository;
import com.shodrone.showProposalManagement.domain.ProposedDroneConfiguration;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.enums.ProposalStatus;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.dronemanagement.repositories.DroneModelRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.*;

@UseCaseController
public class AddFigureToShowProposalController {

    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final ShowProposalRepository proposalRepo = PersistenceContext.repositories().showProposals();
    private final FigureRepository figureRepo = PersistenceContext.repositories().figures();
    private final DroneModelRepository droneModelRepo = PersistenceContext.repositories().droneModels();

    public List<ShowProposal> getModifiableShowProposals() {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        List<ShowProposal> result = new ArrayList<>();

        for (ShowProposal sp : proposalRepo.findAll()) {
            if (sp.getStatus() == ProposalStatus.DRAFT) {
                // Force load associated collections
                sp.getProposedDroneModels().size();
                sp.getFigures().size();
                if (sp.getTemplate() != null) sp.getTemplate().getTemplateName();
                if (sp.getOriginatingShowRequest() != null) sp.getOriginatingShowRequest().getDuration();
                result.add(sp);
            }
        }

        return result;
    }

    public List<Figure> getActiveFigures() {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        return figureRepo.findActiveFigures();
    }

    public List<DroneModel> getDroneModelsFromProposal(ShowProposal proposal) {
        List<DroneModel> models = new ArrayList<>();
        for (ProposedDroneConfiguration cfg : proposal.getProposedDroneModels()) {
            models.add(cfg.getDroneModel());
        }
        return models;
    }

    public ShowProposal addFigureToProposal(Long proposalId, Long figureId, Map<Long, Long> droneAssignments) {
        ShowProposal proposal = proposalRepo.ofIdentity(proposalId)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found: " + proposalId));

        Figure figure = figureRepo.ofIdentity(figureId)
                .orElseThrow(() -> new IllegalArgumentException("Figure not found: " + figureId));

        if (!figure.isActive()) {
            throw new IllegalStateException("Figure is not active.");
        }

        if (proposal.getStatus() != ProposalStatus.DRAFT) {
            throw new IllegalStateException("Proposal is not modifiable.");
        }

        Map<DroneType, DroneModel> resolvedAssignments = new HashMap<>();
        for (Map.Entry<Long, Long> entry : droneAssignments.entrySet()) {
            DroneType type = figure.getRequiredDroneTypes().stream()
                    .filter(dt -> dt.identity().equals(entry.getKey()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Invalid drone type ID: " + entry.getKey()));

            DroneModel model = droneModelRepo.ofIdentity(entry.getValue())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid drone model ID: " + entry.getValue()));

            resolvedAssignments.put(type, model);
        }

        proposal.addConfiguredFigure(figure, resolvedAssignments);
        return proposalRepo.save(proposal);
    }
}
