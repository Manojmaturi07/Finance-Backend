package com.financedashboard.service;

import com.financedashboard.dto.CreateFinancialRecordRequestDto;
import com.financedashboard.dto.FinancialRecordResponseDto;
import com.financedashboard.dto.PagedResponseDto;
import com.financedashboard.dto.UpdateFinancialRecordRequestDto;
import com.financedashboard.config.CacheConfig;
import com.financedashboard.exception.ResourceNotFoundException;
import com.financedashboard.mapper.FinancialRecordMapper;
import com.financedashboard.model.FinancialRecord;
import com.financedashboard.model.TransactionType;
import com.financedashboard.model.User;
import com.financedashboard.repository.FinancialRecordRepository;
import com.financedashboard.repository.FinancialRecordSpecification;
import com.financedashboard.repository.UserRepository;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class FinancialRecordService {

    private final FinancialRecordRepository financialRecordRepository;
    private final UserRepository userRepository;
    private final FinancialRecordMapper financialRecordMapper;

    @Transactional(readOnly = true)
    public PagedResponseDto<FinancialRecordResponseDto> findAll(
            java.time.LocalDate dateFrom,
            java.time.LocalDate dateTo,
            String category,
            TransactionType type,
            Pageable pageable) {
        Specification<FinancialRecord> spec =
                FinancialRecordSpecification.build(dateFrom, dateTo, category, type);
        Page<FinancialRecord> page = financialRecordRepository.findAll(spec, pageable);
        return toPagedDto(page);
    }

    @Transactional(readOnly = true)
    public FinancialRecordResponseDto findById(Long id) {
        FinancialRecord entity =
                financialRecordRepository
                        .findByIdAndDeletedFalse(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Record not found with id: " + id));
        return financialRecordMapper.toDto(entity);
    }

    @Transactional
    @CacheEvict(cacheNames = CacheConfig.DASHBOARD_CACHE, allEntries = true)
    public FinancialRecordResponseDto create(CreateFinancialRecordRequestDto request) {
        User user =
                userRepository
                        .findById(request.getUserId())
                        .orElseThrow(
                                () ->
                                        new ResourceNotFoundException(
                                                "User not found with id: " + request.getUserId()));
        FinancialRecord record =
                FinancialRecord.builder()
                        .amount(request.getAmount())
                        .type(request.getType())
                        .category(normalizeCategory(request.getCategory()))
                        .recordDate(request.getRecordDate())
                        .notes(request.getNotes())
                        .user(user)
                        .deleted(false)
                        .build();
        FinancialRecord saved = financialRecordRepository.save(record);
        log.info(
                "Financial record created id={} userId={} type={} amount={}",
                saved.getId(),
                user.getId(),
                saved.getType(),
                saved.getAmount());
        return financialRecordMapper.toDto(saved);
    }

    @Transactional
    @CacheEvict(cacheNames = CacheConfig.DASHBOARD_CACHE, allEntries = true)
    public FinancialRecordResponseDto update(Long id, UpdateFinancialRecordRequestDto request) {
        FinancialRecord record =
                financialRecordRepository
                        .findByIdAndDeletedFalse(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Record not found with id: " + id));
        if (request.getAmount() != null) {
            record.setAmount(request.getAmount());
        }
        if (request.getType() != null) {
            record.setType(request.getType());
        }
        if (request.getCategory() != null) {
            record.setCategory(normalizeCategory(request.getCategory()));
        }
        if (request.getRecordDate() != null) {
            record.setRecordDate(request.getRecordDate());
        }
        if (request.getNotes() != null) {
            record.setNotes(request.getNotes());
        }
        if (request.getUserId() != null) {
            User user =
                    userRepository
                            .findById(request.getUserId())
                            .orElseThrow(
                                    () ->
                                            new ResourceNotFoundException(
                                                    "User not found with id: " + request.getUserId()));
            record.setUser(user);
        }
        FinancialRecord saved = financialRecordRepository.save(record);
        log.info("Financial record updated id={}", saved.getId());
        return financialRecordMapper.toDto(saved);
    }

    /** Soft-deletes the record (sets {@code deleted=true}); excluded from reads and dashboard SQL. */
    @Transactional
    @CacheEvict(cacheNames = CacheConfig.DASHBOARD_CACHE, allEntries = true)
    public void delete(Long id) {
        FinancialRecord record =
                financialRecordRepository
                        .findByIdAndDeletedFalse(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Record not found with id: " + id));
        record.setDeleted(true);
        financialRecordRepository.save(record);
        log.info("Financial record soft-deleted id={}", id);
    }

    @Transactional(readOnly = true)
    public List<FinancialRecordResponseDto> findRecent(int limit) {
        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(
                        0, Math.min(Math.max(limit, 1), 100), org.springframework.data.domain.Sort.by(
                                        org.springframework.data.domain.Sort.Direction.DESC, "recordDate")
                                .and(org.springframework.data.domain.Sort.by(
                                        org.springframework.data.domain.Sort.Direction.DESC, "id")));
        return financialRecordRepository
                .findAllByDeletedFalseOrderByRecordDateDescIdDesc(pageable)
                .getContent()
                .stream()
                .map(financialRecordMapper::toDto)
                .collect(Collectors.toList());
    }

    private String normalizeCategory(String category) {
        return category == null ? null : category.trim();
    }

    private PagedResponseDto<FinancialRecordResponseDto> toPagedDto(Page<FinancialRecord> page) {
        List<FinancialRecordResponseDto> content =
                page.getContent().stream()
                        .map(financialRecordMapper::toDto)
                        .collect(Collectors.toList());
        return PagedResponseDto.<FinancialRecordResponseDto>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .first(page.isFirst())
                .build();
    }
}
