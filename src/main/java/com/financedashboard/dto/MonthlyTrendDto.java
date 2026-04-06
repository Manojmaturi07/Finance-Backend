package com.financedashboard.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyTrendDto {

    private int year;
    private int month;
    private BigDecimal income;
    private BigDecimal expense;
    private BigDecimal net;
}
