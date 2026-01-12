package com.shodrone.persistence.impl.inmemory;

import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import com.shodrone.customermanagement.repositories.CustomerRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryCustomerRepository implements CustomerRepository {

    private final Map<VATNumber, Customer> customers = new ConcurrentHashMap<>();

    @Override
    public Customer save(Customer customer) {
        if (customer == null || customer.identity() == null) {
            throw new IllegalArgumentException("Cannot save null customer or customer without identity.");
        }
        customers.put(customer.identity(), customer);
        return customer;
    }

    @Override
    public Optional<Customer> ofIdentity(VATNumber id) {
        if (id == null) return Optional.empty();
        return Optional.ofNullable(customers.get(id));
    }

    @Override
    public Iterable<Customer> findAll() {
        return Collections.unmodifiableCollection(customers.values());
    }

    @Override
    public Optional<Customer> findById(VATNumber vatNumber) {
        return Optional.empty();
    }

    @Override
    public void delete(Customer entity) {
        if (entity != null) {
            customers.remove(entity.identity());
        }
    }

    @Override
    public void deleteOfIdentity(VATNumber entityId) {
        if (entityId != null) {
            customers.remove(entityId);
        }
    }

    @Override
    public long count() {
        return customers.size();
    }

    @Override
    public boolean containsOfIdentity(VATNumber id) {
        return customers.containsKey(id);
    }

    @Override
    public boolean contains(Customer entity) {
        if (entity == null) return false;
        return customers.containsValue(entity);
    }

    @Override
    public Optional<Customer> findByVATNumber(VATNumber number) {
        return ofIdentity(number); // already overridden in interface, but keeping for clarity
    }

    @Override
    public Optional<Customer> findByName(String name) {
        return Optional.empty();
    }

    @Override
    public Iterable<Customer> findAllActive() {
        return null;
    }

    // Optional: For test/debug purposes
    public void clear() {
        customers.clear();
    }
}

