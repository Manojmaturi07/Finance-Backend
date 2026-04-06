package com.financedashboard.dto;

import com.financedashboard.model.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
@Schema(description = "Partial update for a financial record (admin only)")
public class UpdateFinancialRecordRequestDto {

    @DecimalMin(value = "0.0001", inclusive = true, message = "Amount must be greater than zero")
    private BigDecimal amount;

    @Schema(allowableValues = {"INCOME", "EXPENSE"})
    private TransactionType type;

    @Size(max = 100)
    private String category;

    @PastOrPresent(message = "Record date must not be in the future")
    private LocalDate recordDate;

    @Size(max = 2000)
    private String notes;

    private Long userId;
}
