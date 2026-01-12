package com.shodrone.dronemanagement.domain;

import com.shodrone.dronemanagement.dto.DroneDTO;
import com.fasterxml.jackson.annotation.JsonProperty;
import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.domain.model.DomainEntities;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.representations.RepresentationBuilder;
import eapli.framework.representations.Representationable;
import eapli.framework.representations.dto.DTOable;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class Drone implements AggregateRoot<Long>, DTOable<DroneDTO>, Representationable {

    private static final long serialVersionUID = 1L;

    @JsonProperty
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonProperty
    @Column(nullable = false, unique = true)
    private SerialNumber serialNumber;

    @JsonProperty
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "droneModelId", nullable = false)
    private DroneModel model;

    @JsonProperty
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DroneStatus status;

    @JsonProperty
    @Column(nullable = false)
    private int currentUsageTime;

    @OneToMany(mappedBy = "drone", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private final List<RecordMaintenance> recordHistory = new ArrayList<>();

    @OneToMany(mappedBy = "drone", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private final List<UsageLog> usageLogs = new ArrayList<>();

    protected Drone() {
        // JPA
    }

    public Drone(final SerialNumber serialNumber, final DroneModel model) {
        if (model == null) {
            throw new IllegalArgumentException("DroneModel must not be null");
        }
        this.serialNumber = serialNumber;
        this.model = model;
        this.status = DroneStatus.ACTIVATED;  // default on creation
        this.currentUsageTime = 0;
    }

    @Override
    public Long identity() {
        return id;
    }

    @Override
    public boolean sameAs(final Object other) {
        if (!(other instanceof Drone)) {
            return false;
        }
        final Drone that = (Drone) other;
        return DomainEntities.areEqual(this, that);
    }

    @Override
    public int hashCode() {
        return DomainEntities.hashCode(this);
    }

    @Override
    public boolean equals(final Object obj) {
        return sameAs(obj);
    }

    public SerialNumber serialNumber() {
        return serialNumber;
    }

    public DroneModel model() {
        return model;
    }

    public DroneStatus status() {
        return status;
    }

    public int currentUsageTime() {
        return currentUsageTime;
    }

    public List<UsageLog> getUsageLogs() {
        return Collections.unmodifiableList(this.usageLogs);
    }
    public List<RecordMaintenance> getRecordHistory() {
        return Collections.unmodifiableList(this.recordHistory);
    }


    /**
     * Activate the drone.
     */
    public void activate() {
        this.status = DroneStatus.ACTIVATED;
    }

    /**
     * Deactivate the drone.
     */
    public void deactivate() {
        this.status = DroneStatus.DEACTIVATED;
    }

    /**
     * Set the drone into maintenance mode.
     */
    public void setToMaintenance() {
        this.status = DroneStatus.MAINTENANCE;
    }

    public UsageLog recordUsage(int minutesUsed, String logDescription) {
        return recordUsage(minutesUsed, logDescription, LocalDateTime.now());
    }

    public UsageLog recordUsage(int minutesUsed, String logDescription, LocalDateTime recordedAt) {
        if (minutesUsed <= 0) {
            throw new IllegalArgumentException("Usage time to record must be positive.");
        }
        if (this.status == DroneStatus.MAINTENANCE ||
                this.status == DroneStatus.NEEDS_MAINTENANCE) {
            throw new IllegalStateException("Cannot record usage for a drone that is " + this.status);
        }
        if (this.status == DroneStatus.DEACTIVATED) {
            throw new IllegalStateException("Cannot record usage for a deactivated drone. Activate it first.");
        }

        this.currentUsageTime += minutesUsed;

        UsageLog newLog = new UsageLog(this, minutesUsed, logDescription, recordedAt);
        this.usageLogs.add(newLog);

        if (this.model != null && this.model.getMaintenanceThreshold() > 0 &&
                this.currentUsageTime >= this.model.getMaintenanceThreshold()) {
            this.status = DroneStatus.NEEDS_MAINTENANCE;
        }
        return newLog;
    }

    public RecordMaintenance recordMaintenance(final Long maintenanceTypeId, final String description, final SystemUser user){
        return recordMaintenance(maintenanceTypeId, description, user, LocalDateTime.now());
    }

    public RecordMaintenance recordMaintenance(final Long maintenanceTypeId, final String description, final SystemUser user, final LocalDateTime recordedAt){
        RecordMaintenance newRecord = new RecordMaintenance(this, currentUsageTime, description, user, maintenanceTypeId, recordedAt);
        this.recordHistory.add(newRecord);

        return newRecord;
    }

    public void resetCurrentUsageTime() {
        this.currentUsageTime = 0;
    }

    @Override
    public DroneDTO toDTO() {
        return new DroneDTO(
                id,
                serialNumber.toString(),
                model.toDTO().getModelName(),
                status.name(),
                currentUsageTime
        );
    }

    @Override
    public <R> R buildRepresentation(final RepresentationBuilder<R> builder) {
        return builder
                .startObject("Drone")
                .withProperty("id", id)
                .withProperty("serialNumber", String.valueOf(serialNumber))
                .withProperty("modelName", model.toDTO().getModelName())
                .withProperty("status", status.name())
                .withProperty("currentUsageTimeMinutes", currentUsageTime)
                .endObject()
                .build();
    }
}