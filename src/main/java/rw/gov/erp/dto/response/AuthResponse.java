package rw.gov.erp.dto.response;

import lombok.*;
import rw.gov.erp.enums.Role;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String tokenType;
    private Long userId;
    private String email;
    private String fullName;
    private Role role;
    private String employeeCode;
}
