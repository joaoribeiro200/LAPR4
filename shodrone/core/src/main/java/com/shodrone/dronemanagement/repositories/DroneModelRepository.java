package com.shodrone.dronemanagement.repositories;

import com.shodrone.dronemanagement.domain.DroneModel;
import eapli.framework.domain.repositories.DomainRepository;

import java.util.Optional;

/**
 * Repository para DroneModel.
 */
public interface DroneModelRepository extends DomainRepository<Long, DroneModel> {
    Optional<DroneModel> findById(Long modelId);
    Optional<DroneModel> findByName(String name);
}