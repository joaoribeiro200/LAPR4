package com.shodrone.customermanagement.domain.valueobjects;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.strings.util.StringPredicates;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

/**
 * A {@link ValueObject} representing a phone number.
 * <p>
 * This value object encapsulates a customer's or representative's phone number,
 * ensuring it is not null or empty. Additional format validation should be added
 * depending on domain rules (e.g., country code, digit count).
 * </p>
 * <p>
 * This class is {@link Embeddable} for use within JPA entities.
 * </p>
 *
 * @author Original authors,
 *         Adapted for Shodrone by Rodrigo Faria
 */
@Embeddable
public class PhoneNumber implements ValueObject, Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Internal representation of the phone number.
     */
    private String phoneNumber;

    /**
     * Constructs a {@code PhoneNumber} instance with the given string value.
     *
     * @param phoneNumber the phone number string (must not be null or empty)
     * @throws IllegalArgumentException if the input is null or empty
     */
    public PhoneNumber(final String phoneNumber) {
        if (StringPredicates.isNullOrEmpty(phoneNumber)) {
            throw new IllegalArgumentException("Phone Number cannot be null or empty.");
        }
        if (!phoneNumber.matches("^\\+?[0-9\\s\\-]{9,15}$")) {
            throw new IllegalArgumentException("Invalid phone number format. Expected digits with optional +, spaces or hyphens.");
        }
        this.phoneNumber = phoneNumber;
    }

    /**
     * Protected no-argument constructor for ORM (JPA/Hibernate).
     */
    protected PhoneNumber() {
        // for ORM
    }

    /**
     * Static factory method for creating a new {@code PhoneNumber}.
     *
     * @param phoneNumber the string value of the phone number
     * @return a new {@code PhoneNumber} instance
     */
    public static PhoneNumber valueOf(final String phoneNumber) {
        return new PhoneNumber(phoneNumber);
    }

    /**
     * Returns the phone number as a string.
     *
     * @return the phone number string
     */
    @Override
    public String toString() {
        return this.phoneNumber;
    }

    /**
     * Compares this phone number with another for equality.
     *
     * @param o the other object
     * @return true if both are {@code PhoneNumber} instances and have the same value
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PhoneNumber that = (PhoneNumber) o;
        return Objects.equals(phoneNumber, that.phoneNumber);
    }

    /**
     * Computes the hash code based on the phone number string.
     *
     * @return hash code of the phone number
     */
    @Override
    public int hashCode() {
        return Objects.hash(phoneNumber);
    }
}
