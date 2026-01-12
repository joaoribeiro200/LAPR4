package com.shodrone.dronemanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;

/**
 * Value Object que representa um step no perfil de tolerância ao vento:
 * até certa velocidade de vento (m/s), qual a tolerância (m) de desvio.
 */
@Embeddable
public class WindToleranceStep implements ValueObject, Comparable<WindToleranceStep> {

    @Column(name = "maxWindSpeed", nullable = false)
    private Double maxWindSpeed;

    @Column(name = "toleranceMeters", nullable = false)
    private Double toleranceMeters;

    protected WindToleranceStep() {
        // para JPA
    }

    WindToleranceStep(final Double maxWindSpeed, final Double toleranceMeters) {
        Preconditions.ensure( maxWindSpeed >= 0, "Velocidade máxima do vento não pode ser negativa");
        Preconditions.ensure(toleranceMeters >= 0, "Tolerância em metros não pode ser negativa");
        this.maxWindSpeed = maxWindSpeed;
        this.toleranceMeters = toleranceMeters;
    }

    /**
     * Cria um novo step de tolerância ao vento.
     *
     * @param maxWindSpeed    velocidade máxima do vento (m/s), ≥ 0
     * @param toleranceMeters tolerância em metros de desvio, ≥ 0
     * @return instância de WindToleranceStep
     */
    public static WindToleranceStep valueOf(final Double maxWindSpeed, final Double toleranceMeters) {
        return new WindToleranceStep(maxWindSpeed, toleranceMeters);
    }

    /**
     * @return velocidade máxima do vento (m/s) para este step
     */
    public Double maxWindSpeed() {
        return maxWindSpeed;
    }

    /**
     * @return tolerância em metros de desvio até esta velocidade de vento
     */
    public Double toleranceMeters() {
        return toleranceMeters;
    }

    @Override
    public int compareTo(final WindToleranceStep other) {
        return Double.compare(this.maxWindSpeed, other.maxWindSpeed);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (!(o instanceof WindToleranceStep)) return false;
        final WindToleranceStep that = (WindToleranceStep) o;
        return Double.compare(maxWindSpeed, that.maxWindSpeed) == 0
                && Double.compare(toleranceMeters, that.toleranceMeters) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(maxWindSpeed, toleranceMeters);
    }

    @Override
    public String toString() {
        return "WindToleranceStep{" +
                "maxWindSpeed=" + maxWindSpeed +
                ", toleranceMeters=" + toleranceMeters +
                '}';
    }
}