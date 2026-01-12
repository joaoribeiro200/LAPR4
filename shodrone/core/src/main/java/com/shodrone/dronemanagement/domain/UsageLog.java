package com.shodrone.dronemanagement.domain;

import com.shodrone.customermanagement.DTO.CustomerRepresentativeDTO;
import com.shodrone.dronemanagement.dto.DroneDTO;
import com.shodrone.dronemanagement.dto.UsageLogDTO;
import eapli.framework.domain.model.DomainEntity;
import eapli.framework.representations.RepresentationBuilder;
import eapli.framework.representations.Representationable;
import eapli.framework.representations.dto.DTOable;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
public class UsageLog implements DomainEntity<Long>, DTOable<UsageLogDTO>, Representationable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int sessionUsageTimeMinutes;

    @Column(nullable = false)
    private LocalDateTime recordedAt;

    @Lob
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "drone_id", nullable = false)
    private Drone drone;

    protected UsageLog() {
        // JPA
    }

    public UsageLog(final Drone drone, final int sessionUsageTimeMinutes, final String description) {
        this(drone, sessionUsageTimeMinutes, description, LocalDateTime.now());
    }

    public UsageLog(final Drone drone, final int sessionUsageTimeMinutes, final String description, final LocalDateTime recordedAt) {
        Preconditions.ensure(drone != null, "Drone cannot be null for a usage log.");
        Preconditions.ensure(sessionUsageTimeMinutes > 0, "Session usage time must be positive.");
        this.drone = drone;
        this.sessionUsageTimeMinutes = sessionUsageTimeMinutes;
        this.recordedAt = recordedAt;
        this.description = description;
    }

    @Override
    public Long identity() {
        return id;
    }

    @Override
    public boolean sameAs(Object other) {
        if (!(other instanceof UsageLog)) {
            return false;
        }
        final UsageLog that = (UsageLog) other;
        if (this.id != null && that.id != null) {
            return this.id.equals(that.id);
        }
        return Objects.equals(this.id, that.id) &&
                this.sessionUsageTimeMinutes == that.sessionUsageTimeMinutes &&
                Objects.equals(this.recordedAt, that.recordedAt) &&
                Objects.equals(this.description, that.description) &&
                Objects.equals(this.drone, that.drone);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, sessionUsageTimeMinutes, recordedAt, description, drone);
    }

    public int sessionUsageTimeMinutes() {
        return sessionUsageTimeMinutes;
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

    @Override
    public String toString() {
        return "UsageLog{" +
                "id=" + id +
                ", sessionUsageTimeMinutes=" + sessionUsageTimeMinutes +
                ", recordedAt=" + recordedAt +
                ", description='" + description + '\'' +
                ", drone=" + drone +
                '}';
    }

    @Override
    public UsageLogDTO toDTO() {
        return new UsageLogDTO(
                id,
                drone.identity(),
                recordedAt,
                sessionUsageTimeMinutes,
                description
        );
    }

    @Override
    public <R> R buildRepresentation(final RepresentationBuilder<R> builder) {
        return builder
                .startObject("UsageLog")
                .withProperty("id", id)
                .withProperty("droneId", String.valueOf(drone.identity()))
                .withProperty("recordedAt", String.valueOf(recordedAt))
                .withProperty("sessionUsageTimeMinutes", sessionUsageTimeMinutes)
                .withProperty("description", description)
                .endObject()
                .build();
    }
}