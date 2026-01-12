package com.shodrone.showProposalManagement.domain;

import com.shodrone.dronemanagement.domain.DroneModel;
import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entity representing a configuration of a drone model and quantity for a show proposal.
 */
@Entity
@Table(name = "proposed_drone_configurations")
public class ProposedDroneConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "show_proposal_id", nullable = false)
    private ShowProposal showProposal;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "drone_model_id")
    private DroneModel droneModel;

    @Column(nullable = false)
    private int quantity;

    protected ProposedDroneConfiguration() {}

    /**
     * Creates a new configuration for a drone model in a show proposal.
     * @param proposal the show proposal
     * @param droneModel the drone model
     * @param quantity the quantity of drones of this model
     */
    public ProposedDroneConfiguration(ShowProposal proposal, DroneModel droneModel, int quantity) {
        this.showProposal = proposal;
        this.droneModel = droneModel;
        this.quantity = quantity;
    }

    public DroneModel getDroneModel() {
        return droneModel;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProposedDroneConfiguration that = (ProposedDroneConfiguration) o;
        if (this.id != null && that.id != null) {
            return Objects.equals(id, that.id);
        }
        return quantity == that.quantity &&
                Objects.equals(droneModel, that.droneModel) &&
                Objects.equals(showProposal, that.showProposal);
    }

    @Override
    public int hashCode() {
        if (this.id != null) {
            return Objects.hash(id);
        }
        return Objects.hash(droneModel, quantity, showProposal);
    }
}