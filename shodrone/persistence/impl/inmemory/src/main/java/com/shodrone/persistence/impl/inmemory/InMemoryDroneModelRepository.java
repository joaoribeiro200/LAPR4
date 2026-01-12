package com.shodrone.persistence.impl.inmemory;

import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.repositories.DroneModelRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.util.Optional;

public class InMemoryDroneModelRepository
        extends InMemoryDomainRepository<DroneModel, Long>
        implements DroneModelRepository {

    static {
        InMemoryInitializer.init();
    }

    @Override
    public Optional<DroneModel> findById(final Long id) {
        return ofIdentity(id);
    }

    @Override
    public Optional<DroneModel> findByName(final String name) {
        // assumes DroneModel#getModelName() exists
        return matchOne(dm -> dm.toDTO().getModelName().equals(name));
    }
}