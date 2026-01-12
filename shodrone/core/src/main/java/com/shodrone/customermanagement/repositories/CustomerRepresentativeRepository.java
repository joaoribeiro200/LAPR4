package com.shodrone.customermanagement.repositories;

import com.shodrone.customermanagement.domain.CustomerRepresentative;
import com.shodrone.customermanagement.domain.valueobjects.Email;
import eapli.framework.domain.repositories.DomainRepository;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

import java.util.Optional;

public interface CustomerRepresentativeRepository extends DomainRepository<Long, CustomerRepresentative> {

    Optional<CustomerRepresentative> findById(Long id);

    Optional<CustomerRepresentative> findByEmail(Email email);

    boolean existsBySystemUser(SystemUser user);

    Iterable<CustomerRepresentative> findAllActive();

    Iterable<CustomerRepresentative> findAll();

    Iterable<CustomerRepresentative> findUnassignedRepresentatives();

    Optional<CustomerRepresentative> findBySystemUser(SystemUser user);
}