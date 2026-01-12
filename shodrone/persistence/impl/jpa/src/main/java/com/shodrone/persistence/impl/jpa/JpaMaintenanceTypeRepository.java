package com.shodrone.persistence.impl.jpa;

import com.shodrone.backoffice.Application;
import com.shodrone.dronemanagement.domain.MaintenanceType;
import com.shodrone.dronemanagement.repositories.MaintenanceTypeRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * JPA implementation of the MaintenanceTypeRepository.
 */
public class JpaMaintenanceTypeRepository
        extends JpaAutoTxRepository<MaintenanceType, Long, Long> // Aggregate Root, ID Type, ID Type again
        implements MaintenanceTypeRepository {

    /**
     * Constructor for use with a transactional context.
     *
     * @param autoTx the transactional context.
     */
    public JpaMaintenanceTypeRepository(final TransactionalContext autoTx) {
        super(autoTx, "id");
    }

    /**
     * Constructor for use with a persistence unit name.
     *
     * @param puname the persistence unit name.
     */
    public JpaMaintenanceTypeRepository(final String puname) {
        super(puname, Application.settings().extendedPersistenceProperties(), "id");
    }


    /**
     * Finds a maintenance type by its name (case-insensitive).
     * The name is unique, so it should return at most one.
     *
     * @param name the name of the maintenance type to find.
     * @return an Optional containing the MaintenanceType if found, or an empty Optional otherwise.
     */
    @Override
    public Optional<MaintenanceType> findByName(String name) {
        final Map<String, Object> params = new HashMap<>();
        params.put("typeName", name.toLowerCase());

        return matchOne("LOWER(e.name) = :typeName", params);
    }

    @Override
    public Optional<MaintenanceType> findById(String id) {
        return Optional.ofNullable(entityManager().find(MaintenanceType.class, id));
    }

}