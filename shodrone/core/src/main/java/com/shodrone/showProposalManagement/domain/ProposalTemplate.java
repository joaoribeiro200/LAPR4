package com.shodrone.showProposalManagement.domain;

import eapli.framework.domain.model.AggregateRoot;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "proposal_templates")
public class ProposalTemplate implements AggregateRoot<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(unique = true, nullable = false)
    private String templateName;

    @Lob
    @Column(nullable = false)
    private String templateContent;



    protected ProposalTemplate() {}

    public ProposalTemplate(String templateName, String templateContent) {
        this.templateName = templateName;
        this.templateContent = templateContent;
    }

    public ProposalTemplate(Long id, String templateName, String templateContent) {
        this.id = id;
        this.templateName = templateName;
        this.templateContent = templateContent;
    }

    public Long getId() {
        return id;
    }

    public String getTemplateName() {
        return templateName;
    }

    public String getTemplateContent() {
        return templateContent;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public boolean sameAs(Object other) {
        if (!(other instanceof ProposalTemplate)) {
            return false;
        }
        final ProposalTemplate that = (ProposalTemplate) other;
        return Objects.equals(this.id, that.id) || Objects.equals(this.templateName, that.templateName);
    }

    @Override
    public Long identity() {
        return this.id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProposalTemplate that = (ProposalTemplate) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}