package com.shodrone.showProposalManagement.dto;

import eapli.framework.representations.dto.DTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for scheduled show information.
 * Contains the relevant details for customer representatives to view their scheduled shows.
 */
@DTO
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShowScheduleDTO {
    private Long proposalId;
    private String date;
    private String time;
    private String location;
    private Long duration;
    private int totalDrones;
    private String status;
}
