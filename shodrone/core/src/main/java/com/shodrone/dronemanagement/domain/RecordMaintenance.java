package com.shodrone.dronemanagement.domain;

import com.shodrone.dronemanagement.dto.RecordMaintenanceDTO;
import com.shodrone.dronemanagement.dto.UsageLogDTO;
import eapli.framework.domain.model.DomainEntity;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.representations.RepresentationBuilder;
import eapli.framework.representations.Representationable;
import eapli.framework.representations.dto.DTOable;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
public class RecordMaintenance implements DomainEntity<Long>, DTOable<RecordMaintenanceDTO>, Representationable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private Long maintenanceTypeId;

    @Column(nullable = false)
    private int actualSessionTimeMinutes;

    @Column(nullable = false)
    private LocalDateTime recordedAt;

    @Lob
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "drone_id", nullable = false)
    private Drone drone;

    @ManyToOne
    private SystemUser user;

    protected RecordMaintenance(){
        // JPA
    }

    public RecordMaintenance (final Drone drone, final int actualSessionTimeMinutes,
                              final String description, final SystemUser user, final Long maintenanceTypeId){
        this(drone, actualSessionTimeMinutes, description, user, maintenanceTypeId, LocalDateTime.now());
    }

    public RecordMaintenance (final Drone drone, final int actualSessionTimeMinutes,
                              final String description, final SystemUser user, final Long maintenanceTypeId, final LocalDateTime recordedAt){
        Preconditions.noneNull(drone, "Drone cannot be null for a maintenance record.");
        Preconditions.noneNull(user, "User cannot be null for a maintenance record.");
        Preconditions.noneNull(maintenanceTypeId, "Maintenance Type cannot be null for a maintenance record.");
        this.drone = drone;
        this.maintenanceTypeId = maintenanceTypeId;
        this.actualSessionTimeMinutes = actualSessionTimeMinutes;
        this.recordedAt = recordedAt;
        this.description = description;
        this.user = user;
    }

    @Override
    public Long identity() {
        return id;
    }

    @Override
    public boolean sameAs(Object other) {
        if (!(other instanceof RecordMaintenance)) {
            return false;
        }
        final RecordMaintenance that = (RecordMaintenance) other;
        if (this.id != null && that.id != null) {
            return this.id.equals(that.id);
        }
        return Objects.equals(this.id, that.id) &&
                Objects.equals(this.maintenanceTypeId, that.maintenanceTypeId) &&
                this.actualSessionTimeMinutes == that.actualSessionTimeMinutes &&
                Objects.equals(this.recordedAt, that.recordedAt) &&
                Objects.equals(this.description, that.description) &&
                Objects.equals(this.user, that.user) &&
                Objects.equals(this.drone, that.drone);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, actualSessionTimeMinutes, recordedAt, description, drone);
    }

    public int actualSessionTimeMinutes() {
        return actualSessionTimeMinutes;
    }

    public LocalDateTime recordedAt() {
        return recordedAt;
    }

    public String description() {
        return description;
    }

    public Drone drone(){
        return drone;
    }

    public SystemUser user(){
        return user;
    }

    public Long maintenanceTypeId(){
        return maintenanceTypeId;
    }

    @Override
    public String toString() {
        return "RecordMaintenance{" +
                "id=" + id +
                ", maintenanceTypeId=" + maintenanceTypeId +
                ", actualSessionTimeMinutes=" + actualSessionTimeMinutes +
                ", recordedAt=" + recordedAt +
                ", description='" + description + '\'' +
                ", drone=" + drone +
                ", user=" + user +
                '}';
    }

    @Override
    public RecordMaintenanceDTO toDTO() {
        return new RecordMaintenanceDTO(
                id,
                drone.identity(),
                maintenanceTypeId,
                actualSessionTimeMinutes,
                recordedAt,
                description,
                user.identity().toString()
        );
    }

    @Override
    public <R> R buildRepresentation(final RepresentationBuilder<R> builder) {
        return builder
                .startObject("UsageLog")
                .withProperty("id", id)
                .withProperty("droneId", String.valueOf(drone.identity()))
                .withProperty("maintenanceTypeId", maintenanceTypeId)
                .withProperty("actualSessionTimeMinutes", actualSessionTimeMinutes)
                .withProperty("recordedAt", String.valueOf(recordedAt))
                .withProperty("description", description)
                .withProperty("username", String.valueOf(user.identity()))
                .endObject()
                .build();
    }
}