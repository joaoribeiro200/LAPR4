package com.shodrone.persistence.impl.jpa;

import com.shodrone.showProposalManagement.domain.ProposalTemplate;
import com.shodrone.showProposalManagement.repository.ProposalTemplateRepository;
import jakarta.persistence.TypedQuery;

import java.util.Optional;

public class JpaProposalTemplateRepository extends JpaRepositoryBase<ProposalTemplate, Long, Long> implements ProposalTemplateRepository {

    public JpaProposalTemplateRepository(String persistenceUnitName) {
        super(persistenceUnitName, "id");
    }

    @Override
    public Optional<ProposalTemplate> findByTemplateName(String templateName) {
        TypedQuery<ProposalTemplate> query = entityManager().createQuery(
                "SELECT pt FROM ProposalTemplate pt WHERE pt.templateName = :templateName", ProposalTemplate.class
        );
        query.setParameter("templateName", templateName);
        return query.getResultStream().findFirst();
    }

    public Optional<ProposalTemplate> findByID(Long id) {
        TypedQuery<ProposalTemplate> query = entityManager().createQuery(
                "SELECT pt FROM ProposalTemplate pt WHERE pt.id = :id", ProposalTemplate.class
        );
        query.setParameter("id", id);
        return query.getResultStream().findFirst();
    }
}