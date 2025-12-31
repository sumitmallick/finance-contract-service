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
public class PromoCodeRequest {

    @NotBlank(message = "Promo code is required")
    @Size(min = 1, max = 50, message = "Promo code must be between 1 and 50 characters")
    private String code;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @NotNull(message = "Discount percentage is required")
    @DecimalMin(value = "0.01", message = "Discount percentage must be greater than 0")
    @DecimalMax(value = "100.00", message = "Discount percentage must be at most 100")
    @Digits(integer = 3, fraction = 2, message = "Discount percentage must have at most 2 decimal places")
    private BigDecimal discountPercentage;

    @DecimalMin(value = "5.00", message = "Minimum margin floor must be at least 5%")
    @Digits(integer = 3, fraction = 2, message = "Minimum margin floor must have at most 2 decimal places")
    private BigDecimal minimumMarginFloor;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate validFrom;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate validUntil;

    private Boolean isActive;

    @Min(value = 1, message = "Usage limit must be at least 1")
    private Integer usageLimit;

    private String createdBy;
}

