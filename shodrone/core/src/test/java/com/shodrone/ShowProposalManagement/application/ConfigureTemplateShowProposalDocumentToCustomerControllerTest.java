package com.shodrone.ShowProposalManagement.application;

import com.shodrone.showProposalManagement.application.ConfigureTemplateShowProposalDocumentToCustomerController;
import com.shodrone.showProposalManagement.domain.ProposalTemplate;
import com.shodrone.showProposalManagement.repository.ProposalTemplateRepository;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class ConfigureTemplateShowProposalDocumentToCustomerControllerTest {

    private ProposalTemplateRepository mockRepo;
    private AuthorizationService mockAuthz;
    private ConfigureTemplateShowProposalDocumentToCustomerController controller;

    @BeforeEach
    void setUp() {
        mockRepo = mock(ProposalTemplateRepository.class);
        mockAuthz = mock(AuthorizationService.class);
        controller = new ConfigureTemplateShowProposalDocumentToCustomerController(mockRepo, mockAuthz);
    }

    @Test
    void save_ShouldCreateAndSaveTemplate() {
        String name = "Standard Proposal";
        String content = "Dear,\n" +
                "[Customer Representative Name]\n" +
                "[Company name]\n" +
                "[Address with postal code and country]\n" +
                "[VAT Number]\n" +
                "\n" +
                "Reference [proposal number] / [date]\n" +
                "Show Proposal\n" +
                "\n" +
                "[Company Name] is a VIP client and Shodrone is pleased to submit for your consideration a proposal for the execution of an aerial show with drones, as described below.\n" +
                "Shodrone is a company that prioritizes safety, which is why it uses the most advanced AI technology to support the development of its shows, with all shows being previously and carefully tested/simulated with AI-Test© technology before being presented to the client. In the link [link to show video] there is a video with a simulation of the proposed show.\n" +
                "\n" +
                "With the application of AI-Test©, a Shodrone exclusive, we are confident in offering liability insurance in the amount of [insurance amount] for the show. Detailed show data is presented in the attachment.\n" +
                "\n" +
                "Looking forward to hearing from you soon.\n" +
                "\n" +
                "Best regards,\n" +
                "\n" +
                "[CRM Manager Name]\n" +
                "CRM Manager\n" +
                "\n" +
                "[page break]\n" +
                "\n" +
                "Attachment – Show Details [show proposal number]\n" +
                "\n" +
                "Location – [GPS coordinates of the location]\n" +
                "Date – [date of the event]\n" +
                "Time – [time of the event]\n" +
                "Duration – [duration] minutes\n" +
                "\n" +
                "#List of used drones\n" +
                "[model] – [quantity] units.\n" +
                "...\n" +
                "\n" +
                "#List of figures\n" +
                "[position in show] – [figure name]\n" +
                "..." +
                "END";

        controller.save(name, content);

        ArgumentCaptor<ProposalTemplate> captor = ArgumentCaptor.forClass(ProposalTemplate.class);
        verify(mockRepo).save(captor.capture());

        ProposalTemplate savedTemplate = captor.getValue();
        assertEquals(name, savedTemplate.getTemplateName());
        assertEquals(content, savedTemplate.getTemplateContent());
        assertNull(savedTemplate.getId());
    }
}
