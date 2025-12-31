package com.tamara.interview.service;

import com.tamara.interview.exception.BusinessException;
import com.tamara.interview.exception.ResourceNotFoundException;
import com.tamara.interview.model.PromoCode;
import com.tamara.interview.repository.PromoCodeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PromoCodeService {

    private static final BigDecimal MIN_MARGIN_FLOOR = new BigDecimal("5.00");
    private final PromoCodeRepository promoCodeRepository;

    public PromoCode createPromoCode(PromoCode promoCode) {
        log.info("Creating promo code: {}", promoCode.getCode());

        // Validate code doesn't exist
        if (promoCodeRepository.existsByCode(promoCode.getCode())) {
            throw new BusinessException(
                String.format("Promo code '%s' already exists", promoCode.getCode()),
                "DUPLICATE_PROMO_CODE"
            );
        }

        // Validate discount percentage
        if (promoCode.getDiscountPercentage() == null ||
            promoCode.getDiscountPercentage().compareTo(BigDecimal.ZERO) <= 0 ||
            promoCode.getDiscountPercentage().compareTo(new BigDecimal("100")) > 0) {
            throw new BusinessException(
                "Discount percentage must be between 0 and 100",
                "INVALID_DISCOUNT_PERCENTAGE"
            );
        }

        // Validate minimum margin floor
        if (promoCode.getMinimumMarginFloor() == null ||
            promoCode.getMinimumMarginFloor().compareTo(MIN_MARGIN_FLOOR) < 0) {
            promoCode.setMinimumMarginFloor(MIN_MARGIN_FLOOR);
            log.warn("Minimum margin floor adjusted to 5% for promo code: {}", promoCode.getCode());
        }

        // Set default validFrom if not provided
        if (promoCode.getValidFrom() == null) {
            promoCode.setValidFrom(LocalDate.now());
        }

        // Validate dates
        if (promoCode.getValidUntil() != null &&
            promoCode.getValidUntil().isBefore(promoCode.getValidFrom())) {
            throw new BusinessException(
                "Valid until date must be after valid from date",
                "INVALID_DATE_RANGE"
            );
        }

        // Initialize usage count
        if (promoCode.getUsageCount() == null) {
            promoCode.setUsageCount(0);
        }

        return promoCodeRepository.save(promoCode);
    }

    public PromoCode findByCode(String code) {
        return promoCodeRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("PromoCode", code));
    }

    public PromoCode findValidPromoCode(String code) {
        return promoCodeRepository.findValidPromoCode(code, LocalDate.now())
                .orElseThrow(() -> new BusinessException(
                    String.format("Invalid or expired promotional code: %s", code),
                    "INVALID_PROMO_CODE"
                ));
    }

    public List<PromoCode> findAllActive() {
        List<PromoCode> all = new java.util.ArrayList<>();
        promoCodeRepository.findAll().forEach(all::add);
        return all.stream()
                .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
                .toList();
    }

    public PromoCode updatePromoCode(String code, PromoCode updatedPromoCode) {
        log.info("Updating promo code: {}", code);

        PromoCode existing = findByCode(code);

        if (updatedPromoCode.getDescription() != null) {
            existing.setDescription(updatedPromoCode.getDescription());
        }

        if (updatedPromoCode.getDiscountPercentage() != null) {
            if (updatedPromoCode.getDiscountPercentage().compareTo(BigDecimal.ZERO) <= 0 ||
                updatedPromoCode.getDiscountPercentage().compareTo(new BigDecimal("100")) > 0) {
                throw new BusinessException(
                    "Discount percentage must be between 0 and 100",
                    "INVALID_DISCOUNT_PERCENTAGE"
                );
            }
            existing.setDiscountPercentage(updatedPromoCode.getDiscountPercentage());
        }

        if (updatedPromoCode.getMinimumMarginFloor() != null) {
            if (updatedPromoCode.getMinimumMarginFloor().compareTo(MIN_MARGIN_FLOOR) < 0) {
                throw new BusinessException(
                    String.format("Minimum margin floor cannot be less than %s%%", MIN_MARGIN_FLOOR),
                    "INVALID_MARGIN_FLOOR"
                );
            }
            existing.setMinimumMarginFloor(updatedPromoCode.getMinimumMarginFloor());
        }

        if (updatedPromoCode.getValidFrom() != null) {
            existing.setValidFrom(updatedPromoCode.getValidFrom());
        }

        if (updatedPromoCode.getValidUntil() != null) {
            if (updatedPromoCode.getValidUntil().isBefore(existing.getValidFrom())) {
                throw new BusinessException(
                    "Valid until date must be after valid from date",
                    "INVALID_DATE_RANGE"
                );
            }
            existing.setValidUntil(updatedPromoCode.getValidUntil());
        }

        if (updatedPromoCode.getIsActive() != null) {
            existing.setIsActive(updatedPromoCode.getIsActive());
        }

        if (updatedPromoCode.getUsageLimit() != null) {
            existing.setUsageLimit(updatedPromoCode.getUsageLimit());
        }

        return promoCodeRepository.save(existing);
    }

    public void incrementUsageCount(String code) {
        PromoCode promoCode = findByCode(code);
        promoCode.setUsageCount(promoCode.getUsageCount() + 1);
        promoCodeRepository.save(promoCode);
    }

    public void deactivatePromoCode(String code) {
        log.info("Deactivating promo code: {}", code);
        PromoCode promoCode = findByCode(code);
        promoCode.setIsActive(false);
        promoCodeRepository.save(promoCode);
    }
}

