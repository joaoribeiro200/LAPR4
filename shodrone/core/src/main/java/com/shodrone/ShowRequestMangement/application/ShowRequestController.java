
package com.shodrone.ShowRequestMangement.application;


import com.shodrone.ShowRequestMangement.domain.ShowRequest;
import com.shodrone.ShowRequestMangement.repository.ShowRequestRepository;
import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import com.shodrone.customermanagement.repositories.CustomerRepository;
import com.shodrone.infrastructure.persistence.PersistenceContext;

public class ShowRequestController {

    private final ShowRequestRepository repository = PersistenceContext.repositories().showRequests();
    private final CustomerRepository costumerRepo = PersistenceContext.repositories().customers();

    public Iterable<Customer> getCostumers(){
        return costumerRepo.findAll();
    }


    public void registerShowRequest(String date, String time,String proposal, String location, Long duration, VATNumber vat) {

        ShowRequest showRequest = new ShowRequest(null, date, time, proposal, location, "PENDING", duration, vat);

        repository.save(showRequest);
    }
}
