package com.shodrone.showProposalManagement.domain;

import com.shodrone.ShowRequestMangement.domain.ShowRequest;
import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.domain.DroneType;
import com.shodrone.figuremanagement.domain.Figure;
import com.shodrone.showProposalManagement.enums.ProposalStatus;
import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Entity
@Table(name = "show_proposals")
public class ShowProposal implements AggregateRoot<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @OneToOne(optional = false, cascade = CascadeType.MERGE, fetch = FetchType.LAZY)
    @JoinColumn(name = "show_request_id", unique = true)
    private ShowRequest originatingShowRequest;

    @Column(nullable = false)
    private int totalNumberOfDrones;

    @OneToMany(mappedBy = "proposal", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("positionInShow ASC")
    private List<ShowProposalFigure> configuredFigures = new ArrayList<>();

    @OneToMany(mappedBy = "showProposal", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ProposedDroneConfiguration> proposedDroneModels = new ArrayList<>();

    @ManyToOne(optional = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "proposal_template_id", nullable = true)
    private ProposalTemplate template;

    @Column(length = 1024)
    private String simulationVideoLink;

    @Column(length = 4096)
    private String generatedProposal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProposalStatus status;

    @Column(length = 2048)
    private String customerAcceptanceEmailReference;

    @Column(length = 2048)
    private String feedback;

    @Column(length = 2048)
    private String crmResponse;

    @Column
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime updatedAt;

    public ShowProposal(ShowRequest originatingShowRequest, int totalNumberOfDrones) {
        Preconditions.noneNull(originatingShowRequest, "Originating show request cannot be null.");
        this.originatingShowRequest = originatingShowRequest;
        this.totalNumberOfDrones = totalNumberOfDrones;
        this.status = ProposalStatus.DRAFT;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    protected ShowProposal() {
    }

    public void addConfiguredFigure(Figure figure, Map<DroneType, DroneModel> droneAssignments) {
        Preconditions.nonNull(figure, "Figure cannot be null.");
        Preconditions.nonNull(droneAssignments, "Drone assignments map cannot be null.");

        if (!figure.isActive()) {
            throw new IllegalArgumentException("Cannot add an inactive figure (ID: " + figure.identity() + ") to the proposal.");
        }

        if (!configuredFigures.isEmpty()) {
            ShowProposalFigure lastShowProposalFigure = configuredFigures.get(configuredFigures.size() - 1);
            if (lastShowProposalFigure.getFigure().equals(figure)) {
                throw new IllegalArgumentException("Cannot add the same figure (ID: " + figure.identity() + ") in consecutive positions.");
            }
        }

        for (DroneType requiredType : figure.getRequiredDroneTypes()) {
            if (!droneAssignments.containsKey(requiredType)) {
                throw new IllegalArgumentException("Missing drone assignment for required drone type: " + requiredType.getName() +
                        " for figure: " + figure.getDescription());
            }
            if (droneAssignments.get(requiredType) == null) {
                throw new IllegalArgumentException("Null drone model assigned for required drone type: " + requiredType.getName() +
                        " for figure: " + figure.getDescription());
            }
        }
        for (DroneType assignedType : droneAssignments.keySet()) {
            if (!figure.getRequiredDroneTypes().contains(assignedType)) {
                throw new IllegalArgumentException("Drone type " + assignedType.getName() + " was assigned but is not required by figure " + figure.getDescription());
            }
        }


        int position = configuredFigures.size();
        ShowProposalFigure newShowProposalFigure = new ShowProposalFigure(this, figure, position, droneAssignments);
        this.configuredFigures.add(newShowProposalFigure);
        this.updatedAt = LocalDateTime.now();
    }

    public boolean removeConfiguredFigure(ShowProposalFigure showProposalFigure) {
        Preconditions.nonNull(showProposalFigure);
        boolean removed = this.configuredFigures.remove(showProposalFigure);
        if (removed) {
            for (int i = 0; i < configuredFigures.size(); i++) {
                configuredFigures.get(i).setPositionInShowInternal(i);
            }
            this.updatedAt = LocalDateTime.now();
        }
        return removed;
    }

    public List<ShowProposalFigure> getConfiguredFigures() {
        return new ArrayList<>(configuredFigures);
    }


    public void setTemplate(ProposalTemplate template) {
        this.template = template;
        this.updatedAt = LocalDateTime.now();
    }

    public void addProposedDroneModel(DroneModel droneModel, int quantity) {
        Preconditions.noneNull(droneModel);
        Preconditions.ensure(quantity > 0, "Quantity must be positive.");
        this.proposedDroneModels.add(new ProposedDroneConfiguration(this, droneModel, quantity));
        this.updatedAt = LocalDateTime.now();
    }

    public void updateTotalNumberOfDrones() {
        this.totalNumberOfDrones = proposedDroneModels.stream()
                .mapToInt(ProposedDroneConfiguration::getQuantity)
                .sum();
        this.updatedAt = LocalDateTime.now();
    }

    public void setSimulationVideoLink(String simulationVideoLink) {
        this.simulationVideoLink = simulationVideoLink;
        this.updatedAt = LocalDateTime.now();
    }

    public void sendToCustomer() {
        if (this.status == ProposalStatus.DRAFT) {
            this.status = ProposalStatus.SENT_TO_CUSTOMER;
            this.updatedAt = LocalDateTime.now();
        } else {
            throw new IllegalStateException("Proposal can only be sent if it's in DRAFT status.");
        }
    }
    public void sendToCustomerAccepted() {
        if (this.status == ProposalStatus.ACCEPTED) {
            this.status = ProposalStatus.SENT_TO_CUSTOMER;
            this.updatedAt = LocalDateTime.now();
        } else {
            throw new IllegalStateException("Proposal can only be sent if it's in ACCEPTED status.");
        }
    }
    public void markAsAccepted() {
        if (this.status == ProposalStatus.ACCEPTED_BY_CUSTOMER) {
            this.status = ProposalStatus.SCHEDULED;
            this.updatedAt = LocalDateTime.now();
        } else {
            throw new IllegalStateException("Proposal can only be scheduled if it was Accepted by the Customer.");
        }
    }

    public void markAsAcceptedByCustomer(String feedbackText, String acceptanceEmailReference) {
        if (this.status == ProposalStatus.SENT_TO_CUSTOMER) {
            this.status = ProposalStatus.ACCEPTED_BY_CUSTOMER;
            this.customerAcceptanceEmailReference = acceptanceEmailReference;
            this.updatedAt = LocalDateTime.now();
            this.feedback = feedbackText;
            this.crmResponse = null;
        } else {
            throw new IllegalStateException("Proposal can only be accepted if it was SENT_TO_CUSTOMER.");
        }
    }

    public void markAsRejectedByCustomer(String feedbackText, String acceptanceEmailReference) {
        if (this.status == ProposalStatus.SENT_TO_CUSTOMER) {
            this.status = ProposalStatus.REJECTED_BY_CUSTOMER;
            this.customerAcceptanceEmailReference = acceptanceEmailReference;
            this.updatedAt = LocalDateTime.now();
            this.feedback = feedbackText;
            this.crmResponse = null;
        } else {
            throw new IllegalStateException("Proposal can only be accepted if it was SENT_TO_CUSTOMER.");
        }
    }

    public void respondAndResendToCustomer(String crmResponseText) {
        Preconditions.ensure(this.status == ProposalStatus.REJECTED_BY_CUSTOMER,
                "Proposal must be in REJECTED_BY_CUSTOMER status to be responded to and resent.");
        Preconditions.nonEmpty(crmResponseText, "CRM response cannot be empty.");

        this.crmResponse = crmResponseText;
        this.status = ProposalStatus.SENT_TO_CUSTOMER;
        this.feedback = null;
        this.customerAcceptanceEmailReference = null;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public ShowRequest getOriginatingShowRequest() {
        return originatingShowRequest;
    }

    public int getTotalNumberOfDrones() {
        return totalNumberOfDrones;
    }


    public List<Figure> getFigures() {
        List<Figure> actualFigures = new ArrayList<>();
        for (ShowProposalFigure spf : this.configuredFigures) {
            actualFigures.add(spf.getFigure());
        }
        return actualFigures;
    }


    public List<ProposedDroneConfiguration> getProposedDroneModels() {
        return new ArrayList<>(proposedDroneModels);
    }

    public ProposalTemplate getTemplate() {
        return template;
    }

    public String getSimulationVideoLink() {
        return simulationVideoLink;
    }

    public ProposalStatus getStatus() {
        return status;
    }

    public String getCustomerAcceptanceEmailReference() {
        return customerAcceptanceEmailReference;
    }

    public String getFeedback() {
        return feedback;
    }

    public String getCrmResponse() {
        return crmResponse;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }


    @Override
    public boolean sameAs(Object other) {
        if (!(other instanceof ShowProposal)) {
            return false;
        }
        final ShowProposal that = (ShowProposal) other;
        return this.id != null && Objects.equals(this.id, that.id);
    }

    @Override
    public Long identity() {
        return this.id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ShowProposal that = (ShowProposal) o;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public ShowRequest originatingShowRequest() {
        return originatingShowRequest;
    }

    /**
     * Adds or updates the configuration of a drone model for this proposal.
     * Inventory validation is performed externally (in the Application Service) before calling this method.
     *
     * @param droneModel The drone model to configure.
     * @param quantity   The desired quantity for this model. Must be > 0 to add/update,
     *                   or <= 0 to remove.
     * @throws IllegalArgumentException if droneModel is null or if the total exceeds the allowed maximum.
     */
    public void configureDroneModel(DroneModel droneModel, int quantity) {
        if (droneModel == null) {
            throw new IllegalArgumentException("DroneModel cannot be null.");
        }

        int totalWithoutThisModel = this.proposedDroneModels.stream()
                .filter(config -> !config.getDroneModel().equals(droneModel))
                .mapToInt(ProposedDroneConfiguration::getQuantity)
                .sum();

        int newTotal = totalWithoutThisModel + (quantity > 0 ? quantity : 0);

        if (newTotal > this.totalNumberOfDrones) {
            throw new IllegalArgumentException("The sum of the drone model quantities (" + newTotal +
                    ") exceeds the maximum allowed for this proposal (" + this.totalNumberOfDrones + ").");
        }

        this.proposedDroneModels.removeIf(config -> config.getDroneModel().equals(droneModel));

        if (quantity > 0) {
            this.proposedDroneModels.add(new ProposedDroneConfiguration(this, droneModel, quantity));
        }

        this.updatedAt = LocalDateTime.now();
    }

}