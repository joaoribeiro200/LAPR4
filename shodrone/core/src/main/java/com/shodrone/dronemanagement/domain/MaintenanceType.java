package com.shodrone.dronemanagement.domain;

import com.shodrone.dronemanagement.dto.MaintenanceTypeDTO;
import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.domain.model.DomainEntities;
import eapli.framework.representations.RepresentationBuilder;
import eapli.framework.representations.Representationable;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.*;

@Entity
public class MaintenanceType implements AggregateRoot<Long>, Representationable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Can be null if not persisted

    @Column(nullable = false, unique = true)
    private String name;

    @Column
    private String description;

    @Column(nullable = false)
    private Boolean resetsUsageTime;

    protected MaintenanceType() {
        // JPA
    }

    public MaintenanceType(String name, String description, Boolean resetsUsageTime) {
        Preconditions.nonNull(resetsUsageTime, "MaintenanceType resetsUsageTime cannot be null");
        Preconditions.nonNull(name, "MaintenanceType name cannot be null or empty");
        Preconditions.nonEmpty(name, "MaintenanceType name cannot be null or empty");
        this.name = name.trim(); // Trim the name
        this.description = description;
        this.resetsUsageTime = resetsUsageTime;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Boolean getResetsUsageTime() {
        return resetsUsageTime;
    }

    public void changeName(String newName) {
        Preconditions.nonNull(newName, "MaintenanceType new name cannot be null or empty");
        Preconditions.nonEmpty(newName, "MaintenanceType new name cannot be null or empty");
        this.name = newName.trim();
    }

    public void changeDescription(String newDescription) {
        this.description = newDescription;
    }

    public void changeResetsUsageTime(Boolean newResetsUsageTime) {
        Preconditions.nonNull(newResetsUsageTime, "MaintenanceType new resetsUsageTime cannot be null");
        this.resetsUsageTime = newResetsUsageTime;
    }


    @Override
    public Long identity() {
        return this.id;
    }

    @Override
    public boolean sameAs(final Object other) {
        if (!(other instanceof MaintenanceType)) {
            return false;
        }
        final MaintenanceType that = (MaintenanceType) other;
        return this.name.equalsIgnoreCase(that.name);
    }

    @Override
    public int hashCode() {
        return DomainEntities.hashCode(this);
    }

    @Override
    public boolean equals(final Object obj) {
        return DomainEntities.areEqual(this, obj);
    }

    @Override
    public <R> R buildRepresentation(RepresentationBuilder<R> builder) {
        return builder
                .startObject("MaintenanceType")
                .withProperty("id", this.id) // id can be null if not persisted
                .withProperty("name", this.name)
                .withProperty("description", this.description != null ? this.description : "") // Handle null description
                .withProperty("resetsUsageTime", this.resetsUsageTime)
                .endObject()
                .build();
    }

    public MaintenanceTypeDTO toDTO() {
        return new MaintenanceTypeDTO(
                this.id,
                this.name,
                this.description != null ? this.description : "", // Handle null description
                this.resetsUsageTime
        );
    }
}