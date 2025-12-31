package com.tamara.interview.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "murabaha_contracts", indexes = {
    @Index(name = "idx_contract_id", columnList = "contract_id"),
    @Index(name = "idx_customer_id_contracts", columnList = "customer_id"),
    @Index(name = "idx_purchase_date", columnList = "purchase_date")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MurabahaContract extends BaseEntity {

    @Column(name = "contract_id", nullable = false, unique = true, length = 50)
    private String contractId;

    @Column(name = "customer_id", nullable = false, length = 100)
    private String customerId;

    @Column(name = "commodity_type", nullable = false, length = 50)
    private String commodityType;

    @Column(name = "cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal cost;

    @Column(name = "margin_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal marginPercentage;

    @Column(name = "profit_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal profitAmount;

    @Column(name = "total_payable", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPayable;

    @Column(name = "number_of_installments", nullable = false)
    private Integer numberOfInstallments;

    @Column(name = "purchase_date", nullable = false)
    private LocalDate purchaseDate;

    @Column(name = "promotional_code", length = 50)
    private String promotionalCode;

    @Column(name = "contract_summary", length = 1000)
    private String contractSummary;

    @Column(name = "status", nullable = false, length = 50)
    private String status = "ACTIVE";
}

