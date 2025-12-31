package com.tamara.interview.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Digits;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MurabahaResponse {
    
    private String repaymentPlanId;
    
    private String customerId;
    
    @Digits(integer = 10, fraction = 2)
    private BigDecimal originalCommodityCost;
    
    @Digits(integer = 5, fraction = 2)
    private BigDecimal finalProfitMarginPercentage;
    
    @Digits(integer = 10, fraction = 2)
    private BigDecimal calculatedProfitAmount;
    
    @Digits(integer = 10, fraction = 2)
    private BigDecimal totalAmountPayable;
    
    @Digits(integer = 10, fraction = 2)
    private BigDecimal baseInstallmentAmount;
    
    private List<InstallmentSchedule> repaymentSchedule;
    
    private String contractSummary;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate purchaseDate;
}

