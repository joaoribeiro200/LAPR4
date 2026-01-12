package com.shodrone.persistence.impl.inmemory;

import com.shodrone.backoffice.Application;
import com.shodrone.ShowRequestMangement.repository.ShowRequestRepository;
import com.shodrone.customermanagement.repositories.CustomerRepository;
import com.shodrone.customermanagement.repositories.CustomerRepresentativeRepository;
import com.shodrone.dronemanagement.repositories.DroneModelRepository;
import com.shodrone.dronemanagement.repositories.DroneRepository;
import com.shodrone.dronemanagement.repositories.DroneTypeRepository;
import com.shodrone.dronemanagement.repositories.MaintenanceTypeRepository;
import com.shodrone.figuremanagement.repositories.FigureCategoryRepository;
import com.shodrone.figuremanagement.repositories.FigureRepository;
import com.shodrone.infrastructure.persistence.RepositoryFactory;
import com.shodrone.showProposalManagement.repository.ProposalTemplateRepository;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import eapli.framework.infrastructure.authz.repositories.impl.jpa.JpaAutoTxUserRepository;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;

public class InMemoryRepositoryFactory implements RepositoryFactory {

    @Override
    public TransactionalContext newTransactionalContext() {
        return JpaAutoTxRepository.buildTransactionalContext(Application.settings().persistenceUnitName(),
                Application.settings().extendedPersistenceProperties());
    }

    @Override
    public UserRepository users(final TransactionalContext autoTx) {
        return new JpaAutoTxUserRepository(autoTx);
    }

    @Override
    public UserRepository users() {
        return new JpaAutoTxUserRepository(Application.settings().persistenceUnitName(),
                Application.settings().extendedPersistenceProperties());
    }

    @Override
    public DroneModelRepository droneModels() {
        return new InMemoryDroneModelRepository();
    }

    @Override
    public DroneRepository drones() {return new InMemoryDroneRepository();}

    @Override
    public FigureCategoryRepository figureCategories() {
        return null;
    }

    @Override
    public FigureRepository figures() {
        return null;
    }

    @Override
    public FigureRepository figures(TransactionalContext txCtx) {
        return null;
    }


    public CustomerRepository customers() {return new InMemoryCustomerRepository();}

    @Override
    public CustomerRepresentativeRepository customerRepresentative() {
        return null;
    }

    @Override
    public ShowRequestRepository showRequests() {
        return null;
    }

    @Override
    public ShowProposalRepository showProposals() {
        return null;
    }

    @Override
    public DroneTypeRepository droneTypes() {
        return null;
    }

    @Override
    public ProposalTemplateRepository proposalTemplates() {
        return null;
    }

    @Override
    public MaintenanceTypeRepository maintenanceTypes() {
        return null;
    }

}
