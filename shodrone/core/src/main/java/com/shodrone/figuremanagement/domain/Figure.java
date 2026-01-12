package com.shodrone.figuremanagement.domain;

import com.shodrone.dronemanagement.domain.DroneType; // Importar DroneType
import com.shodrone.figuremanagement.dto.FigureDTO;
import eapli.framework.domain.model.AggregateRoot;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;


@Entity
@Table(name = "figures")
public class Figure implements AggregateRoot<Long> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "figure_id")
    private Long figureId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private FigureCategory category;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "is_exclusive", nullable = false)
    private boolean isExclusive;


    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private FigureStatus status = FigureStatus.DRAFT;

    @Column(name = "created_on")
    private LocalDateTime createdOn = LocalDateTime.now();

    @Column(name = "last_updated_on")
    private LocalDateTime lastUpdatedOn = LocalDateTime.now();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "figure_required_drone_types",
            joinColumns = @JoinColumn(name = "figure_id"),
            inverseJoinColumns = @JoinColumn(name = "drone_type_id")
    )
    private Set<DroneType> requiredDroneTypes = new HashSet<>();

    public Figure() {
        // Construtor padrão para JPA
    }

    public Figure(FigureCategory category, String description, boolean isExclusive, Set<DroneType> requiredDroneTypes) {
        this.category = category;
        this.description = description;
        this.isExclusive = isExclusive;
        this.status = FigureStatus.DRAFT;
        this.createdOn = LocalDateTime.now();
        this.lastUpdatedOn = this.createdOn;
        this.requiredDroneTypes = requiredDroneTypes != null ? new HashSet<>(requiredDroneTypes) : new HashSet<>();
    }

    // Construtor existente, pode ser mantido ou modificado para incluir requiredDroneTypes
    public Figure(FigureCategory category, String description, boolean isExclusive) {
        this.category = category;
        this.description = description;
        this.isExclusive = isExclusive;
        this.status = FigureStatus.DRAFT;
        this.createdOn = LocalDateTime.now();
        this.lastUpdatedOn = this.createdOn;
        this.requiredDroneTypes = new HashSet<>(); // Inicializa como vazio
    }


    public Set<DroneType> getRequiredDroneTypes() {
        return new HashSet<>(requiredDroneTypes); // Retorna cópia
    }

    public void setRequiredDroneTypes(Set<DroneType> requiredDroneTypes) {
        this.requiredDroneTypes = requiredDroneTypes != null ? new HashSet<>(requiredDroneTypes) : new HashSet<>();
        this.lastUpdatedOn = LocalDateTime.now();
    }

    public void addRequiredDroneType(DroneType droneType) {
        if (droneType != null) {
            this.requiredDroneTypes.add(droneType);
            this.lastUpdatedOn = LocalDateTime.now();
        }
    }

    public void removeRequiredDroneType(DroneType droneType) {
        this.requiredDroneTypes.remove(droneType);
        this.lastUpdatedOn = LocalDateTime.now();
    }

    // Métodos activate, decommission, getters, setters, equals, hashCode, etc. existentes
    // ... (restante da classe como fornecida, com os getters e setters para os novos campos)

    public void setStatus(FigureStatus status) {
        this.status = status;
    }

    public void setLastUpdatedOn(LocalDateTime lastUpdatedOn) {
        this.lastUpdatedOn = lastUpdatedOn;
    }

    public void activate() {
        this.status = FigureStatus.ACTIVE;
        this.lastUpdatedOn = LocalDateTime.now();
    }

    public void decommission() {
        this.status = FigureStatus.DECOMMISSIONED;
        this.lastUpdatedOn = LocalDateTime.now();
    }

    public boolean isDraft() {
        return this.status == FigureStatus.DRAFT;
    }

    public boolean isActive() {
        return this.status == FigureStatus.ACTIVE;
    }

    public boolean isDecommissioned() {
        return this.status == FigureStatus.DECOMMISSIONED;
    }

    public Long getFigureId() {
        return figureId;
    }

    public FigureCategory getCategory() {
        return category;
    }

    public void setCategory(FigureCategory category) {
        this.category = category;
        this.lastUpdatedOn = LocalDateTime.now();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.lastUpdatedOn = LocalDateTime.now();
    }

    public boolean isExclusive() {
        return isExclusive;
    }

    public void setExclusive(boolean exclusive) {
        isExclusive = exclusive;
        this.lastUpdatedOn = LocalDateTime.now();
    }

    public FigureStatus getStatus() {
        return status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Figure figure = (Figure) o;
        return figureId != null && Objects.equals(figureId, figure.figureId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(figureId); // Alterado para usar figureId para consistência
    }

    @Override
    public boolean sameAs(Object other) {
        if (!(other instanceof Figure)) {
            return false;
        }
        final Figure that = (Figure) other;
        return Objects.equals(this.figureId, that.figureId);
    }

    @Override
    public Long identity() {
        return figureId;
    }

    @Override
    public String toString() {
        return "Figure{" +
                "figureId=" + figureId +
                ", category=" + (category != null ? category.identity() : "null") +
                ", description='" + description + '\'' +
                ", isExclusive=" + isExclusive +
                ", status=" + status +
                ", requiredDroneTypes=" + requiredDroneTypes.size() +
                '}';
    }

    public FigureDTO toDTO() {
        return new FigureDTO(
                figureId,
                category,
                status,
                description,
                isExclusive,
                createdOn,
                lastUpdatedOn
        );
    }
}