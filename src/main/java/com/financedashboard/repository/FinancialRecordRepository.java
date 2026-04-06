package com.financedashboard.repository;

import com.financedashboard.model.FinancialRecord;
import com.financedashboard.model.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FinancialRecordRepository
        extends JpaRepository<FinancialRecord, Long>, JpaSpecificationExecutor<FinancialRecord> {

    Optional<FinancialRecord> findByIdAndDeletedFalse(Long id);

    boolean existsByIdAndDeletedFalse(Long id);

    @Query(
            "SELECT coalesce(sum(f.amount), 0) FROM FinancialRecord f WHERE f.deleted = false "
                    + "AND f.type = :type "
                    + "AND (:from IS NULL OR f.recordDate >= :from) "
                    + "AND (:to IS NULL OR f.recordDate <= :to)")
    BigDecimal sumAmountByTypeFiltered(
            @Param("type") TransactionType type,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    @Query(
            "SELECT f.category AS category, coalesce(sum(f.amount), 0) AS total FROM FinancialRecord f "
                    + "WHERE f.deleted = false "
                    + "AND (:from IS NULL OR f.recordDate >= :from) "
                    + "AND (:to IS NULL OR f.recordDate <= :to) "
                    + "GROUP BY f.category ORDER BY total DESC")
    List<CategoryTotalProjection> sumAmountGroupByCategoryFiltered(
            @Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query(
            "SELECT year(f.recordDate) AS year, month(f.recordDate) AS month, "
                    + "coalesce(sum(case when f.type = com.financedashboard.model.TransactionType.INCOME "
                    + "then f.amount else 0 end), 0) AS income, "
                    + "coalesce(sum(case when f.type = com.financedashboard.model.TransactionType.EXPENSE "
                    + "then f.amount else 0 end), 0) AS expense "
                    + "FROM FinancialRecord f "
                    + "WHERE f.deleted = false AND f.recordDate BETWEEN :start AND :end "
                    + "GROUP BY year(f.recordDate), month(f.recordDate) "
                    + "ORDER BY year(f.recordDate), month(f.recordDate)")
    List<MonthlyTrendProjection> monthlyTrendsBetween(
            @Param("start") LocalDate start, @Param("end") LocalDate end);

    Page<FinancialRecord> findAllByDeletedFalseOrderByRecordDateDescIdDesc(Pageable pageable);

    interface CategoryTotalProjection {
        String getCategory();

        BigDecimal getTotal();
    }

    interface MonthlyTrendProjection {
        int getYear();

        int getMonth();

        BigDecimal getIncome();

        BigDecimal getExpense();
    }
}
