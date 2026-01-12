package com.shodrone.ShowRequestMangement.application;

import com.shodrone.ShowRequestMangement.domain.ShowRequest;
import com.shodrone.ShowRequestMangement.repository.ShowRequestRepository;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import com.shodrone.infrastructure.persistence.PersistenceContext;

public class ListShowRequestController {

    private final ShowRequestRepository repository = PersistenceContext.repositories().showRequests();

    public Iterable<ShowRequest> showRequestsByCustomer(VATNumber vat) {
        return repository.findByVat(vat);
    }

    public Iterable<ShowRequest> allShowRequests() {
        return repository.findAll();
    }

    public Iterable<ShowRequest> showRequestsWithoutProposal() {
        return repository.findShowRequestsWithoutProposal();
    }

}
