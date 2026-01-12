package com.shodrone.persistence.impl.jpa;

import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import com.shodrone.customermanagement.repositories.CustomerRepository;
import jakarta.persistence.TypedQuery;

import java.util.Optional;

public class JpaCustomerRepository
        extends JpaRepositoryBase<Customer, VATNumber, VATNumber>
        implements CustomerRepository {

    public JpaCustomerRepository() {
        super("vatNumber");
    }

    @Override
    public Optional<Customer> findById(VATNumber vatNumber) {
        return Optional.ofNullable(entityManager().find(Customer.class, vatNumber));
    }

    @Override
    public Iterable<Customer> findAll() {
        TypedQuery<Customer> query = entityManager().createQuery(
                "SELECT c FROM Customer c", Customer.class
        );
        return query.getResultList();
    }

    @Override
    public Iterable<Customer> findAllActive() {
        TypedQuery<Customer> query = entityManager().createQuery(
                "SELECT c FROM Customer c WHERE c.status = 'ACTIVE'", Customer.class
        );
        return query.getResultList();
    }

    @Override
    public Optional<Customer> findByName(String name) {
        TypedQuery<Customer> query = entityManager().createQuery(
                "SELECT c FROM Customer c WHERE c.customerName = :name", Customer.class
        );
        query.setParameter("name", name);
        return query.getResultStream().findFirst();
    }
}