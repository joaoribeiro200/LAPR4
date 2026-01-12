package com.shodrone.dronemanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Embeddable;
import java.util.Objects;

/**
 * Value Object que representa uma linguagem de programação suportada pelo DroneModel.
 */
@Embeddable
public class ProgrammingLanguage implements ValueObject, Comparable<ProgrammingLanguage> {

    private String languageName;

    protected ProgrammingLanguage() {
        // JPA
    }

    private ProgrammingLanguage(final String name) {
        Preconditions.nonEmpty(name, "Programming language cannot be empty");
        this.languageName = name;
    }

    public static ProgrammingLanguage valueOf(final String name) {
        return new ProgrammingLanguage(name);
    }

    public String name() {
        return this.languageName;
    }

    @Override
    public int compareTo(final ProgrammingLanguage other) {
        return this.languageName.compareTo(other.languageName);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (!(o instanceof ProgrammingLanguage)) return false;
        ProgrammingLanguage that = (ProgrammingLanguage) o;
        return Objects.equals(languageName, that.languageName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(languageName);
    }

    @Override
    public String toString() {
        return languageName;
    }
}