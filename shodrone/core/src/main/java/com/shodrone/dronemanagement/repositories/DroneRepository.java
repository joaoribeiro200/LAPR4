package com.shodrone.dronemanagement.repositories;

import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.domain.DroneStatus;
import eapli.framework.domain.repositories.DomainRepository;

import java.util.List;
import java.util.Optional;

public interface DroneRepository extends DomainRepository<Long, Drone> {
    Optional<Drone> findById(Long droneId);
    Optional<Drone> findBySerialNumber(String serialNumber);

    List<Drone> findByModelName(String modelName);

    List<Drone> findByStatus(DroneStatus status);
    // Novo método para US311
    /**
     * Counts the number of drones of a specific model that have a specific status.
     *
     * @param model  The DroneModel to filter by.
     * @param status The DroneStatus to filter by.
     * @return The count of matching drones.
     */
    long countByModelAndStatus(DroneModel model, DroneStatus status);

    // (Opcional, mas útil) Método para buscar drones por modelo e status
    /**
     * Finds all drones of a specific model that have a specific status.
     *
     * @param model The DroneModel to filter by.
     * @param status The DroneStatus to filter by.
     * @return A list of matching drones.
     */
    List<Drone> findByModelAndStatus(DroneModel model, DroneStatus status);
}
