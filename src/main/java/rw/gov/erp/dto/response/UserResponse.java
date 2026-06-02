package rw.gov.erp.dto.response;

import lombok.*;
import rw.gov.erp.enums.Role;
import rw.gov.erp.enums.UserStatus;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String email;
    private String fullName;
    private String employeeCode;
    private Role role;
    private UserStatus status;
    private LocalDateTime createdAt;
}
