package com.shodrone.bootstrapers.demo;

import com.shodrone.infrastructure.persistence.PersistenceContext;
import com.shodrone.showProposalManagement.application.CreateShowProposalController;
import com.shodrone.showProposalManagement.domain.ProposalTemplate;
import eapli.framework.actions.Action;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import jakarta.persistence.PersistenceException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Optional;

public class ProposalTemplateBootstrapper implements Action {
    private static final Logger LOGGER = LogManager.getLogger(FigureCategoryBootstrapper.class);

    private final CreateShowProposalController controller =
            new CreateShowProposalController(
                    AuthzRegistry.authorizationService(),
                    PersistenceContext.repositories().proposalTemplates()
            );

    @Override
    public boolean execute() {
        LOGGER.info("Bootstrapping Proposal Templates...");

        addProposalTemplate("Example 1", "Dear,\n[Customer Representative Name]\n[Company name]\n[Address with postal code and country]\n[VAT Number]\n\nReference [proposal number] / [date]\nShow Proposal\n\n[Company Name] is a VIP client and Shodrone is pleased to submit for your consideration a proposal for the execution of an aerial show with drones, as described below.\nShodrone is a company that prioritizes safety, which is why it uses the most advanced AI technology to support the development of its shows, with all shows being previously and carefully tested/simulated with AI-Test© technology before being presented to the client. In the link [link to show video] there is a video with a simulation of the proposed show.\n\nWith the application of AI-Test©, a Shodrone exclusive, we are confident in offering liability insurance in the amount of [insurance amount] for the show. Detailed show data is presented in the attachment.\n\nLooking forward to hearing from you soon.\n\nBest regards,\n\n[CRM Manager Name]\nCRM Manager\n\n[page break]\n\nAttachment – Show Details [show proposal number]\n\nLocation – [GPS coordinates of the location]\nDate – [date of the event]\nTime – [time of the event]\nDuration – [duration] minutes\n\n#List of used drones\n[model] – [quantity] units.\n...\n\n#List of figures\n[position in show] – [figure name]\n...".formatted());
        addProposalTemplate("Example 2", "Dear Sirs,\n[Company name]\n[Address with postal code and country]\n[VAT Number]\n\nReference [proposal number] / [date]\nShow Proposal\n\nShodrone is pleased to submit for your consideration a proposal for the execution of an aerial show with drones, as described below.\nShodrone is a company that prioritizes safety, which is why it uses the most advanced AI technology to support the development of its shows, with all shows being previously and carefully tested/simulated with AI-Test© technology before being presented to the client. In the link [link to show video] there is a video with a simulation of the proposed show.\n\nWith the application of AI-Test©, a Shodrone exclusive, we are confident in offering liability insurance in the amount of [insurance amount] for the show. Detailed show data is presented in the attachment.\n\nBeing certain that we will be the target of your preference.\n\nWe subscribe at your disposal.\n\nBest regards,\n\n[CRM Manager Name]\nCRM Manager\n\n[page break]\n\nAttachment – Show Details [show proposal number]\n\nLocation – [GPS coordinates of the location]\nDate – [date of the event]\nTime – [time of the event]\nDuration – [duration] minutes\n\n#List of used drones\n[model] – [quantity] units.\n...\n\n#List of figures\n[position in show] – [figure name]\n...".formatted());
        addProposalTemplate("Example 3", "Exmos. Senhores\n[Company name]\n[Address with postal code and country]\n[VAT Number]\n\nReferência [proposal number] / [date]\nProposta de Show\n\nA Shodrone tem o prazer de submeter à V/ apreciação uma proposta para execução de um show aéreo com drones, conforme descrição abaixo. \nA Shodrone é uma empresa que dá prioridade à segurança, pelo que usa a mais avançada tecnologia de IA para apoiar o desenvolvimento dos seus shows, sendo que todos os shows são prévia e cuidadosamente testados/simulados com a tecnologia AI-Test© antes de serem apresentados ao cliente. No link [link to show's simulation video] encontra-se um vídeo com a simulação do show proposto.\n\nCom a aplicação do AI-Test©, um exclusivo da Shodrone, temos a confiança de oferecer um seguro de responsabilidade civil no valor de [valor do seguro] para o show. Os dados detalhados do show são apresentados em anexo.\n\nEstando certos que seremos alvo da V/ preferência.\n\nSubscrevemo-nos ao dispor.\n\nMelhores cumprimentos,\n\n[CRM Manager Name]\nCRM Manager\n\n[page break]\n\nAnexo – Detalhes do Show [show proposal number]\n\nLocal de realização – [GPS coordinates of the location]\nData – [date of the event]\nHora – [date of the event]\nDuração – [duration] minutos\n\n#Lista de drones utilizados\n[model] – [quantity] unidades.\n...\n\n#Lista de figuras\n[position in show] – [figure name]\n...".formatted());

        LOGGER.info(" Proposal Templates bootstrapping complete.");
        return true;
    }
    private Optional<ProposalTemplate> addProposalTemplate(final String templateName, final String templateContent) {
        try {
            LOGGER.debug("Adding proposal template '{}'", templateName);

            ProposalTemplate newTemplate = new ProposalTemplate(templateName, templateContent);
            ProposalTemplate saved = controller.createProposalTemplate(newTemplate);

            LOGGER.info("-> Added proposal template '{}' (id={})", saved.getTemplateName(), saved.getId());
            return Optional.of(saved);

        } catch (IntegrityViolationException e) {
            LOGGER.warn("Assuming proposal template '{}' already exists ({}: {})",
                    templateName, e.getClass().getSimpleName(), e.getMessage());
            return Optional.empty();

        } catch (IllegalArgumentException | PersistenceException e) {
            LOGGER.error("Failed to add proposal template '{}': {}", templateName, e.getMessage());
            return Optional.empty();
        }
    }
}
