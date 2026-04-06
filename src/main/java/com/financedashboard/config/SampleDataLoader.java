package com.financedashboard.config;

import com.financedashboard.model.FinancialRecord;
import com.financedashboard.model.Role;
import com.financedashboard.model.TransactionType;
import com.financedashboard.model.User;
import com.financedashboard.repository.FinancialRecordRepository;
import com.financedashboard.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Seeds demo users and sample financial records when the database is empty.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SampleDataLoader implements ApplicationRunner {

    private final UserRepository userRepository;
    private final FinancialRecordRepository financialRecordRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            log.debug("Skipping sample data: users already exist");
            return;
        }

        User admin =
                userRepository.save(
                        User.builder()
                                .name("Admin User")
                                .email("admin@example.com")
                                .password(passwordEncoder.encode("Admin123!"))
                                .role(Role.ADMIN)
                                .isActive(true)
                                .build());
        User analyst =
                userRepository.save(
                        User.builder()
                                .name("Analyst User")
                                .email("analyst@example.com")
                                .password(passwordEncoder.encode("Analyst123!"))
                                .role(Role.ANALYST)
                                .isActive(true)
                                .build());
        User viewer =
                userRepository.save(
                        User.builder()
                                .name("Viewer User")
                                .email("viewer@example.com")
                                .password(passwordEncoder.encode("Viewer123!"))
                                .role(Role.VIEWER)
                                .isActive(true)
                                .build());

        LocalDate today = LocalDate.now();
        financialRecordRepository.save(
                FinancialRecord.builder()
                        .amount(new BigDecimal("5000.00"))
                        .type(TransactionType.INCOME)
                        .category("Salary")
                        .recordDate(today.withDayOfMonth(1))
                        .notes("Monthly salary")
                        .user(admin)
                        .build());
        financialRecordRepository.save(
                FinancialRecord.builder()
                        .amount(new BigDecimal("120.50"))
                        .type(TransactionType.EXPENSE)
                        .category("Utilities")
                        .recordDate(today.withDayOfMonth(5))
                        .notes("Electricity")
                        .user(admin)
                        .build());
        financialRecordRepository.save(
                FinancialRecord.builder()
                        .amount(new BigDecimal("45.00"))
                        .type(TransactionType.EXPENSE)
                        .category("Food")
                        .recordDate(today.withDayOfMonth(8))
                        .notes("Groceries")
                        .user(analyst)
                        .build());
        financialRecordRepository.save(
                FinancialRecord.builder()
                        .amount(new BigDecimal("800.00"))
                        .type(TransactionType.INCOME)
                        .category("Consulting")
                        .recordDate(today.minusMonths(1).withDayOfMonth(15))
                        .notes("Side project")
                        .user(analyst)
                        .build());

        log.info(
                "Loaded sample users: admin@example.com, analyst@example.com, viewer@example.com "
                        + "(see README for default passwords)");
    }
}
