package com.financedashboard.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.financedashboard.model.Role;
import com.financedashboard.model.TransactionType;
import com.financedashboard.model.User;
import com.financedashboard.repository.FinancialRecordRepository;
import com.financedashboard.repository.UserRepository;
import com.financedashboard.security.JwtTokenProvider;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FinancialRecordApiIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private FinancialRecordRepository financialRecordRepository;
    @Autowired private JwtTokenProvider jwtTokenProvider;
    @Autowired private ObjectMapper objectMapper;

    private User admin;
    private User viewer;

    @BeforeEach
    void setUp() {
        admin =
                userRepository.save(
                        User.builder()
                                .name("IT Admin")
                                .email("it-admin@example.com")
                                .password("{noop}pass")
                                .role(Role.ADMIN)
                                .isActive(true)
                                .build());
        viewer =
                userRepository.save(
                        User.builder()
                                .name("IT Viewer")
                                .email("it-viewer@example.com")
                                .password("{noop}pass")
                                .role(Role.VIEWER)
                                .isActive(true)
                                .build());
    }

    private String bearer(User u) {
        return "Bearer " + jwtTokenProvider.createToken(u.getId(), u.getEmail(), u.getRole());
    }

    @Test
    void list_records_viewer_ok() throws Exception {
        mockMvc.perform(
                        get("/api/v1/records")
                                .header("Authorization", bearer(viewer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void create_record_viewer_forbidden() throws Exception {
        Map<String, Object> body =
                Map.of(
                        "amount", new BigDecimal("10.00"),
                        "type", TransactionType.INCOME.name(),
                        "category", "Test",
                        "recordDate", LocalDate.now().toString(),
                        "userId", admin.getId());

        mockMvc.perform(
                        post("/api/v1/records")
                                .header("Authorization", bearer(viewer))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isForbidden());
    }

    @Test
    void create_record_admin_validationFutureDate() throws Exception {
        Map<String, Object> body =
                Map.of(
                        "amount", new BigDecimal("10.00"),
                        "type", TransactionType.INCOME.name(),
                        "category", "Test",
                        "recordDate", LocalDate.now().plusDays(1).toString(),
                        "userId", admin.getId());

        mockMvc.perform(
                        post("/api/v1/records")
                                .header("Authorization", bearer(admin))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").isArray())
                .andExpect(jsonPath("$.message").value(containsString("Validation")));
    }

    @Test
    void softDelete_admin_then_getNotFound() throws Exception {
        var rec =
                com.financedashboard.model.FinancialRecord.builder()
                        .amount(new BigDecimal("1.00"))
                        .type(TransactionType.INCOME)
                        .category("X")
                        .recordDate(LocalDate.now())
                        .user(admin)
                        .deleted(false)
                        .build();
        rec = financialRecordRepository.save(rec);
        Long id = rec.getId();

        mockMvc.perform(
                        delete("/api/v1/records/" + id).header("Authorization", bearer(admin)))
                .andExpect(status().isNoContent());

        mockMvc.perform(
                        get("/api/v1/records/" + id).header("Authorization", bearer(admin)))
                .andExpect(status().isNotFound());
    }
}
