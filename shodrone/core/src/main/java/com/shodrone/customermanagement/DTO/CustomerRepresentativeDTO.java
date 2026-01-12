package com.shodrone.customermanagement.DTO;

import eapli.framework.representations.dto.DTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@DTO
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerRepresentativeDTO {
    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private String position;
    private String status;
    private String username;
}