package com.shodrone.showProposalManagement.domain;

import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.domain.DroneType;
import eapli.framework.domain.model.DomainEntity;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "drone_assignments")
public class DroneAssignment implements DomainEntity<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "drone_assignment_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "figure_drone_type_id", nullable = false)
    private DroneType figureDroneType; // O tipo de drone que a figura requer

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "show_drone_model_id", nullable = false)
    private DroneModel assignedShowDroneModel; // O modelo de drone específico atribuído

    @ManyToOne
    @JoinColumn(name = "show_proposal_figure_id", insertable = false, updatable = false) // Coluna marcada como não inserível/atualizável por este lado
    private ShowProposalFigure showProposalFigure;

    protected DroneAssignment() {
        // Construtor para JPA
    }

    public DroneAssignment(DroneType figureDroneType, DroneModel assignedShowDroneModel, ShowProposalFigure showProposalFigure) {
        Preconditions.nonNull(figureDroneType, "Figure drone type cannot be null for assignment.");
        Preconditions.nonNull(assignedShowDroneModel, "Assigned show drone model cannot be null for assignment.");
        Preconditions.nonNull(showProposalFigure, "ShowProposalFigure cannot be null for assignment.");
        this.figureDroneType = figureDroneType;
        this.assignedShowDroneModel = assignedShowDroneModel;
        this.showProposalFigure = showProposalFigure;
    }

    public Long getId() {
        return id;
    }

    public DroneType getFigureDroneType() {
        return figureDroneType;
    }

    public DroneModel getAssignedShowDroneModel() {
        return assignedShowDroneModel;
    }

    public ShowProposalFigure getShowProposalFigure() {
        return showProposalFigure;
    }

    @Override
    public boolean sameAs(Object other) {
        if (!(other instanceof DroneAssignment)) {
            return false;
        }
        final DroneAssignment that = (DroneAssignment) other;
        if (this.id != null && that.id != null) {
            return Objects.equals(this.id, that.id);
        }
        return Objects.equals(this.figureDroneType, that.figureDroneType) &&
                Objects.equals(this.assignedShowDroneModel, that.assignedShowDroneModel) &&
                Objects.equals(this.showProposalFigure, that.showProposalFigure); // Comparar pelo pai também
    }

    @Override
    public Long identity() {
        return this.id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DroneAssignment that = (DroneAssignment) o;
        if (id != null && that.id != null) {
            return Objects.equals(id, that.id);
        }
        // Evitar recursão infinita se ShowProposalFigure.equals chama DroneAssignment.equals
        // A igualdade de negócio pode ser complexa para entidades filhas.
        // Muitas vezes, a identidade do pai + identidade dos componentes é suficiente.
        return Objects.equals(figureDroneType, that.figureDroneType) &&
                Objects.equals(assignedShowDroneModel, that.assignedShowDroneModel) &&
                (showProposalFigure != null && that.showProposalFigure != null ?
                        showProposalFigure.identity().equals(that.showProposalFigure.identity()) :
                        showProposalFigure == that.showProposalFigure); // Comparar identidades do pai se possível
    }

    @Override
    public int hashCode() {
        if (id != null) {
            return Objects.hash(id);
        }
        // Evitar recursão infinita
        return Objects.hash(figureDroneType, assignedShowDroneModel,
                (showProposalFigure != null ? showProposalFigure.identity() : null));
    }
}