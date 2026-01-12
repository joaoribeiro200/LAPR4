package com.shodrone.dronemanagement.repositories;

import com.shodrone.dronemanagement.domain.MaintenanceType;
import eapli.framework.domain.repositories.DomainRepository;

import java.util.Optional;

public interface MaintenanceTypeRepository extends DomainRepository<Long, MaintenanceType> {
    /**
     * Finds a maintenance type by its name (case-insensitive).
     *
     * @param name the name of the maintenance type to find.
     * @return an Optional containing the MaintenanceType if found, or an empty Optional otherwise.
     */
    Optional<MaintenanceType> findByName(String name);
    Optional<MaintenanceType> findById(String id);
}
