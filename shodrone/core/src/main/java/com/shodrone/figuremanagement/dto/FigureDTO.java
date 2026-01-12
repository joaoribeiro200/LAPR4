package com.shodrone.figuremanagement.dto;

import com.shodrone.figuremanagement.domain.FigureCategory;
import com.shodrone.figuremanagement.domain.FigureStatus;
import eapli.framework.representations.dto.DTO;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@DTO
@Data
@AllArgsConstructor
public class FigureDTO {
    private Long figureId;
    private FigureCategory category;
    private FigureStatus status;
    private String description;
    private boolean isExclusive;
    private LocalDateTime createdOn;
    private LocalDateTime lastUpdatedOn;

}
