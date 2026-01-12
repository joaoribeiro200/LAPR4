package com.shodrone.persistence.impl.inmemory;

import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.domain.DroneStatus;
import com.shodrone.dronemanagement.domain.SerialNumber;
import com.shodrone.dronemanagement.repositories.DroneRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.util.List;
import java.util.Optional;

public class InMemoryDroneRepository
        extends InMemoryDomainRepository<Drone, Long>
        implements DroneRepository {

    static {
        InMemoryInitializer.init();
    }

    @Override
    public Optional<Drone> findById(final Long droneId) {
        return ofIdentity(droneId);
    }

    @Override
    public Optional<Drone> findBySerialNumber(final String serial) {
        SerialNumber sn = SerialNumber.valueOf(serial);
        return matchOne(d -> {
            d.toDTO();
            return false;
        });
    }

    @Override
    public List<Drone> findByModelName(final String modelName) {
        return (List<Drone>) match(d -> d.toDTO().getModelName().equals(modelName));
    }

    @Override
    public List<Drone> findByStatus(final DroneStatus status) {
        return (List<Drone>) match(d -> d.status() == status);
    }

    @Override
    public long countByModelAndStatus(DroneModel model, DroneStatus status) {
        return 0;
    }

    @Override
    public List<Drone> findByModelAndStatus(DroneModel model, DroneStatus status) {
        return List.of();
    }

}