/*
 * Copyright (c) 2013-2024 the original author or authors.
 *
 * MIT License
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package com.shodrone.customermanagement.domain;

import com.shodrone.customermanagement.DTO.CustomerRepresentativeDTO;
import com.shodrone.customermanagement.domain.enums.RepresentativeStatus;
import com.shodrone.customermanagement.domain.valueobjects.Email;
import com.shodrone.customermanagement.domain.valueobjects.PhoneNumber;
import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.domain.model.DomainEntities;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.representations.RepresentationBuilder;
import eapli.framework.representations.Representationable;
import eapli.framework.representations.dto.DTOable;
import jakarta.persistence.*;

@Entity
@Table(name = "REPRESENTATIVE")
public class CustomerRepresentative implements AggregateRoot<Long>, DTOable<CustomerRepresentativeDTO>, Representationable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String name;

    @Embedded
    @AttributeOverride(name = "address", column = @Column(name = "email", unique = true))
    private Email email;

    @Embedded
    private PhoneNumber phoneNumber;

    private String position;

    @Enumerated(EnumType.STRING)
    private RepresentativeStatus status;

    @OneToOne()
    private SystemUser systemUser;


    @ManyToOne
    @JoinColumn(name = "customer_vat")
    private Customer customer;

    public CustomerRepresentative(final SystemUser systemUser, final String name, final Email email, PhoneNumber phoneNumber, final String position, final RepresentativeStatus status) {
        if (name == null || email == null || position == null || systemUser == null) {
            throw new IllegalArgumentException("All representative attributes must be provided");
        }

        this.systemUser = systemUser;
        this.name = name.trim();
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.position = position.trim();
        this.status = RepresentativeStatus.ACTIVE;
    }

    protected CustomerRepresentative() {
        // for ORM only
    }

    public SystemUser user() {
        return this.systemUser;
    }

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

    @Override
    public Long identity() {
        return this.id;
    }

    public String name() {
        return this.name;
    }

    public Email email() {
        return this.email;
    }

    public PhoneNumber phoneNumber() {
        return this.phoneNumber;
    }

    public String position() {
        return this.position;
    }

    public RepresentativeStatus status() {
        return this.status;
    }

    public void updateEmail(Email newEmail) {
        this.email = newEmail;
    }
    public void updatePhoneNumber(PhoneNumber newPhoneNumber) {
        this.phoneNumber = newPhoneNumber;
    }

    public Customer customer() {
        return customer;
    }

    public SystemUser systemUser(){
        return systemUser;
    }

    // --- Setters (Protected/Package-private for domain use) ---
    /**
     * Sets the parent Customer for this representative link.
     * Used by the Customer aggregate to manage the relationship.
     * @param customer The parent Customer.
     */
    protected void setCustomer(final Customer customer) {
        this.customer = customer;
    }

    public void assignToCustomer(Customer customer) {
        this.customer = customer;
    }

    // --- Business Methods ---
    public void disable() {
        this.status = RepresentativeStatus.DISABLED;
    }

    public void activate() {
        this.status = RepresentativeStatus.ACTIVE;
    }


    @Override
    public CustomerRepresentativeDTO toDTO() {
        return new CustomerRepresentativeDTO(
                id, // Long
                name, // String
                email != null ? email.toString() : null, // String
                phoneNumber != null ? phoneNumber.toString() : null, // String
                position, // String
                status != null ? status.name() : null, // String
                systemUser != null ? systemUser.identity().toString() : null // String
        );
    }


    @Override
    public String toString() {
        return "CustomerRepresentative{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email=" + email +
                ", phoneNumber=" + phoneNumber +
                ", position='" + position + '\'' +
                ", status=" + status +
                ", systemUser=" + systemUser +
                ", customer=" + customer +
                '}';
    }



    @Override
    public <R> R buildRepresentation(final RepresentationBuilder<R> builder) {
        return builder.startObject("Customer Representative")
                .withProperty("id", id != null ? id.toString() : null)
                .withProperty("name", name != null ? name : null)
                .withProperty("email", name != null ? email.toString() : null)
                .withProperty("status", status != null ? status.name() : null)
                .withProperty("position", status != null ? position : null)
                .withProperty("phone number", phoneNumber != null ? phoneNumber.toString() : null)
                .endObject().build();
    }

}