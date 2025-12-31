package com.tamara.interview.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "repayment_plans", indexes = {
    @Index(name = "idx_customer_id", columnList = "customer_id"),
    @Index(name = "idx_repayment_plan_id", columnList = "repayment_plan_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RepaymentPlan extends BaseEntity {

    @Column(name = "repayment_plan_id", nullable = false, unique = true, length = 50)
    private String repaymentPlanId;

    @Column(name = "customer_id", nullable = false, length = 100)
    private String customerId;

    @Column(name = "commodity_type", nullable = false, length = 50)
    private String commodityType;

    @Column(name = "original_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal originalCost;

    @Column(name = "final_profit_margin_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal finalProfitMarginPercentage;

    @Column(name = "calculated_profit_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal calculatedProfitAmount;

    @Column(name = "total_amount_payable", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmountPayable;

    @Column(name = "base_installment_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal baseInstallmentAmount;

    @Column(name = "number_of_installments", nullable = false)
    private Integer numberOfInstallments;

    @Column(name = "purchase_date", nullable = false)
    private LocalDate purchaseDate;

    @Column(name = "promotional_code", length = 20)
    private String promotionalCode;

    @Column(name = "contract_summary", length = 1000)
    private String contractSummary;
}

