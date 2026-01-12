package com.shodrone.customermanagement.domain;

import com.shodrone.customermanagement.domain.enums.CustomerStatus;
import com.shodrone.customermanagement.domain.enums.RepresentativeStatus;
import com.shodrone.customermanagement.domain.valueobjects.*;
import com.shodrone.customermanagement.domain.valueobjects.Email;
import com.shodrone.customermanagement.domain.valueobjects.PhoneNumber;
import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.domain.model.DomainEntities;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import jakarta.persistence.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Represents a Customer (enterprise or public entity).
 * <p>
 * This class is an Aggregate Root in the domain model. The unique identity
 * of this aggregate is the {@link VATNumber}. It manages the customer
 * attributes and its owned entities, specifically {@link CustomerRepresentative}.
 * </p>
 *
 * <p>Responsibilities include managing customer details and the lifecycle of
 * its representatives.</p>
 * @author Original authors,
 *         Adapted for Shodrone by Rodrigo Faria
 */
@Entity
@Table(name = "customers")
public class Customer implements AggregateRoot<VATNumber>, Serializable {

    private static final long serialVersionUID = 1L;

    @Version
    private Long version;

    @EmbeddedId
    private VATNumber vatNumber;

    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Embedded
    private Address address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CustomerStatus status;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "customer")
    private final List<CustomerRepresentative> representatives = new ArrayList<>();

    /**
     * Constructs a new Customer with the specified attributes.
     * <p>
     * This constructor enforces non-null constraints on all essential attributes.
     * </p>
     *
     * @param vatNumber    the unique VAT number identifying the customer; must not be null
     * @param customerName the customer's name; must not be null
     * @param address      the customer's address; must not be null
     * @param status       the current status of the customer; must not be null
     * @throws IllegalArgumentException if any argument is null
     */
    protected Customer(final VATNumber vatNumber, final String customerName,
                       final Address address, final CustomerStatus status) {
        if (vatNumber == null || customerName == null || address == null || status == null) {
            throw new IllegalArgumentException("Customer attributes cannot be null.");
        }
        this.vatNumber = vatNumber;
        this.customerName = customerName;
        this.address = address;
        this.status = status;
    }

    /**
     * Protected no-args constructor required by JPA for ORM.
     */
    protected Customer() {
        // for ORM
    }

    // --- Getters ---

    /**
     * Returns the VAT number which is the unique identity of this customer aggregate.
     *
     * @return the VATNumber identity
     */
    public VATNumber vatNumber() {
        return identity();
    }

    /**
     * Returns the customer's name.
     *
     * @return the customer name as a String
     */
    public String name() {
        return this.customerName;
    }

    /**
     * Returns the customer's address.
     *
     * @return the customer's {@link Address}
     */
    public Address address() {
        return this.address;
    }

    /**
     * Returns the current status of the customer.
     *
     * @return the {@link CustomerStatus} enum value
     */
    public CustomerStatus status() {
        return this.status;
    }

    /**
     * Returns an unmodifiable list of customer representatives linked to this customer.
     *
     * @return an unmodifiable {@link List} of {@link CustomerRepresentative}
     */
    public List<CustomerRepresentative> representatives() {
        return Collections.unmodifiableList(this.representatives);
    }

    /**
     * Creates and adds a new representative link to this customer.
     * <p>
     * Enforces that none of the parameters are null and that the same
     * {@link SystemUser} is not linked more than once to this customer.
     * </p>
     *
     * @param systemUser  the {@link SystemUser} associated with the representative; must not be null
     * @param name        the full name of the representative; must not be null
     * @param email       the email of the representative; must not be null
     * @param phoneNumber the phone number of the representative; must not be null
     * @param position    the position/job title of the representative; must not be null
     * @param status      the status of the representative link; must not be null
     * @return the newly created {@link CustomerRepresentative} entity linked to this customer
     * @throws IllegalArgumentException if any input is null or a duplicate link exists for the same {@link SystemUser}
     */
    public CustomerRepresentative addRepresentativeLink(final SystemUser systemUser,
                                                        final String name,
                                                        final Email email,
                                                        final PhoneNumber phoneNumber,
                                                        final String position,
                                                        final RepresentativeStatus status) {
        if (systemUser == null || name == null || email == null || phoneNumber == null || position == null || status == null) {
            throw new IllegalArgumentException("Representative link details cannot be null.");
        }
        if (this.representatives.stream().anyMatch(r -> r.user().equals(systemUser))) {
            throw new IllegalArgumentException("A representative with the same user is already linked to this customer.");
        }

        CustomerRepresentative newRepresentative = new CustomerRepresentative(
                systemUser,
                name,
                email,
                phoneNumber,
                position,
                status
        );

        newRepresentative.setCustomer(this);

        this.representatives.add(newRepresentative);

        return newRepresentative;
    }

    /**
     * Finds a representative link for this customer associated with the given {@link SystemUser}.
     *
     * @param user the {@link SystemUser} to search for; if null returns empty Optional
     * @return an {@link Optional} containing the {@link CustomerRepresentative} if found, or empty if not found
     */
    public Optional<CustomerRepresentative> findRepresentativeByUser(SystemUser user) {
        if (user == null) return Optional.empty();
        return this.representatives.stream()
                .filter(rep -> rep.user().equals(user))
                .findFirst();
    }

    /**
     * Finds all customer representatives for this customer filtered by their status.
     *
     * @param status the {@link RepresentativeStatus} to filter by; if null returns empty list
     * @return a list of {@link CustomerRepresentative} matching the status
     */
    public List<CustomerRepresentative> findRepresentativesByStatus(RepresentativeStatus status) {
        if (status == null) return Collections.emptyList();
        return this.representatives.stream()
                .filter(rep -> rep.status() == status)
                .collect(Collectors.toList());
    }

    /**
     * Disables the representative link associated with the specified {@link SystemUser}.
     *
     * @param user the {@link SystemUser} whose representative link is to be disabled
     * @return an {@link Optional} containing the updated {@link CustomerRepresentative} if found, or empty otherwise
     */
    public Optional<CustomerRepresentative> disableRepresentative(SystemUser user) {
        Optional<CustomerRepresentative> repOpt = findRepresentativeByUser(user);
        repOpt.ifPresent(CustomerRepresentative::disable);
        return repOpt;
    }

    // --- Aggregate Root interface methods ---

    @Override
    public boolean equals(final Object o) {
        return DomainEntities.areEqual(this, o);
    }

    @Override
    public int hashCode() {
        return DomainEntities.hashCode(this);
    }

    @Override
    public boolean sameAs(final Object other) {
        return DomainEntities.areEqual(this, other);
    }

    /**
     * Returns the unique identity (VATNumber) of this customer aggregate.
     *
     * @return the VATNumber identity
     */
    @Override
    public VATNumber identity() {
        return this.vatNumber;
    }
}
