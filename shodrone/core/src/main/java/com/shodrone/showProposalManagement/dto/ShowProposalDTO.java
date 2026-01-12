package com.shodrone.showProposalManagement.dto;

import eapli.framework.representations.dto.DTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for creating a new Show Proposal.
 * Carries data from the presentation layer to the application layer for US310.
 */
@DTO
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShowProposalDTO {
    /**
     * The unique identifier of the originating ShowRequest.
     * This request must exist in the system.
     */
    private Long originatingShowRequestId;
    /**
     * The total number of drones planned for this show proposal.
     * Must be a positive integer.
     */
    private int totalNumberOfDrones;

}