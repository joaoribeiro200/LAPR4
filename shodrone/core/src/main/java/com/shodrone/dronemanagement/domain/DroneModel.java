package com.shodrone.dronemanagement.domain;

import java.util.*;

import com.shodrone.dronemanagement.dto.DroneModelDTO;
import com.shodrone.dronemanagement.dto.WindToleranceStepDTO;
import eapli.framework.general.domain.model.Designation;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.domain.model.DomainEntities;
import eapli.framework.representations.RepresentationBuilder;
import eapli.framework.representations.Representationable;
import eapli.framework.representations.dto.DTOable;

import java.util.stream.Collectors;


@Entity
public class DroneModel
        implements AggregateRoot<Long>,
        DTOable<DroneModelDTO>,
        Representationable {

    private static final long serialVersionUID = 1L;

    @JsonProperty
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;


    @JsonProperty
    @Column(nullable = false, unique = true)
    private String modelName;

    @JsonProperty
    private String manufacturer;

    @JsonProperty
    @ElementCollection(fetch = FetchType.EAGER)
    private Set<ProgrammingLanguage> supportedProgrammingLanguages = new HashSet<>();

    @JsonProperty
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "DRONE_MODEL_WIND_TOLERANCE"
            , joinColumns = @JoinColumn(name = "drone_model_id")
    )
    @MapKeyColumn(name = "maxWindSpeed")
    @Column(name = "toleranceMeters")


    private Map<Double, Double> windToleranceProfile = new HashMap<>();

    @JsonProperty
    @Column(nullable = false)
    private int maintenanceThresholdMinutes;

    protected DroneModel() {
        // para JPA
    }

    public DroneModel(
            final String modelName,
            final String manufacturer,
            final int maintenanceThresholdMinutes) {
        this.modelName = modelName;
        this.manufacturer = manufacturer;
        this.maintenanceThresholdMinutes = maintenanceThresholdMinutes;
    }

    public String getModelName() {
        return modelName;
    }

    /**
     * Identity do agregado.
     */
    @Override
    public Long identity() {
        return id;
    }

    @Override
    public boolean sameAs(final Object other) {
        if (!(other instanceof DroneModel)) {
            return false;
        }
        final DroneModel that = (DroneModel) other;
        return DomainEntities.areEqual(this, that);
    }

    @Override
    public int hashCode() {
        return DomainEntities.hashCode(this);
    }

    @Override
    public boolean equals(final Object obj) {
        return DomainEntities.areEqual(this, obj);
    }

    public boolean addSupportedLanguage(final ProgrammingLanguage lang) {
        return this.supportedProgrammingLanguages.add(lang);
    }

    public Set<ProgrammingLanguage> supportedProgrammingLanguages() {
        return Set.copyOf(supportedProgrammingLanguages);
    }

    /**
     * Adds a wind tolerance step to the profile.
     *
     * @param step the wind tolerance step to add
     * @return true if the step was added, false if it already existed
     */
    public boolean addWindToleranceStep(final WindToleranceStep step) {
        // só adiciona se não existir a chave
        return windToleranceProfile.putIfAbsent(step.maxWindSpeed(), step.toleranceMeters()) == null;
    }


    /**
     * Returns the allowed tolerance for a given wind speed.
     *
     * @param windSpeed wind speed in meters per second
     * @return allowed deviation tolerance in meters
     * @throws IllegalStateException if the wind speed exceeds the highest configured step
     */
    public Double toleranceFor(final double windSpeed) {
        return windToleranceProfile.keySet().stream()
                .filter(max -> windSpeed <= max)
                .min(Double::compare)
                .map(key -> windToleranceProfile.get(key))
                .orElseThrow(() -> {
                    double maxConfigured = windToleranceProfile.keySet().stream()
                            .max(Double::compare)
                            .orElse(0.0);
                    return new IllegalStateException(
                            "Wind speed above " + maxConfigured + " m/s is not safe for flight"
                    );
                });
    }

    public int getMaintenanceThreshold() {
        return maintenanceThresholdMinutes;
    }

    @Override
    public DroneModelDTO toDTO() {
        final Set<String> langs = supportedProgrammingLanguages().stream()
                .map(ProgrammingLanguage::name)
                .collect(Collectors.toSet());

        final Map<Double, Double> windProfile = new HashMap<>(this.windToleranceProfile);


        return new DroneModelDTO(
                id,
                modelName,
                manufacturer != null ? manufacturer : null,
                langs,
                windProfile,
                maintenanceThresholdMinutes
        );

    }

    @Override
    public <R> R buildRepresentation(final RepresentationBuilder<R> builder) {
        final String languages = supportedProgrammingLanguages().stream()
                .map(ProgrammingLanguage::name)
                .sorted()
                .collect(Collectors.joining(", "));


        final String windProfile = windToleranceProfile.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> e.getKey() + " m/s → " + e.getValue() + " m")
                .collect(Collectors.joining("; "));


        return builder.startObject("DroneModel")
                .withProperty("id", id)
                .withProperty("modelName", modelName)
                .withProperty("manufacturer", manufacturer != null ? manufacturer : "")
                .withProperty("supportedLanguages", languages)
                .withProperty("windToleranceProfile", windProfile)
                .withProperty("maintenanceThresholdMinutes", maintenanceThresholdMinutes)
                .endObject()
                .build();
    }


    public Map<Double, Double> getWindToleranceProfile() {
        // retorna cópia para não expor o mapa interno
        return new HashMap<>(this.windToleranceProfile);
    }


}