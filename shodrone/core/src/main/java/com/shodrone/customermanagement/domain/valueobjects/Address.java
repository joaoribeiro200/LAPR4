package com.shodrone.customermanagement.domain.valueobjects;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.strings.util.StringPredicates;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

/**
 * A value object that encapsulates a simple customer address.
 * <p>
 * This is a basic implementation using a single string field, but can be
 * extended in the future to include street, city, zip code, etc., as separate components.
 * <p>
 * The class is immutable and fulfills the requirements of a DDD Value Object.
 */
@Embeddable
public class Address implements ValueObject, Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * The actual address as a string.
     */
    private String address;

    /**
     * Constructs a new Address with the given string.
     *
     * @param address the address string; must not be null or empty
     * @throws IllegalArgumentException if address is null or empty
     */
    protected Address(final String address) {
        if (StringPredicates.isNullOrEmpty(address)) {
            throw new IllegalArgumentException("Address cannot be null or empty.");
        }
        this.address = address;
    }

    /**
     * Protected no-arg constructor for ORM (JPA/Hibernate) usage.
     */
    protected Address() {
        // for ORM
    }

    /**
     * Factory method to create an Address from a string.
     *
     * @param address the address string
     * @return a new {@code Address} instance
     * @throws IllegalArgumentException if the input is null or empty
     */
    public static Address valueOf(final String address) {
        return new Address(address);
    }

    /**
     * Returns the string representation of this address.
     *
     * @return the address as a string
     */
    @Override
    public String toString() {
        return this.address;
    }

    /**
     * Checks equality based on the internal address string.
     *
     * @param o the object to compare
     * @return true if the same address string; false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Address address1 = (Address) o;
        return Objects.equals(address, address1.address);
    }

    /**
     * Returns the hash code based on the internal address string.
     *
     * @return hash code of the address
     */
    @Override
    public int hashCode() {
        return Objects.hash(address);
    }
}
