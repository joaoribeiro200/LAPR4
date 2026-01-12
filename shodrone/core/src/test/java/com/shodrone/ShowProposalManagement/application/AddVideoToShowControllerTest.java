package com.shodrone.ShowProposalManagement.application;

import com.shodrone.showProposalManagement.application.AddVideoToShowController;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AddVideoToShowControllerTest {

    private AuthorizationService authz;
    private ShowProposalRepository repo;
    private AddVideoToShowController controller;
    private ShowProposal proposal;

    @BeforeEach
    void setUp() {
        authz = mock(AuthorizationService.class);
        repo = mock(ShowProposalRepository.class);
        proposal = mock(ShowProposal.class);
        controller = new AddVideoToShowController(authz, repo);
    }

    @Test
    void testAddVideoToShowProposal_Success() {
        when(repo.ofIdentity(1L)).thenReturn(Optional.of(proposal));
        when(repo.save(proposal)).thenReturn(proposal);

        controller.addVideoToShowProposal(1L, "http://video.com");

        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.CRM_COLLABORATOR, ShodroneRoles.POWER_USER);
        verify(proposal).setSimulationVideoLink("http://video.com");
        verify(repo).save(proposal);
    }

    @Test
    void testAddVideoToShowProposal_ProposalNotFound() {
        when(repo.ofIdentity(2L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> controller.addVideoToShowProposal(2L, "link"));
        assertEquals("Show Proposal not found.", ex.getMessage());
    }
}