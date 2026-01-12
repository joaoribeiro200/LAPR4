
package com.shodrone.ShowRequestMangement.DTO;

import eapli.framework.representations.dto.DTO;
import lombok.AllArgsConstructor;
import lombok.Data;

@DTO
@Data
@AllArgsConstructor
public class ShowRequestDTO {
    private String date;
    private String time;
    private String proposal;
    private String location;
    private String status;
    private Long duration;
    private String vatCostumer;
}
