package com.shodrone.persistence.impl.jpa;

import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.domain.DroneStatus;
import com.shodrone.dronemanagement.domain.SerialNumber;
import com.shodrone.dronemanagement.repositories.DroneRepository;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

public class JpaDroneRepository
        extends JpaRepositoryBase<Drone, Long, Long>
        implements DroneRepository {

    JpaDroneRepository() {
        super("id");
    }

    @Override
    public Optional<Drone> findById(final Long droneId) {
        return Optional.ofNullable(entityManager().find(Drone.class, droneId));
    }

    @Override
    public Optional<Drone> findBySerialNumber(final String serial) {
        SerialNumber sn = SerialNumber.valueOf(serial);
        TypedQuery<Drone> q = entityManager().createQuery(
                "SELECT d FROM Drone d WHERE d.serialNumber = :sn", Drone.class);
        q.setParameter("sn", sn);
        return q.getResultStream().findFirst();
    }

    @Override
    public List<Drone> findByStatus(final DroneStatus status) {
        TypedQuery<Drone> q = entityManager().createQuery(
                "SELECT d FROM Drone d WHERE d.status = :status",
                Drone.class
        );
        q.setParameter("status", status);
        return q.getResultList();
    }



    @Override
    public List<Drone> findByModelName(final String modelName) {
        TypedQuery<Drone> q = entityManager().createQuery(
                "SELECT d FROM Drone d JOIN d.model m WHERE m.modelName = :name",
                Drone.class
        );
        q.setParameter("name", modelName);
        return q.getResultList();
    }

    @Override
    public long countByModelAndStatus(DroneModel model, DroneStatus status) {
        // JPQL para contar
        TypedQuery<Long> query = entityManager().createQuery(
                "SELECT COUNT(d) FROM Drone d WHERE d.model = :model AND d.status = :status", Long.class);
        query.setParameter("model", model);
        query.setParameter("status", status);
        return query.getSingleResult(); // Retorna o resultado da contagem
    }

    @Override
    public List<Drone> findByModelAndStatus(DroneModel model, DroneStatus status) {
        TypedQuery<Drone> query = entityManager().createQuery(
                "SELECT d FROM Drone d WHERE d.model = :model AND d.status = :status", Drone.class);
        query.setParameter("model", model);
        query.setParameter("status", status);
        return query.getResultList();
    }
}