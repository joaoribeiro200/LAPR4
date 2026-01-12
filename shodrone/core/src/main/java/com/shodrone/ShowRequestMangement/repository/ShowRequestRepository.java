
package com.shodrone.ShowRequestMangement.repository;

import com.shodrone.ShowRequestMangement.domain.ShowRequest;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import eapli.framework.domain.repositories.DomainRepository;

import java.util.Optional;

public interface ShowRequestRepository extends DomainRepository<Long, ShowRequest> {
    Iterable<ShowRequest> findByDate(String date);

    Iterable<ShowRequest> findByTime(String time);
    Iterable<ShowRequest> findByProposal(String proposal);

    Iterable<ShowRequest> findByLocation(String location);

    Iterable<ShowRequest> findByStatus(String status);

    Optional<ShowRequest> findById(Long id);

    Iterable<ShowRequest> findByDuration(Long duration);

    Iterable<ShowRequest> findByVat(VATNumber vat);

    Iterable<ShowRequest> findShowRequestsWithoutProposal();
}
