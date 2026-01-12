package com.shodrone.dronemanagement.domain;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;

import java.util.Objects;

public class SerialNumber implements ValueObject, Comparable<SerialNumber> {
    private String serialNumber;

    protected SerialNumber() {
        // JPA
    }

    private SerialNumber(final String serialNumber) {
        Preconditions.nonEmpty(serialNumber, "Serial number cannot be empty");
        Preconditions.noneNull(serialNumber, "Serial number cannot be null");
        this.serialNumber = serialNumber;
    }

    public static SerialNumber valueOf(final String serialNumber) {
        return new SerialNumber(serialNumber);
    }

    public String serialNumber() {
        return this.serialNumber;
    }

    @Override
    public int compareTo(final SerialNumber other) {
        return this.serialNumber.compareTo(other.serialNumber);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (!(o instanceof SerialNumber)) return false;
        SerialNumber that = (SerialNumber) o;
        return Objects.equals(serialNumber, that.serialNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(serialNumber);
    }

    @Override
    public String toString() {
        return serialNumber;
    }
}
