package com.shodrone.figuremanagement.dto;

import eapli.framework.representations.dto.DTO;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@DTO
@Data
@AllArgsConstructor
public class FigureCategoryDTO {
    private String id;
    private String name;
    private String status;
    private LocalDateTime createdOn;
    private LocalDateTime lastUpdatedOn;
}
