package com.financedashboard.mapper;

import com.financedashboard.dto.FinancialRecordResponseDto;
import com.financedashboard.model.FinancialRecord;
import org.springframework.stereotype.Component;

@Component
public class FinancialRecordMapper {

    public FinancialRecordResponseDto toDto(FinancialRecord r) {
        return FinancialRecordResponseDto.builder()
                .id(r.getId())
                .amount(r.getAmount())
                .type(r.getType())
                .category(r.getCategory())
                .recordDate(r.getRecordDate())
                .notes(r.getNotes())
                .userId(r.getUser().getId())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .createdBy(r.getCreatedBy())
                .build();
    }
}
