package com.shodrone.persistence.impl.jpa;

import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.enums.ProposalStatus;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import com.shodrone.ShowRequestMangement.domain.ShowRequest;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

public class JpaShowProposalRepository extends JpaRepositoryBase<ShowProposal, Long, Long> implements ShowProposalRepository {

    public JpaShowProposalRepository(String persistenceUnitName) {
        super(persistenceUnitName, "id");
    }

    @Override
    public Optional<ShowProposal> findByOriginatingShowRequest(ShowRequest showRequest) {
        TypedQuery<ShowProposal> query = entityManager().createQuery(
                "SELECT sp FROM ShowProposal sp WHERE sp.originatingShowRequest = :showRequest", ShowProposal.class
        );
        query.setParameter("showRequest", showRequest);
        return query.getResultStream().findFirst();
    }

    @Override
    public Optional<ShowProposal> findByOriginatingShowRequest_Id(Long showRequestId) {
        TypedQuery<ShowProposal> query = entityManager().createQuery(
                "SELECT sp FROM ShowProposal sp WHERE sp.originatingShowRequest.id = :showRequestId", ShowProposal.class
        );
        query.setParameter("showRequestId", showRequestId);
        return query.getResultStream().findFirst();
    }

    @Override
    public List<ShowProposal> findByStatus(ProposalStatus status) {
        TypedQuery<ShowProposal> query = entityManager().createQuery(
                "SELECT sp FROM ShowProposal sp WHERE sp.status = :status", ShowProposal.class
        );
        query.setParameter("status", status);
        return query.getResultList();
    }

    @Override
    public List<ShowProposal> findByStatusAndOriginatingShowRequest_Id(ProposalStatus status, Long showRequestId) {
        TypedQuery<ShowProposal> query = entityManager().createQuery(
                "SELECT sp FROM ShowProposal sp WHERE sp.status = :status AND sp.originatingShowRequest.id = :showRequestId", ShowProposal.class
        );
        query.setParameter("status", status);
        query.setParameter("showRequestId", showRequestId);
        return query.getResultList();
    }

    @Override
    public List<ShowProposal> findByVatCostumerAndStatus(VATNumber vatCostumer, ProposalStatus status) {
        TypedQuery<ShowProposal> query = entityManager().createQuery(
                "SELECT sp FROM ShowProposal sp " +
                        "WHERE sp.originatingShowRequest.vatCostumer = :vatCostumer " +
                        "AND sp.status = :status", ShowProposal.class
        );
        query.setParameter("vatCostumer", vatCostumer);
        query.setParameter("status", status);
        return query.getResultList();
    }

}