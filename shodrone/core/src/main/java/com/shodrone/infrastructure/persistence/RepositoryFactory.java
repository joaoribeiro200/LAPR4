/*
 * Copyright (c) 2013-2024 the original author or authors.
 *
 * MIT License
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package com.shodrone.infrastructure.persistence;

import com.shodrone.ShowRequestMangement.repository.ShowRequestRepository;
import com.shodrone.customermanagement.repositories.CustomerRepository;
import com.shodrone.customermanagement.repositories.CustomerRepresentativeRepository;
import com.shodrone.dronemanagement.repositories.DroneModelRepository;
import com.shodrone.dronemanagement.repositories.DroneTypeRepository;
import com.shodrone.dronemanagement.repositories.MaintenanceTypeRepository;
import com.shodrone.figuremanagement.repositories.FigureCategoryRepository;
import com.shodrone.dronemanagement.repositories.DroneRepository;
import com.shodrone.figuremanagement.repositories.FigureRepository;
import com.shodrone.showProposalManagement.repository.ProposalTemplateRepository;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;

public interface RepositoryFactory {

    /**
     * Factory method to create a transactional context to use in the repositories
     *
     * @return
     */
    TransactionalContext newTransactionalContext();

    /**
     * @param autoTx the transactional context to enroll
     *
     * @return
     */
    UserRepository users(TransactionalContext autoTx);

    /**
     * the repository will be created in auto-transaction mode
     *
     * @return
     */
    UserRepository users();

    DroneModelRepository droneModels();

    DroneRepository drones();

    FigureCategoryRepository figureCategories();

    FigureRepository figures();
    FigureRepository figures(TransactionalContext txCtx);

    CustomerRepository customers();

    CustomerRepresentativeRepository customerRepresentative();
    ShowRequestRepository showRequests();

    ShowProposalRepository showProposals(); // Novo
    DroneTypeRepository droneTypes();

    ProposalTemplateRepository proposalTemplates();
    MaintenanceTypeRepository maintenanceTypes();
}
