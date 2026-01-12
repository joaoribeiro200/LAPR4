package com.shodrone.ShowProposalManagement.application;

import com.shodrone.ShowRequestMangement.domain.ShowRequest;
import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.domain.valueobjects.Address;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import com.shodrone.customermanagement.repositories.CustomerRepository;
import com.shodrone.showProposalManagement.application.GenerateShowDescriptionController;
import com.shodrone.showProposalManagement.application.GenerateShowDescriptionService;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.enums.ProposalStatus;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GenerateShowDescriptionControllerTest {

    @Mock
    private ShowProposalRepository proposalRepo;

    @Mock
    private AuthorizationService authz;

    @Mock
    private CustomerRepository customerRepo;

    @Mock
    private GenerateShowDescriptionService service;

    private GenerateShowDescriptionController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new GenerateShowDescriptionController(authz, proposalRepo, service);

    }

    @Test
    void listAcceptedProposals_Success() {
        // Arrange
        ShowProposal proposal1 = mock(ShowProposal.class);
        ShowProposal proposal2 = mock(ShowProposal.class);
        when(proposalRepo.findByStatus(ProposalStatus.SCHEDULED))
                .thenReturn(Arrays.asList(proposal1, proposal2));

        // Act
        List<ShowProposal> result = controller.listAcceptedProposals();

        // Assert
        assertEquals(2, result.size());
        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.DRONE_TECH, ShodroneRoles.POWER_USER);
    }

    @Test
    void saveShowDescription_Success() throws IOException {
        // Arrange
        Long proposalId = 1L;
        String outputPath = "test/path/description.txt";

        // Act
        controller.saveShowDescription(proposalId, outputPath);

        // Assert
        verify(service).saveShowDescription(proposalId, outputPath);
    }

    @Test
    void saveShowDescription_IOException() throws IOException {
        // Arrange
        Long proposalId = 1L;
        String outputPath = "test/path/description.txt";
        doThrow(new IOException("Test error")).when(service).saveShowDescription(proposalId, outputPath);

        // Act & Assert
        assertThrows(IOException.class, () -> controller.saveShowDescription(proposalId, outputPath));
    }

    @Test
    void ensureAuthenticatedUserHasAnyOf_Success() {
        // Arrange
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(any(), any());
        // Act
        controller.listAcceptedProposals();

        // Assert
        verify(authz).ensureAuthenticatedUserHasAnyOf(ShodroneRoles.DRONE_TECH, ShodroneRoles.POWER_USER);
    }
} 