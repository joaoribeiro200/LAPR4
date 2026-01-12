package com.shodrone.showProposalManagement.application;

import com.shodrone.ShowRequestMangement.domain.ShowRequest;
import com.shodrone.customermanagement.domain.Customer;
import com.shodrone.customermanagement.repositories.CustomerRepository;
import com.shodrone.figuremanagement.domain.Figure;
import com.shodrone.showProposalManagement.domain.ShowProposal;
import com.shodrone.showProposalManagement.domain.ShowProposalFigure;
import com.shodrone.showProposalManagement.repository.ShowProposalRepository;
import eapli.framework.application.ApplicationService;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@ApplicationService
public class GenerateShowDescriptionService {
    private final ShowProposalRepository proposalRepo;
    private final CustomerRepository customerRepo;
    private final AuthorizationService authz;
    
    public GenerateShowDescriptionService(
            AuthorizationService authz,
            ShowProposalRepository proposalRepo,
            CustomerRepository customerRepo) {
        this.authz = authz;
        this.proposalRepo = proposalRepo;
        this.customerRepo = customerRepo;
    }

    public String generateShowDescription(Long proposalId) {
        authz.ensureAuthenticatedUserHasAnyOf(ShodroneRoles.DRONE_TECH, ShodroneRoles.POWER_USER);

        ShowProposal proposal = proposalRepo.ofIdentity(proposalId)
                .orElseThrow(() -> new IllegalArgumentException("Show proposal not found"));

        ShowRequest request = proposal.getOriginatingShowRequest();
        Customer customer = customerRepo.findByVATNumber(request.getVatCostumer())
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

        // Get current user (Drone Tech)
        SystemUser currentUser = authz.session().get().authenticatedUser();

        StringBuilder description = new StringBuilder();

        // Header
        description.append("Exmos. Senhores\n");
        description.append(customer.name()).append("\n");
        description.append(customer.address().toString()).append("\n");
        description.append("NIF: ").append(customer.vatNumber()).append("\n\n");

        // Reference
        description.append("Referência ").append(proposal.getId()).append(" / ")
                .append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append("\n");
        description.append("Proposta de Show\n\n");

        // Introduction
        description.append("A Shodrone tem o prazer de submeter à V/ apreciação uma proposta para execução de um show aéreo com drones, conforme descrição abaixo. ")
                .append("A Shodrone é uma empresa que dá prioridade à segurança, pelo que usa a mais avançada tecnologia de IA para apoiar o desenvolvimento dos seus shows, ")
                .append("sendo que todos os shows são prévia e cuidadosamente testados/simulados com a tecnologia AI-Test© antes de serem apresentados ao cliente. ");

        if (proposal.getSimulationVideoLink() != null && !proposal.getSimulationVideoLink().isEmpty()) {
            description.append("No link ").append(proposal.getSimulationVideoLink())
                    .append(" encontra-se um vídeo com a simulação do show proposto.\n\n");
        }

        // Insurance info (placeholder - should be calculated based on show complexity)
        description.append("Com a aplicação do AI-Test©, um exclusivo da Shodrone, temos a confiança de oferecer um seguro de responsabilidade civil no valor de ")
                .append("€1,000,000.00 para o show. Os dados detalhados do show são apresentados em anexo.\n\n");

        // Closing
        description.append("Estando certos que seremos alvo da V/ preferência.\n\n");
        description.append("Subscrevemo-nos ao dispor.\n\n");
        description.append("Melhores cumprimentos,\n\n");
        description.append(currentUser.name().toString()).append("\n");
        description.append("Drone Tech\n\n");

        // Page break
        description.append("\n---\n\n");

        // Annex
        description.append("Anexo – Detalhes do Show ").append(proposal.getId()).append("\n\n");
        description.append("Local de realização – ").append(request.getLocation()).append("\n");
        description.append("Data – ").append(request.getDate()).append("\n");
        description.append("Hora – ").append(request.getTime()).append("\n");
        description.append("Duração – ").append(request.getDuration()).append(" minutos\n\n");

        // Drone list
        description.append("#Lista de drones utilizados\n");
        proposal.getProposedDroneModels().forEach(config -> {
            description.append(config.getDroneModel().getModelName())
                    .append(" – ")
                    .append(config.getQuantity())
                    .append(" unidades.\n");
        });
        description.append("\n");

        // Figure list
        description.append("#Lista de figuras\n");
        List<ShowProposalFigure> figures = proposal.getConfiguredFigures();
        for (int i = 0; i < figures.size(); i++) {
            ShowProposalFigure spf = figures.get(i);
            Figure figure = spf.getFigure();
            description.append(i + 1)
                    .append(" – ")
                    .append(figure.getDescription())
                    .append("\n");
        }

        return description.toString();
    }

    public void saveShowDescription(Long proposalId, String outputPath) throws IOException {
        String description = generateShowDescription(proposalId);

        // Create directory if it doesn't exist
        Path directory = Paths.get(outputPath).getParent();
        if (directory != null) {
            Files.createDirectories(directory);
        }

        // Write to file
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath))) {
            writer.write(description);
        }
    }
}