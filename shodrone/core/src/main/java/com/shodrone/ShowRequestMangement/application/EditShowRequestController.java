package com.shodrone.ShowRequestMangement.application;

import com.shodrone.ShowRequestMangement.domain.ShowRequest;
import com.shodrone.ShowRequestMangement.repository.ShowRequestRepository;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import com.shodrone.infrastructure.persistence.PersistenceContext;

public class EditShowRequestController {
    private final ShowRequestRepository repository = PersistenceContext.repositories().showRequests();

    public Iterable<ShowRequest> showRequestsByCustomer(VATNumber vat) {
        return repository.findByVat(vat);
    }

    public boolean editShowRequest(Long id, String newDate, String newTime, String newLocation, Long newDuration) {
        ShowRequest req = repository.ofIdentity(id).orElse(null);
        if (req == null || (req.getProposal() != null && !req.getProposal().isEmpty())) {
            return false;
        }
        req.setDate(newDate);
        req.setTime(newTime);
        req.setLocation(newLocation);
        req.setDuration(newDuration);
        repository.save(req);
        return true;
    }
}