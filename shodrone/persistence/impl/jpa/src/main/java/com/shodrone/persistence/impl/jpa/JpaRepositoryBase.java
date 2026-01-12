package com.shodrone.persistence.impl.jpa;

import eapli.framework.infrastructure.repositories.impl.jpa.JpaTransactionalRepository;
import com.shodrone.backoffice.Application;

class JpaRepositoryBase<T, K, I>
        extends JpaTransactionalRepository<T, K, I> {

    JpaRepositoryBase(final String persistenceUnitName, final String identityFieldName) {
        super(persistenceUnitName, Application.settings().extendedPersistenceProperties(),
                identityFieldName);
    }

    JpaRepositoryBase(final String identityFieldName) {
        super(Application.settings().persistenceUnitName(),
                Application.settings().extendedPersistenceProperties(), identityFieldName);
    }
}