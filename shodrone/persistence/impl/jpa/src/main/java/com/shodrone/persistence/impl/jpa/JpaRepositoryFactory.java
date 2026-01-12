package com.shodrone.persistence.impl.jpa;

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

public class JpaRepositoryFactory implements RepositoryFactory {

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
        return new JpaDroneModelRepository();
    }

    @Override
    public DroneRepository drones() {
        return new JpaDroneRepository();
    }

    @Override
    public FigureCategoryRepository figureCategories() {
        return new JpaFigureCategoryRepository();
    }

    @Override
    public FigureRepository figures() {
        return new JpaFigureRepository(Application.settings().persistenceUnitName());
    }

    @Override
    public FigureRepository figures(TransactionalContext txCtx) {
        return new JpaFigureRepository(txCtx);
    }

    @Override
    public CustomerRepository customers() {
        return new JpaCustomerRepository();
    }

    @Override
    public CustomerRepresentativeRepository customerRepresentative() {
        return new JpaCustomerRepresentativeRepository();
    }
    @Override
    public ShowRequestRepository showRequests() {
        return new JpaShowRequestRepository(Application.settings().persistenceUnitName());
    }

    @Override
    public ShowProposalRepository showProposals() {
        return new JpaShowProposalRepository(Application.settings().persistenceUnitName());
    }

    @Override
    public ProposalTemplateRepository proposalTemplates() {
        return new JpaProposalTemplateRepository(Application.settings().persistenceUnitName());
    }


    @Override
    public MaintenanceTypeRepository maintenanceTypes() {
        return new JpaMaintenanceTypeRepository(Application.settings().persistenceUnitName());
    }

    @Override
    public DroneTypeRepository droneTypes() {
        return new JpaDroneTypesRepository();
    }
}
