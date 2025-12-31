package com.tamara.interview.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MurabahaRequest {

    @NotBlank(message = "Customer identifier is required")
    @Size(min = 1, max = 100, message = "Customer identifier must be between 1 and 100 characters")
    private String customerId;

    @NotNull(message = "Commodity cost is required")
    @DecimalMin(value = "0.01", message = "Commodity cost must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Commodity cost must have at most 2 decimal places")
    private BigDecimal commodityCost;

    @NotBlank(message = "Commodity type is required")
    @Pattern(regexp = "^(electronics|fashion|home goods|travel|gold|oil|metals|wheat)$", 
             message = "Commodity type must be one of: electronics, fashion, home goods, travel, gold, oil, metals, wheat")
    private String commodityType;

    @NotNull(message = "Number of installments is required")
    @Min(value = 2, message = "Number of installments must be at least 2")
    @Max(value = 12, message = "Number of installments must be at most 12")
    private Integer numberOfInstallments;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "Purchase date is required")
    private LocalDate purchaseDate;

    private String promotionalCode;
}

