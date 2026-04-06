package com.financedashboard.repository;

import com.financedashboard.model.FinancialRecord;
import com.financedashboard.model.TransactionType;
import java.time.LocalDate;
import org.springframework.data.jpa.domain.Specification;

public final class FinancialRecordSpecification {

    private FinancialRecordSpecification() {}

    public static Specification<FinancialRecord> hasCategory(String category) {
        return (root, query, cb) ->
                category == null || category.isBlank()
                        ? cb.conjunction()
                        : cb.equal(cb.lower(root.get("category")), category.trim().toLowerCase());
    }

    public static Specification<FinancialRecord> hasType(TransactionType type) {
        return (root, query, cb) -> type == null ? cb.conjunction() : cb.equal(root.get("type"), type);
    }

    public static Specification<FinancialRecord> recordDateFrom(LocalDate from) {
        return (root, query, cb) ->
                from == null ? cb.conjunction() : cb.greaterThanOrEqualTo(root.get("recordDate"), from);
    }

    public static Specification<FinancialRecord> recordDateTo(LocalDate to) {
        return (root, query, cb) ->
                to == null ? cb.conjunction() : cb.lessThanOrEqualTo(root.get("recordDate"), to);
    }

    public static Specification<FinancialRecord> notDeleted() {
        return (root, query, cb) -> cb.isFalse(root.get("deleted"));
    }

    public static Specification<FinancialRecord> build(
            LocalDate dateFrom, LocalDate dateTo, String category, TransactionType type) {
        Specification<FinancialRecord> spec = notDeleted();
        spec = spec.and(recordDateFrom(dateFrom));
        spec = spec.and(recordDateTo(dateTo));
        spec = spec.and(hasCategory(category));
        spec = spec.and(hasType(type));
        return spec;
    }
}
