package com.shodrone.presentation.ShowProposal;

import com.shodrone.DSL.proposal.ProposalValidator;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.showProposalManagement.application.ConfigureTemplateShowProposalDocumentToCustomerController;
import com.shodrone.showProposalManagement.domain.ProposalTemplate;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.presentation.console.AbstractUI;

import java.util.Scanner;

public class ConfigureTemplateShowProposalDocumentToCustomerUI extends AbstractUI {
    private final ConfigureTemplateShowProposalDocumentToCustomerController controller =
            new ConfigureTemplateShowProposalDocumentToCustomerController(
                    PersistenceContext.repositories().proposalTemplates(),
                    AuthzRegistry.authorizationService()
            );

    @Override
    protected boolean doShow() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter template name: ");
        String name = scanner.nextLine();

        System.out.println("Enter your template (type 'END' in a new line to finish):");

        StringBuilder templateBuilder = new StringBuilder();
        while (true) {
            String line = scanner.nextLine();
            if ("END".equalsIgnoreCase(line.trim())) break;
            templateBuilder.append(line).append("\n");
        }

        String template = templateBuilder.toString();

        System.out.println("\n--- Collected Data ---");
        System.out.println("Name: " + name);
        System.out.println("Template:\n" + template);

        ProposalValidator validator = new ProposalValidator();
        ProposalValidator.ValidationResult result = validator.validateProposal(template);
        if (result.isValid()) {
            System.out.println("✅ Template is valid!");
            controller.save(name,template);
        } else {
            System.out.println("❌ Template has errors:");
            for (String error : result.getErrors()) {
                System.out.println("- " + error);
            }
            return false;
        }
        return true;
    }


    @Override
    public String headline() {
        return "Configure Template for Show Proposal document generation";
    }
}
