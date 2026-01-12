package com.shodrone.customermanagement.domain.valueobjects;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.strings.util.StringPredicates;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Access;
import jakarta.persistence.AccessType;

import java.io.Serializable;
import java.util.Objects;

/**
 * Value Object for a European VAT (Value Added Tax) Number.
 * <p>
 * This class represents the unique identity of a {@code Customer} and serves as
 * its primary key in the domain. It is immutable and validated upon creation.
 * </p>
 * <p>
 * It is marked as {@link Embeddable} for use as a composite identifier within
 * JPA/Hibernate entity mappings.
 * </p>
 * <p>
 * The VAT number should be unique and follow the general European VAT format,
 * although this implementation currently only checks for non-null/non-empty values.
 * Further format validation may be added.
 * </p>
 *
 * @author Original authors,
 *         Adapted for Shodrone by Rodrigo Faria
 */
@Embeddable
@Access(AccessType.FIELD)
public final class VATNumber implements ValueObject, Serializable, Comparable<VATNumber> {

    private static final long serialVersionUID = 1L;

    /**
     * The actual VAT number string value.
     * Must be unique and not null in the database.
     */
    @Column(nullable = false) // <-- sem unique!
    private String vatNumber;

    /**
     * Protected no-argument constructor for ORM (JPA/Hibernate).
     */
    private VATNumber() {
        // Required by JPA
    }

    /**
     * Private constructor used internally by the factory method.
     *
     * @param vatNumber the validated VAT number string
     */
    private VATNumber(final String vatNumber) {
        this.vatNumber = vatNumber;
    }

    /**
     * Factory method to create a new {@code VATNumber} with basic validation.
     *
     * @param vatNumber the VAT number string
     * @return a new {@code VATNumber} instance
     * @throws IllegalArgumentException if the input is null or empty
     */
    public static VATNumber valueOf(final String vatNumber) {
        if (StringPredicates.isNullOrEmpty(vatNumber)) {
            throw new IllegalArgumentException("VAT Number cannot be null or empty.");
        }
        // TODO: Add specific format validation (e.g., regex) for European VAT if needed.
        return new VATNumber(vatNumber);
    }

    /**
     * Returns the raw VAT number string.
     *
     * @return the VAT number as a string
     */
    public String vatNumber() {
        return this.vatNumber;
    }

    /**
     * Returns the string representation of the VAT number.
     *
     * @return the VAT number string
     */
    @Override
    public String toString() {
        return this.vatNumber;
    }

    /**
     * Compares this VATNumber to another for equality.
     *
     * @param o the other object
     * @return true if both represent the same VAT number string
     */
    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (!(o instanceof VATNumber)) return false;
        final VATNumber that = (VATNumber) o;
        return Objects.equals(vatNumber, that.vatNumber);
    }

    /**
     * Computes the hash code for this VAT number.
     *
     * @return the hash code based on the VAT string
     */
    @Override
    public int hashCode() {
        return Objects.hash(vatNumber);
    }

    /**
     * Compares this VAT number to another for sorting.
     *
     * @param other another VATNumber
     * @return the result of lexicographical comparison
     */
    @Override
    public int compareTo(final VATNumber other) {
        return this.vatNumber.compareTo(other.vatNumber);
    }
}
