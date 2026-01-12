package com.shodrone.persistence.impl.jpa;


import com.shodrone.ShowRequestMangement.domain.ShowRequest;
import com.shodrone.ShowRequestMangement.repository.ShowRequestRepository;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;

import java.util.Optional;

public class JpaShowRequestRepository extends JpaRepositoryBase<ShowRequest,Long, Long> implements ShowRequestRepository {

    public JpaShowRequestRepository(String persistenceUnitName) {
        super(persistenceUnitName, "id");
    }

    @Override
    public Iterable<ShowRequest> findByDate(String date) {
        return null;
    }

    @Override
    public Iterable<ShowRequest> findByTime(String time) {
        return null;
    }

    @Override
    public Iterable<ShowRequest> findByProposal(String proposal) {
        return null;
    }

    @Override
    public Iterable<ShowRequest> findByLocation(String location) {
        return null;
    }

    @Override
    public Iterable<ShowRequest> findByStatus(String status) {
        return null;
    }

    @Override
    public Iterable<ShowRequest> findByDuration(Long duration) {
        return null;
    }

    @Override
    public Optional<ShowRequest> findById(Long id) {
        return Optional.empty();
    }

    @Override
    public Iterable<ShowRequest> findByVat(VATNumber vat) {
        final String jpql = "SELECT sr FROM ShowRequest sr WHERE sr.vatCostumer = :vat";
        return entityManager()
                .createQuery(jpql, ShowRequest.class)
                .setParameter("vat", vat)
                .getResultList();
    }

    @Override
    public Iterable<ShowRequest> findShowRequestsWithoutProposal() {
        final String jpql = "SELECT sr FROM ShowRequest sr WHERE sr.id NOT IN " +
                "(SELECT sp.originatingShowRequest.id FROM ShowProposal sp)";
        return entityManager()
                .createQuery(jpql, ShowRequest.class)
                .getResultList();
    }
}