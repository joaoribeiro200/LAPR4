package com.shodrone.showProposalManagement.repository;
import com.shodrone.ShowRequestMangement.domain.ShowRequest;

import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.enums.ProposalStatus;
import eapli.framework.domain.repositories.DomainRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShowProposalRepository extends DomainRepository<Long, ShowProposal> {
    Optional<ShowProposal> findByOriginatingShowRequest(ShowRequest showRequest);

    Optional<ShowProposal> findByOriginatingShowRequest_Id(Long showRequestId);

    List<ShowProposal> findByStatus(ProposalStatus status);

    List<ShowProposal> findByStatusAndOriginatingShowRequest_Id(ProposalStatus status, Long showRequestId);

    List<ShowProposal> findByVatCostumerAndStatus(VATNumber vatNumber, ProposalStatus status);
}




