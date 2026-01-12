package com.shodrone.customermanagement.domain;

/*
 * Copyright (c) 2013-2024 the original author or authors.
 *
 * MIT License
 */

import com.shodrone.customermanagement.domain.enums.CustomerStatus;
import com.shodrone.customermanagement.domain.valueobjects.Address;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import eapli.framework.domain.model.DomainFactory;

/**
 * Builder for creating Customer instances following the Domain Factory pattern.
 * Acts as a GoF Builder for the Customer Aggregate Root.
 * Resides in the domain layer to access the entity's protected constructor.
 */
public class CustomerBuilder implements DomainFactory<Customer> {

    private VATNumber vatNumber;
    private String customerName;
    private Address address;
    private CustomerStatus status = CustomerStatus.CREATED;

    /**
     * Sets the VAT Number using the Value Object.
     * @param vatNumber The VATNumber Value Object.
     * @return The builder instance.
     */
    public CustomerBuilder withVATNumber(final VATNumber vatNumber) {
        this.vatNumber = vatNumber;
        return this;
    }

    /**
     * Sets the Customer Name using the Value Object.
     * @param customerName The CustomerName Value Object.
     * @return The builder instance.
     */
    public CustomerBuilder withCustomerName(final String customerName) {
        this.customerName = customerName;
        return this;
    }


    /**
     * Sets the Address using the Value Object.
     * @param address The Address Value Object.
     * @return The builder instance.
     */
    public CustomerBuilder withAddress(final Address address) {
        this.address = address;
        return this;
    }

    /**
     * Sets the Address using a String, creating the Value Object internally.
     * @param address The address as a String.
     * @return The builder instance.
     */
    public CustomerBuilder withAddress(final String address) {
        this.address = Address.valueOf(address);
        return this;
    }

    /**
     * Sets the Customer Status.
     * @param status The CustomerStatus enum.
     * @return The builder instance.
     */
    public CustomerBuilder withStatus(final CustomerStatus status) {
        this.status = status;
        return this;
    }

    /**
     * Builds the Customer Aggregate Root instance.
     * @return The newly created Customer.
     * @throws IllegalStateException if required parts are missing.
     */
    @Override
    public Customer build() {
        if (vatNumber == null || customerName == null || address == null || status == null) {
            throw new IllegalStateException("Cannot build Customer: VAT Number, Name, Address, and Status are required.");
        }
        return new Customer(this.vatNumber, this.customerName, this.address, this.status);
    }
}
