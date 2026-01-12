package com.shodrone.showProposalManagement.domain;

import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.domain.DroneType;
import com.shodrone.figuremanagement.domain.Figure;
import eapli.framework.domain.model.DomainEntity;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.*;

import java.util.*;

@Entity
@Table(name = "show_proposal_configured_figures") // Nova tabela para estas entidades
public class ShowProposalFigure implements DomainEntity<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "show_proposal_figure_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "proposal_id", nullable = false)
    private ShowProposal proposal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "figure_id", nullable = false)
    private Figure figure;

    @Column(name = "position_in_show", nullable = false)
    private int positionInShow;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "show_proposal_figure_id", nullable = false) // FK na tabela DroneAssignment
    private List<DroneAssignment> droneAssignments = new ArrayList<>();

    protected ShowProposalFigure() {
        // Construtor para JPA
    }

    public ShowProposalFigure(ShowProposal proposal, Figure figure, int positionInShow, Map<DroneType, DroneModel> assignments) {
        Preconditions.nonNull(proposal, "Proposal cannot be null for ShowProposalFigure.");
        Preconditions.nonNull(figure, "Figure cannot be null for ShowProposalFigure.");
        Preconditions.nonNull(assignments, "Assignments map cannot be null for ShowProposalFigure.");
        Preconditions.ensure(positionInShow >= 0, "Position must be non-negative.");

        this.proposal = proposal;
        this.figure = figure;
        this.positionInShow = positionInShow;

        // Validar e criar DroneAssignment objects
        Set<DroneType> figureRequiredTypes = figure.getRequiredDroneTypes();
        Preconditions.ensure(assignments.keySet().containsAll(figureRequiredTypes),
                "All required drone types for the figure must be assigned.");
        Preconditions.ensure(figureRequiredTypes.containsAll(assignments.keySet()),
                "Only required drone types for the figure can be assigned.");


        assignments.forEach((droneType, droneModel) -> {
            if (!figureRequiredTypes.contains(droneType)) { // Dupla verificação, já coberta acima mas segura
                throw new IllegalArgumentException("Drone type " + droneType.getName() +
                        " is not required by figure " + figure.getDescription());
            }
            Preconditions.nonNull(droneModel, "Assigned drone model for type " + droneType.getName() + " cannot be null.");
            this.droneAssignments.add(new DroneAssignment(droneType, droneModel, this));
        });
    }

    public Long getId() {
        return id;
    }

    public ShowProposal getProposal() {
        return proposal;
    }

    public Figure getFigure() {
        return figure;
    }

    public int getPositionInShow() {
        return positionInShow;
    }

    // Método para uso interno para atualizar a posição, se necessário (ex: ao remover um item da lista)
    void setPositionInShowInternal(int positionInShow) {
        this.positionInShow = positionInShow;
    }


    public List<DroneAssignment> getDroneAssignments() {
        return new ArrayList<>(droneAssignments); // Retorna cópia
    }

    @Override
    public boolean sameAs(Object other) {
        if (!(other instanceof ShowProposalFigure)) {
            return false;
        }
        final ShowProposalFigure that = (ShowProposalFigure) other;
        // A identidade é geralmente baseada no ID para entidades persistidas.
        // Se não persistido, pode ser uma combinação de proposal, figure e posição.
        if (this.id != null && that.id != null) {
            return Objects.equals(this.id, that.id);
        }
        return Objects.equals(this.proposal, that.proposal) &&
                Objects.equals(this.figure, that.figure) &&
                this.positionInShow == that.positionInShow;
    }

    @Override
    public Long identity() {
        return this.id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ShowProposalFigure that = (ShowProposalFigure) o;
        // Para entidades JPA, a igualdade é frequentemente baseada no ID após a persistência.
        if (id != null && that.id != null) {
            return Objects.equals(id, that.id);
        }
        // Antes da persistência, ou se os IDs não estiverem disponíveis,
        // a igualdade pode ser baseada em campos de negócio significativos.
        return positionInShow == that.positionInShow &&
                Objects.equals(proposal, that.proposal) && // Cuidado com referências cíclicas em equals/hashCode
                Objects.equals(figure, that.figure);
    }

    @Override
    public int hashCode() {
        // Similar ao equals, usa ID se disponível.
        if (id != null) {
            return Objects.hash(id);
        }
        return Objects.hash(proposal, figure, positionInShow); // Cuidado com referências cíclicas
    }
}