package com.shodrone.dronemanagement.application;

import com.shodrone.dronemanagement.domain.DroneType;
import com.shodrone.dronemanagement.repositories.DroneTypeRepository;
import com.shodrone.infrastructure.persistence.PersistenceContext;

public class RegisterDroneTypeController {

    private final DroneTypeRepository repository;

    public RegisterDroneTypeController() {
        this.repository = PersistenceContext.repositories().droneTypes();
    }

    /**
     * Registra um novo tipo de drone no sistema
     *
     * @param name Nome do tipo de drone
     * @param description Descrição do tipo de drone
     * @return O tipo de drone criado
     */
    public DroneType registerDroneType(String name, String description) {
        final DroneType newType = new DroneType(name, description);
        return this.repository.save(newType);
    }
}