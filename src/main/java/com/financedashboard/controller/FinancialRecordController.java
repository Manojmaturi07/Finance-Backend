package com.financedashboard.controller;

import com.financedashboard.dto.CreateFinancialRecordRequestDto;
import com.financedashboard.dto.FinancialRecordResponseDto;
import com.financedashboard.dto.PagedResponseDto;
import com.financedashboard.dto.UpdateFinancialRecordRequestDto;
import com.financedashboard.model.TransactionType;
import com.financedashboard.service.FinancialRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/records")
@RequiredArgsConstructor
@Tag(
        name = "Financial records",
        description =
                "Income/expense records. Reads: VIEWER+; writes: ADMIN only. Delete performs a **soft delete** (row retained, hidden from queries).")
@SecurityRequirement(name = "bearerAuth")
public class FinancialRecordController {

    private final FinancialRecordService financialRecordService;

    @GetMapping
    @PreAuthorize("hasAnyRole('VIEWER', 'ANALYST', 'ADMIN')")
    @Operation(summary = "List records (paged)", description = "Non-deleted records only; supports filters and Spring Data sorting.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Page of records"),
        @ApiResponse(responseCode = "403", description = "Insufficient role")
    })
    public ResponseEntity<PagedResponseDto<FinancialRecordResponseDto>> list(
            @RequestParam(required = false) @Parameter(description = "Inclusive start date") LocalDate dateFrom,
            @RequestParam(required = false) @Parameter(description = "Inclusive end date") LocalDate dateTo,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) TransactionType type,
            @PageableDefault(size = 20, sort = "recordDate", direction = Sort.Direction.DESC)
                    Pageable pageable) {
        return ResponseEntity.ok(
                financialRecordService.findAll(dateFrom, dateTo, category, type, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('VIEWER', 'ANALYST', 'ADMIN')")
    @Operation(summary = "Get record by id")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Found"),
        @ApiResponse(responseCode = "404", description = "Not found or soft-deleted"),
        @ApiResponse(responseCode = "403", description = "Insufficient role")
    })
    public ResponseEntity<FinancialRecordResponseDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(financialRecordService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create record")
    @ApiResponses({
        @ApiResponse(
                responseCode = "201",
                description = "Created",
                content = @Content(schema = @Schema(implementation = FinancialRecordResponseDto.class))),
        @ApiResponse(responseCode = "400", description = "Validation error"),
        @ApiResponse(responseCode = "403", description = "Not an admin")
    })
    public ResponseEntity<FinancialRecordResponseDto> create(
            @Valid @RequestBody CreateFinancialRecordRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(financialRecordService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update record")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Updated"),
        @ApiResponse(responseCode = "404", description = "Not found"),
        @ApiResponse(responseCode = "403", description = "Not an admin")
    })
    public ResponseEntity<FinancialRecordResponseDto> update(
            @PathVariable Long id, @Valid @RequestBody UpdateFinancialRecordRequestDto request) {
        return ResponseEntity.ok(financialRecordService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Soft-delete record",
            description =
                    "Marks the record as deleted (`is_deleted=true`). It no longer appears in lists or dashboard aggregates.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Soft-deleted"),
        @ApiResponse(responseCode = "404", description = "Not found"),
        @ApiResponse(responseCode = "403", description = "Not an admin")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        financialRecordService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
