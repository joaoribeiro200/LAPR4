package com.shodrone.showProposalManagement.application;

import com.shodrone.showProposalManagement.domain.ProposalTemplate;
import com.shodrone.showProposalManagement.repository.ProposalTemplateRepository;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

public class ConfigureTemplateShowProposalDocumentToCustomerController {
    private final ProposalTemplateRepository proposalTemplateRepo;
    private final AuthorizationService authz;

    public ConfigureTemplateShowProposalDocumentToCustomerController(ProposalTemplateRepository proposalTemplateRepo,
                                                                     AuthorizationService authz) {
        this.proposalTemplateRepo = proposalTemplateRepo;
        this.authz = authz;
    }

    public void save(String name,String template) {
        ProposalTemplate entity = new ProposalTemplate(null, name,template);
        proposalTemplateRepo.save(entity);
    }
}
