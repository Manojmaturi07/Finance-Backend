package com.financedashboard.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.financedashboard.dto.FinancialRecordResponseDto;
import com.financedashboard.dto.PagedResponseDto;
import com.financedashboard.service.FinancialRecordService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = FinancialRecordController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(FinancialRecordControllerTest.MethodSecurityImport.class)
class FinancialRecordControllerTest {

    @Configuration
    @EnableMethodSecurity
    static class MethodSecurityImport {}

    @Autowired private MockMvc mockMvc;

    @MockBean private FinancialRecordService financialRecordService;

    @Test
    @WithMockUser(roles = "VIEWER")
    void list_records_ok() throws Exception {
        when(financialRecordService.findAll(isNull(), isNull(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(
                        PagedResponseDto.<FinancialRecordResponseDto>builder()
                                .content(List.of())
                                .page(0)
                                .size(20)
                                .totalElements(0)
                                .totalPages(0)
                                .last(true)
                                .first(true)
                                .build());
        mockMvc.perform(get("/api/v1/records")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "VIEWER")
    void create_record_forbidden() throws Exception {
        String body =
                "{\"amount\":10,\"type\":\"INCOME\",\"category\":\"c\",\"recordDate\":\"2020-01-01\",\"userId\":1}";
        mockMvc.perform(
                        post("/api/v1/records")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                .andExpect(status().isForbidden());
    }
}
