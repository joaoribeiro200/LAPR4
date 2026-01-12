package com.shodrone.persistence.impl.jpa;

import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.repositories.DroneModelRepository;
import jakarta.persistence.TypedQuery;

import java.util.Optional;

public class JpaDroneModelRepository
        extends JpaRepositoryBase<DroneModel, Long, Long>
        implements DroneModelRepository {

    JpaDroneModelRepository() {
        super("id");
    }

    @Override
    public Optional<DroneModel> findById(final Long modelId) {
        return Optional.ofNullable(entityManager().find(DroneModel.class, modelId));
    }

    @Override
    public Optional<DroneModel> findByName(final String name) {
        TypedQuery<DroneModel> q = entityManager().createQuery(
                "SELECT dm " +
                        "FROM DroneModel dm " +
                        "  LEFT JOIN FETCH dm.supportedProgrammingLanguages " +
                        "  LEFT JOIN FETCH dm.windToleranceProfile " +
                        "WHERE dm.modelName = :name",
                DroneModel.class);
        q.setParameter("name", name);
        return q.getResultStream().findFirst();
    }



}