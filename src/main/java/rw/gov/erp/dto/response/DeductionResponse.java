package rw.gov.erp.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeductionResponse {
    private Long id;
    private String deductionName;
    private BigDecimal percentage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
