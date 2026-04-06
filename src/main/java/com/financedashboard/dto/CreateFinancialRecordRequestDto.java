package com.financedashboard.dto;

import com.financedashboard.model.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
@Schema(description = "Payload to create a financial record (admin only)")
public class CreateFinancialRecordRequestDto {

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.0001", inclusive = true, message = "Amount must be greater than zero")
    @Schema(description = "Strictly positive amount", example = "99.50")
    private BigDecimal amount;

    @NotNull(message = "Type is required")
    @Schema(allowableValues = {"INCOME", "EXPENSE"})
    private TransactionType type;

    @NotBlank(message = "Category is required")
    @Size(max = 100)
    private String category;

    @NotNull(message = "Date is required")
    @PastOrPresent(message = "Record date must not be in the future")
    private LocalDate recordDate;

    @Size(max = 2000)
    private String notes;

    @NotNull(message = "User ID is required")
    private Long userId;
}
