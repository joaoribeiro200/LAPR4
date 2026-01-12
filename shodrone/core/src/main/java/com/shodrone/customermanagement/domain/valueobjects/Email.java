package com.shodrone.customermanagement.domain.valueobjects;

import eapli.framework.general.domain.model.EmailAddress;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * A value object that encapsulates an email address.
 * <p>
 * This class extends {@link EmailAddress} from the eapli framework to leverage built-in validation
 * and domain behavior. It is marked as {@link Embeddable} for use within JPA entities.
 * </p>
 * <p>
 * The email address is stored as a string in the database and must follow standard email formatting rules.
 * </p>
 *
 * <p>Note: Validation is delegated to the {@link EmailAddress} superclass.</p>
 *
 * @see EmailAddress
 */
@Embeddable
public class Email extends EmailAddress {

    /**
     * The string representation of the email address.
     * Mapped to a database column named "email".
     */
    @Column(name = "email")
    private String address;

    /**
     * Protected no-arg constructor for JPA.
     * Initializes the object with a placeholder invalid email.
     */
    protected Email() {
        super("invalid@example.com"); // default required for ORM
    }

    /**
     * Constructs a new {@code Email} value object with the given email string.
     * <p>
     * The provided value is validated using the {@link EmailAddress} superclass.
     * </p>
     *
     * @param value the email address string; must be a valid email format
     * @throws IllegalArgumentException if the email format is invalid
     */
    public Email(final String value) {
        super(EmailAddress.valueOf(value).toString()); // valida e depois passa para super
        this.address = value;
    }


    /**
     * Returns the string representation of the email address.
     *
     * @return the email as a string
     */
    @Override
    public String toString() {
        return address;
    }
}
