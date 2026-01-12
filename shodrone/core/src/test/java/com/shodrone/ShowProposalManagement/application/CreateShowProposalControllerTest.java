package com.shodrone.ShowProposalManagement.application;

import com.shodrone.ShowRequestMangement.domain.ShowRequest;
import com.shodrone.ShowRequestMangement.repository.ShowRequestRepository;
import com.shodrone.showProposalManagement.application.CreateShowProposalController;
import com.shodrone.showProposalManagement.domain.ProposalTemplate;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.dto.ShowProposalDTO;
import com.shodrone.showProposalManagement.repository.ProposalTemplateRepository;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CreateShowProposalControllerTest {

    private AuthorizationService authz;
    private ShowProposalRepository showProposalRepo;
    private ShowRequestRepository showRequestRepo;
    private ProposalTemplateRepository templateRepo;
    private CreateShowProposalController controller;

    @BeforeEach
    void setUp() {
        authz = mock(AuthorizationService.class);
        showProposalRepo = mock(ShowProposalRepository.class);
        showRequestRepo = mock(ShowRequestRepository.class);
        templateRepo = mock(ProposalTemplateRepository.class);
        controller = new CreateShowProposalController(authz, showProposalRepo, showRequestRepo, templateRepo);
    }

    @Test
    void testCreateShowProposal_Success_UsesExistingTemplate() {
        ShowProposalDTO dto = mock(ShowProposalDTO.class);
        ShowRequest showRequest = mock(ShowRequest.class);
        ProposalTemplate template = mock(ProposalTemplate.class);
        ShowProposal proposal = mock(ShowProposal.class);

        when(dto.getOriginatingShowRequestId()).thenReturn(1L);
        when(dto.getTotalNumberOfDrones()).thenReturn(5);
        when(showRequestRepo.ofIdentity(1L)).thenReturn(Optional.of(showRequest));
        when(showRequest.getId()).thenReturn(1L);
        when(showProposalRepo.findByOriginatingShowRequest_Id(1L)).thenReturn(Optional.empty());
        when(templateRepo.findByTemplateName("Default")).thenReturn(Optional.of(template));
        when(showProposalRepo.save(any(ShowProposal.class))).thenReturn(proposal);

        ShowProposal result = controller.createShowProposal(dto);

        assertEquals(proposal, result);
        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        verify(templateRepo, never()).save(any());
    }

    @Test
    void testCreateShowProposal_Success_CreatesTemplateIfMissing() {
        ShowProposalDTO dto = mock(ShowProposalDTO.class);
        ShowRequest showRequest = mock(ShowRequest.class);
        ProposalTemplate createdTemplate = mock(ProposalTemplate.class);
        ShowProposal proposal = mock(ShowProposal.class);

        when(dto.getOriginatingShowRequestId()).thenReturn(2L);
        when(dto.getTotalNumberOfDrones()).thenReturn(3);
        when(showRequestRepo.ofIdentity(2L)).thenReturn(Optional.of(showRequest));
        when(showRequest.getId()).thenReturn(2L);
        when(showProposalRepo.findByOriginatingShowRequest_Id(2L)).thenReturn(Optional.empty());
        when(templateRepo.findByTemplateName("Default")).thenReturn(Optional.empty());
        when(templateRepo.save(any(ProposalTemplate.class))).thenReturn(createdTemplate);
        when(showProposalRepo.save(any(ShowProposal.class))).thenReturn(proposal);

        ShowProposal result = controller.createShowProposal(dto);

        assertEquals(proposal, result);
        verify(templateRepo).save(any(ProposalTemplate.class));
    }

    @Test
    void testCreateShowProposal_ThrowsIfProposalExists() {
        ShowProposalDTO dto = mock(ShowProposalDTO.class);
        ShowRequest showRequest = mock(ShowRequest.class);
        ShowProposal existingProposal = mock(ShowProposal.class);

        when(dto.getOriginatingShowRequestId()).thenReturn(3L);
        when(dto.getTotalNumberOfDrones()).thenReturn(2);
        when(showRequestRepo.ofIdentity(3L)).thenReturn(Optional.of(showRequest));
        when(showRequest.getId()).thenReturn(3L);
        when(showProposalRepo.findByOriginatingShowRequest_Id(3L)).thenReturn(Optional.of(existingProposal));
        when(existingProposal.getId()).thenReturn(99L);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                controller.createShowProposal(dto));
        assertTrue(ex.getMessage().contains("already exists"));
    }

    @Test
    void testCreateShowProposal_ThrowsIfShowRequestNotFound() {
        ShowProposalDTO dto = mock(ShowProposalDTO.class);
        when(dto.getOriginatingShowRequestId()).thenReturn(4L);
        when(dto.getTotalNumberOfDrones()).thenReturn(1);
        when(showRequestRepo.ofIdentity(4L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                controller.createShowProposal(dto));
        assertTrue(ex.getMessage().contains("not found"));
    }

    @Test
    void testCreateShowProposal_ThrowsIfDTOInvalid() {
        ShowProposalDTO dto = mock(ShowProposalDTO.class);
        when(dto.getOriginatingShowRequestId()).thenReturn(null);
        when(dto.getTotalNumberOfDrones()).thenReturn(0);

        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class, () ->
                controller.createShowProposal(null));
        assertTrue(ex1.getMessage().contains("cannot be null"));

        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, () ->
                controller.createShowProposal(dto));
        assertTrue(ex2.getMessage().contains("Originating ShowRequest ID is required"));
    }
}