package rw.gov.erp.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageResponse {
    private Long id;
    private Long employeeId;
    private String employeeCode;
    private String employeeName;
    private String message;
    private Integer month;
    private Integer year;
    private LocalDateTime sentAt;
}
