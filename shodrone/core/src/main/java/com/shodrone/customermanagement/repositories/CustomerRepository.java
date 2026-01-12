
package com.shodrone.customermanagement.repositories;

import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import eapli.framework.domain.repositories.DomainRepository;

import java.util.Optional;

/**
 * Repository for Customers.
 * Extends DomainRepository for standard CRUD operations on the Customer Aggregate Root.
 * Identity is VATNumber.
 */
public interface CustomerRepository
        extends DomainRepository<VATNumber, Customer>
{

    /**
     * Returns the customer with the given VAT number.
     * This is the same as ofIdentity, but can be useful for clarity or if identity type was different.
     * @param number The VAT number to search for.
     * @return The customer with the given VAT number, or empty if not found.
     */
    default Optional<Customer> findByVATNumber(final VATNumber number) {
        return ofIdentity(number);
    }
    /**
     * Finds a Customer by its name.
     * @param name The name of the customer.
     * @return An Optional containing the Customer if found, empty otherwise.
     */
    Optional<Customer> findByName(String name);

    /**
     * Returns all active customers.
     * @return Iterable of active customers.
     */
    Iterable<Customer> findAllActive();
    /**
     * Returns all customers.
     * @return Iterable of all customers.
     */
    Iterable<Customer> findAll();
    /**
     * Finds a Customer by its VAT number.
     * @param vatNumber The VAT number of the customer.
     * @return An Optional containing the Customer if found, empty otherwise.
     */
    Optional<Customer> findById(VATNumber vatNumber);
    /**
     * Finds a Customer by its VAT number.
     * @param vatNumber The VAT number of the customer.
     * @return An Optional containing the Customer if found, empty otherwise.
     */
    @Override
    default Optional<Customer> ofIdentity(final VATNumber vatNumber) {
        return findById(vatNumber);
    }
    /**
     * Default method to check if a Customer exists by its VAT number.
     * @param vatNumber The VAT number to check.
     * @return true if the customer exists, false otherwise.
     */
    default boolean existsByVATNumber(final VATNumber vatNumber) {
        return findById(vatNumber).isPresent();
    }

}