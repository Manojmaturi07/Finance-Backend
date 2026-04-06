package com.financedashboard.dto;

import com.financedashboard.model.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Financial record with audit metadata")
public class FinancialRecordResponseDto {

    private Long id;
    private BigDecimal amount;
    private TransactionType type;
    private String category;
    private LocalDate recordDate;
    private String notes;
    private Long userId;

    @Schema(description = "Creation time (UTC)")
    private Instant createdAt;

    @Schema(description = "Last update time (UTC)")
    private Instant updatedAt;

    @Schema(description = "Principal email when the row was created (if authenticated)")
    private String createdBy;
}
