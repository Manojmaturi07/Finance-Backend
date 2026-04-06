package com.financedashboard.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.financedashboard.dto.CreateFinancialRecordRequestDto;
import com.financedashboard.dto.FinancialRecordResponseDto;
import com.financedashboard.dto.UpdateFinancialRecordRequestDto;
import com.financedashboard.exception.ResourceNotFoundException;
import com.financedashboard.mapper.FinancialRecordMapper;
import com.financedashboard.model.FinancialRecord;
import com.financedashboard.model.Role;
import com.financedashboard.model.TransactionType;
import com.financedashboard.model.User;
import com.financedashboard.repository.FinancialRecordRepository;
import com.financedashboard.repository.UserRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class FinancialRecordServiceTest {

    @Mock private FinancialRecordRepository financialRecordRepository;
    @Mock private UserRepository userRepository;
    @Mock private FinancialRecordMapper financialRecordMapper;

    @InjectMocks private FinancialRecordService financialRecordService;

    private User owner;
    private FinancialRecord record;

    @BeforeEach
    void setUp() {
        owner =
                User.builder()
                        .id(1L)
                        .name("Owner")
                        .email("owner@example.com")
                        .password("x")
                        .role(Role.ADMIN)
                        .isActive(true)
                        .build();
        record =
                FinancialRecord.builder()
                        .id(10L)
                        .amount(new BigDecimal("100.00"))
                        .type(TransactionType.INCOME)
                        .category("Salary")
                        .recordDate(LocalDate.now())
                        .notes(null)
                        .user(owner)
                        .deleted(false)
                        .build();
        record.setCreatedAt(Instant.parse("2025-01-01T00:00:00Z"));
        record.setUpdatedAt(Instant.parse("2025-01-01T00:00:00Z"));
    }

    @Test
    void findById_notFound_throws() {
        when(financialRecordRepository.findByIdAndDeletedFalse(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> financialRecordService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void create_persistsAndReturnsDto() {
        CreateFinancialRecordRequestDto req = new CreateFinancialRecordRequestDto();
        req.setUserId(1L);
        req.setAmount(new BigDecimal("50.00"));
        req.setType(TransactionType.EXPENSE);
        req.setCategory("Food");
        req.setRecordDate(LocalDate.now());
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(financialRecordRepository.save(any(FinancialRecord.class)))
                .thenAnswer(
                        inv -> {
                            FinancialRecord r = inv.getArgument(0);
                            r.setId(20L);
                            return r;
                        });
        FinancialRecordResponseDto dto =
                FinancialRecordResponseDto.builder().id(20L).amount(req.getAmount()).build();
        when(financialRecordMapper.toDto(any(FinancialRecord.class))).thenReturn(dto);

        FinancialRecordResponseDto result = financialRecordService.create(req);

        assertThat(result.getId()).isEqualTo(20L);
        verify(financialRecordRepository).save(any(FinancialRecord.class));
    }

    @Test
    void delete_softDeletes() {
        when(financialRecordRepository.findByIdAndDeletedFalse(10L)).thenReturn(Optional.of(record));
        when(financialRecordRepository.save(any(FinancialRecord.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        financialRecordService.delete(10L);

        assertThat(record.isDeleted()).isTrue();
        verify(financialRecordRepository).save(record);
    }

    @Test
    void findAll_usesSpecification() {
        Pageable pageable = PageRequest.of(0, 10);
        when(financialRecordRepository.findAll(
                        ArgumentMatchers.<Specification<FinancialRecord>>any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(java.util.List.of(record), pageable, 1));
        when(financialRecordMapper.toDto(record))
                .thenReturn(FinancialRecordResponseDto.builder().id(10L).build());

        var page = financialRecordService.findAll(null, null, null, null, pageable);

        assertThat(page.getContent()).hasSize(1);
    }

    @Test
    void update_notFound_throws() {
        when(financialRecordRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> financialRecordService.update(1L, new UpdateFinancialRecordRequestDto()))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
