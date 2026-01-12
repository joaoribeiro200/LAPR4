package com.shodrone.showProposalManagement.repository;

import com.shodrone.showProposalManagement.domain.ProposalTemplate;
import eapli.framework.domain.repositories.DomainRepository;

import java.util.Optional;


public interface ProposalTemplateRepository extends DomainRepository<Long, ProposalTemplate> {

    Optional<ProposalTemplate> findByTemplateName(String templateName);
    Optional<ProposalTemplate> findByID(Long id);
}

