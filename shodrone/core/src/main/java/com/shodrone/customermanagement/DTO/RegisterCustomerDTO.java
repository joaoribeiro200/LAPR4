package com.shodrone.customermanagement.DTO;
import com.shodrone.customermanagement.domain.enums.CustomerStatus;
import eapli.framework.representations.dto.DTO;
import lombok.Data;
/**
 * Data Transfer Object for registering a new Customer and its initial representative.
 * Carries data from the presentation layer to the application layer.
 */
@DTO
@Data // Lombok annotation for getters, setters, equals, hashCode, toString
public class RegisterCustomerDTO {
    // Customer details
    private String vatNumber;
    private String customerName;
    private String customerAddress;
    private CustomerStatus customerStatus;
    // Initial Representative details (for the automatically created user)
    private String representativeUserName;
    private String representativeEmail; // This will be the SystemUser's username
    private String representativeName;
    private String representativePhoneNumber;
    // Placeholder - in a real app, this would be handled securely (e.g., system-generated, password reset flow)
    private String representativePassword; // Or indicate this is system generated
    private String representativePosition;
}