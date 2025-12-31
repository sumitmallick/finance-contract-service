package com.tamara.interview.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tamara.interview.dto.MurabahaRequest;
import com.tamara.interview.dto.MurabahaResponse;
import com.tamara.interview.service.MurabahaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("MurabahaController Unit Tests")
class MurabahaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MurabahaService murabahaService;

    @Autowired
    private ObjectMapper objectMapper;

    private MurabahaRequest createValidRequest() {
        MurabahaRequest request = new MurabahaRequest();
        request.setCustomerId("CUST001");
        request.setCommodityCost(new BigDecimal("1000.00"));
        request.setCommodityType("electronics");
        request.setNumberOfInstallments(6);
        request.setPurchaseDate(LocalDate.of(2024, 1, 15));
        return request;
    }

    @Test
    @DisplayName("POST /api/v1/murabaha/repayment-plan - Should create repayment plan successfully")
    void createRepaymentPlan_ValidRequest_ReturnsCreated() throws Exception {
        // Given
        MurabahaRequest request = createValidRequest();
        MurabahaResponse response = MurabahaResponse.builder()
                .repaymentPlanId("RP-12345678")
                .customerId("CUST001")
                .originalCommodityCost(new BigDecimal("1000.00"))
                .finalProfitMarginPercentage(new BigDecimal("12.00"))
                .calculatedProfitAmount(new BigDecimal("120.00"))
                .totalAmountPayable(new BigDecimal("1120.00"))
                .baseInstallmentAmount(new BigDecimal("186.67"))
                .build();

        when(murabahaService.createRepaymentPlan(any(MurabahaRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/v1/murabaha/repayment-plan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Repayment plan created successfully"))
                .andExpect(jsonPath("$.data.repaymentPlanId").value("RP-12345678"))
                .andExpect(jsonPath("$.data.customerId").value("CUST001"));
    }

    @Test
    @DisplayName("POST /api/v1/murabaha/repayment-plan - Should return 400 for invalid commodity cost")
    void createRepaymentPlan_InvalidCost_ReturnsBadRequest() throws Exception {
        // Given
        MurabahaRequest request = createValidRequest();
        request.setCommodityCost(BigDecimal.ZERO);

        // When & Then
        mockMvc.perform(post("/api/v1/murabaha/repayment-plan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/murabaha/repayment-plan - Should return 400 for invalid installment count")
    void createRepaymentPlan_InvalidInstallments_ReturnsBadRequest() throws Exception {
        // Given
        MurabahaRequest request = createValidRequest();
        request.setNumberOfInstallments(1);

        // When & Then
        mockMvc.perform(post("/api/v1/murabaha/repayment-plan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/murabaha/repayment-plan - Should return 400 for invalid commodity type")
    void createRepaymentPlan_InvalidCommodityType_ReturnsBadRequest() throws Exception {
        // Given
        MurabahaRequest request = createValidRequest();
        request.setCommodityType("invalid_type");

        // When & Then
        mockMvc.perform(post("/api/v1/murabaha/repayment-plan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/murabaha/repayment-plan - Should return 400 for missing required fields")
    void createRepaymentPlan_MissingFields_ReturnsBadRequest() throws Exception {
        // Given
        MurabahaRequest request = new MurabahaRequest();
        // Missing required fields

        // When & Then
        mockMvc.perform(post("/api/v1/murabaha/repayment-plan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}

