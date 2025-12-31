package com.tamara.interview.controller;

import com.tamara.interview.dto.ApiResponse;
import com.tamara.interview.dto.PromoCodeRequest;
import com.tamara.interview.model.PromoCode;
import com.tamara.interview.service.PromoCodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/promo-codes")
@RequiredArgsConstructor
@Tag(name = "Promo Code Management", description = "API for managing promotional codes")
public class PromoCodeController {

    private final PromoCodeService promoCodeService;

    @PostMapping
    @Operation(summary = "Create a new promotional code", 
               description = "Creates a custom promotional code with discount percentage and margin floor")
    public ResponseEntity<ApiResponse<PromoCode>> createPromoCode(@Valid @RequestBody PromoCodeRequest request) {
        log.info("POST /api/v1/promo-codes - Creating promo code: {}", request.getCode());
        
        PromoCode promoCode = new PromoCode();
        promoCode.setCode(request.getCode());
        promoCode.setDescription(request.getDescription());
        promoCode.setDiscountPercentage(request.getDiscountPercentage());
        promoCode.setMinimumMarginFloor(request.getMinimumMarginFloor());
        promoCode.setValidFrom(request.getValidFrom());
        promoCode.setValidUntil(request.getValidUntil());
        promoCode.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);
        promoCode.setUsageLimit(request.getUsageLimit());
        promoCode.setCreatedBy(request.getCreatedBy());
        
        PromoCode created = promoCodeService.createPromoCode(promoCode);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Promo code created successfully", created));
    }

    @GetMapping("/{code}")
    @Operation(summary = "Get promo code by code", description = "Retrieves a promotional code by its code")
    public ResponseEntity<ApiResponse<PromoCode>> getPromoCode(@PathVariable String code) {
        log.info("GET /api/v1/promo-codes/{}", code);
        PromoCode promoCode = promoCodeService.findByCode(code);
        return ResponseEntity.ok(ApiResponse.success(promoCode));
    }

    @GetMapping
    @Operation(summary = "Get all active promo codes", description = "Retrieves all active promotional codes")
    public ResponseEntity<ApiResponse<List<PromoCode>>> getAllActivePromoCodes() {
        log.info("GET /api/v1/promo-codes");
        List<PromoCode> promoCodes = promoCodeService.findAllActive();
        return ResponseEntity.ok(ApiResponse.success(promoCodes));
    }

    @PutMapping("/{code}")
    @Operation(summary = "Update promo code", description = "Updates an existing promotional code")
    public ResponseEntity<ApiResponse<PromoCode>> updatePromoCode(
            @PathVariable String code,
            @Valid @RequestBody PromoCodeRequest request) {
        log.info("PUT /api/v1/promo-codes/{}", code);
        
        PromoCode updatedPromoCode = new PromoCode();
        updatedPromoCode.setDescription(request.getDescription());
        updatedPromoCode.setDiscountPercentage(request.getDiscountPercentage());
        updatedPromoCode.setMinimumMarginFloor(request.getMinimumMarginFloor());
        updatedPromoCode.setValidFrom(request.getValidFrom());
        updatedPromoCode.setValidUntil(request.getValidUntil());
        updatedPromoCode.setIsActive(request.getIsActive());
        updatedPromoCode.setUsageLimit(request.getUsageLimit());
        
        PromoCode updated = promoCodeService.updatePromoCode(code, updatedPromoCode);
        return ResponseEntity.ok(ApiResponse.success("Promo code updated successfully", updated));
    }

    @DeleteMapping("/{code}")
    @Operation(summary = "Deactivate promo code", description = "Deactivates a promotional code")
    public ResponseEntity<ApiResponse<Void>> deactivatePromoCode(@PathVariable String code) {
        log.info("DELETE /api/v1/promo-codes/{}", code);
        promoCodeService.deactivatePromoCode(code);
        return ResponseEntity.ok(ApiResponse.success("Promo code deactivated successfully", null));
    }
}

