package com.shodrone.persistence.impl.jpa;

import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.domain.valueobjects.Email;
import com.shodrone.customermanagement.repositories.CustomerRepresentativeRepository;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import jakarta.persistence.TypedQuery;

import java.util.Optional;

public class JpaCustomerRepresentativeRepository
        extends JpaRepositoryBase<CustomerRepresentative, Long, Long>
        implements CustomerRepresentativeRepository {

    public JpaCustomerRepresentativeRepository() {
        super("id");
    }

    @Override
    public Optional<CustomerRepresentative> findById(Long id) {
        return Optional.ofNullable(entityManager().find(CustomerRepresentative.class, id));
    }

    @Override
    public Optional<CustomerRepresentative> findByEmail(Email email) {
        TypedQuery<CustomerRepresentative> query = entityManager().createQuery(
                "SELECT c FROM CustomerRepresentative c WHERE c.email = :email",
                CustomerRepresentative.class
        );
        query.setParameter("email", email);
        return query.getResultStream().findFirst();
    }

    @Override
    public boolean existsBySystemUser(SystemUser user) {
        TypedQuery<Long> query = entityManager().createQuery(
                "SELECT COUNT(r) FROM CustomerRepresentative r WHERE r.systemUser = :user", Long.class
        );
        query.setParameter("user", user);
        Long count = query.getSingleResult();
        return count != null && count > 0;
    }

    @Override
    public Iterable<CustomerRepresentative> findAllActive() {
        return entityManager()
                .createQuery("SELECT r FROM CustomerRepresentative r WHERE r.status = 'ACTIVE'", CustomerRepresentative.class)
                .getResultList();
    }

    @Override
    public Iterable<CustomerRepresentative> findAll() {
        return entityManager()
                .createQuery("SELECT c FROM CustomerRepresentative c", CustomerRepresentative.class)
                .getResultList();
    }

    @Override
    public Iterable<CustomerRepresentative> findUnassignedRepresentatives() {
        return entityManager()
                .createQuery("SELECT r FROM CustomerRepresentative r WHERE r.customer IS NULL AND r.status = 'ACTIVE'", CustomerRepresentative.class)
                .getResultList();
    }

    @Override
    public Optional<CustomerRepresentative> findBySystemUser(SystemUser user) {
        final TypedQuery<CustomerRepresentative> query = entityManager().createQuery(
                "SELECT cr FROM CustomerRepresentative cr WHERE cr.systemUser = :user", CustomerRepresentative.class
        );
        query.setParameter("user", user);
        return query.getResultStream().findFirst();
    }
}