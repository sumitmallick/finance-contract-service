package com.tamara.interview.service;

import com.tamara.interview.dto.InstallmentSchedule;
import com.tamara.interview.dto.MurabahaRequest;
import com.tamara.interview.dto.MurabahaResponse;
import com.tamara.interview.exception.BusinessException;
import com.tamara.interview.model.Customer;
import com.tamara.interview.model.Installment;
import com.tamara.interview.model.MurabahaContract;
import com.tamara.interview.model.PromoCode;
import com.tamara.interview.repository.CustomerRepository;
import com.tamara.interview.repository.InstallmentRepository;
import com.tamara.interview.repository.MurabahaContractRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MurabahaService {

    private static final Map<String, BigDecimal> COMMODITY_MARGINS = Map.of(
            "gold", new BigDecimal("8.00"),
            "oil", new BigDecimal("10.00"),
            "metals", new BigDecimal("12.00"),
            "wheat", new BigDecimal("15.00")
    );
    private static final BigDecimal DEFAULT_MARGIN = new BigDecimal("12.00");

    private final MurabahaContractRepository contractRepository;
    private final InstallmentRepository installmentRepository;
    private final CustomerRepository customerRepository;
    private final PromoCodeService promoCodeService;

    public MurabahaResponse createRepaymentPlan(MurabahaRequest request) {
        log.info("Creating Murabaha contract for customer: {}, commodity: {}, cost: {}", 
                request.getCustomerId(), request.getCommodityType(), request.getCommodityCost());

        // Validate and get customer
        Customer customer = customerRepository.findByCustomerId(request.getCustomerId())
                .orElseThrow(() -> new BusinessException(
                    String.format("Customer not found: %s", request.getCustomerId()),
                    "CUSTOMER_NOT_FOUND"
                ));

        if (!customer.getIsActive()) {
            throw new BusinessException(
                String.format("Customer is inactive: %s", request.getCustomerId()),
                "CUSTOMER_INACTIVE"
            );
        }

        // Validate request
        validateRequest(request);

        // Get base margin
        BigDecimal baseMargin = getBaseMargin(request.getCommodityType());
        
        // Apply promotional code if provided
        BigDecimal finalMargin = baseMargin;
        PromoCode promoCode = null;
        if (request.getPromotionalCode() != null && !request.getPromotionalCode().trim().isEmpty()) {
            promoCode = promoCodeService.findValidPromoCode(request.getPromotionalCode());
            finalMargin = applyPromotionalCode(baseMargin, promoCode);
        }
        
        // Ensure minimum margin floor
        BigDecimal minimumFloor = promoCode != null ? promoCode.getMinimumMarginFloor() : new BigDecimal("5.00");
        if (finalMargin.compareTo(minimumFloor) < 0) {
            finalMargin = minimumFloor;
            log.warn("Profit margin adjusted to minimum floor {}% for customer: {}", 
                    minimumFloor, request.getCustomerId());
        }

        // Calculate profit amount
        BigDecimal profitAmount = request.getCommodityCost()
                .multiply(finalMargin)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        // Calculate total payable
        BigDecimal totalPayable = request.getCommodityCost().add(profitAmount);

        // Calculate installments with monthly same date schedule
        List<InstallmentSchedule> schedule = calculateInstallments(
                request.getPurchaseDate(),
                request.getNumberOfInstallments(),
                totalPayable
        );

        // Generate contract ID
        String contractId = generateContractId();

        // Create contract summary
        String contractSummary = generateContractSummary(
                request.getCommodityCost(),
                totalPayable,
                profitAmount,
                request.getNumberOfInstallments(),
                schedule.get(0).getAmount()
        );

        // Save Murabaha contract
        MurabahaContract contract = new MurabahaContract();
        contract.setContractId(contractId);
        contract.setCustomerId(request.getCustomerId());
        contract.setCommodityType(request.getCommodityType());
        contract.setCost(request.getCommodityCost());
        contract.setMarginPercentage(finalMargin);
        contract.setProfitAmount(profitAmount);
        contract.setTotalPayable(totalPayable);
        contract.setNumberOfInstallments(request.getNumberOfInstallments());
        contract.setPurchaseDate(request.getPurchaseDate());
        contract.setPromotionalCode(request.getPromotionalCode());
        contract.setContractSummary(contractSummary);
        contract.setStatus("ACTIVE");
        
        contract = contractRepository.save(contract);

        // Increment promo code usage if used
        if (promoCode != null) {
            promoCodeService.incrementUsageCount(promoCode.getCode());
        }

        // Save installments
        List<Installment> installments = new ArrayList<>();
        for (InstallmentSchedule scheduleItem : schedule) {
            Installment installment = new Installment();
            installment.setContractId(contractId);
            installment.setInstallmentNumber(scheduleItem.getInstallmentNumber());
            installment.setDueDate(scheduleItem.getDueDate());
            installment.setAmount(scheduleItem.getAmount());
            installment.setIsPaid(false);
            installments.add(installment);
        }
        installmentRepository.saveAll(installments);

        // Build response
        return MurabahaResponse.builder()
                .repaymentPlanId(contractId)
                .customerId(request.getCustomerId())
                .originalCommodityCost(request.getCommodityCost())
                .finalProfitMarginPercentage(finalMargin)
                .calculatedProfitAmount(profitAmount)
                .totalAmountPayable(totalPayable)
                .baseInstallmentAmount(schedule.get(0).getAmount())
                .repaymentSchedule(schedule)
                .contractSummary(contractSummary)
                .purchaseDate(request.getPurchaseDate())
                .build();
    }

    private void validateRequest(MurabahaRequest request) {
        if (request.getCommodityCost() == null || 
            request.getCommodityCost().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Commodity cost must be greater than zero", "INVALID_COST");
        }

        if (request.getNumberOfInstallments() == null ||
            request.getNumberOfInstallments() < 2 ||
            request.getNumberOfInstallments() > 12) {
            throw new BusinessException(
                "Number of installments must be between 2 and 12", 
                "INVALID_INSTALLMENTS"
            );
        }
    }

    private BigDecimal getBaseMargin(String commodityType) {
        return COMMODITY_MARGINS.getOrDefault(commodityType.toLowerCase(), DEFAULT_MARGIN);
    }

    private BigDecimal applyPromotionalCode(BigDecimal baseMargin, PromoCode promoCode) {
        if (promoCode == null) {
            return baseMargin;
        }

        // Reduce margin by discount percentage
        BigDecimal discountAmount = baseMargin.multiply(promoCode.getDiscountPercentage())
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        
        return baseMargin.subtract(discountAmount);
    }

    private List<InstallmentSchedule> calculateInstallments(
            LocalDate purchaseDate,
            Integer numberOfInstallments,
            BigDecimal totalAmount) {
        
        List<InstallmentSchedule> schedule = new ArrayList<>();
        
        // Calculate base installment amount with full precision
        BigDecimal baseAmountExact = totalAmount.divide(
                new BigDecimal(numberOfInstallments), 
                10,  // Use high precision for calculation
                RoundingMode.HALF_UP
        );
        
        // Round to 2 decimal places using HALF_UP (standard rounding)
        BigDecimal baseAmount = baseAmountExact.setScale(2, RoundingMode.HALF_UP);
        
        // Calculate total if all installments were equal
        BigDecimal equalTotal = baseAmount.multiply(new BigDecimal(numberOfInstallments));
        
        // Calculate rounding difference
        BigDecimal difference = totalAmount.subtract(equalTotal);
        
        // Distribute the difference to make installments as equal as possible
        // If difference is positive, add 0.01 to first installments
        // If difference is negative, subtract 0.01 from last installments
        int differenceInCents = difference.multiply(new BigDecimal("100")).intValue();
        
        // First installment due date is one month after purchase date
        LocalDate firstDueDate = purchaseDate.plusMonths(1);
        int purchaseDayOfMonth = purchaseDate.getDayOfMonth();
        
        // Calculate all installments with monthly same date schedule
        for (int i = 1; i <= numberOfInstallments; i++) {
            LocalDate dueDate = calculateDueDate(firstDueDate, i - 1, purchaseDayOfMonth);
            
            BigDecimal installmentAmount = baseAmount;
            
            // Adjust installments to absorb rounding difference
            // If positive difference, add to first installments
            // If negative difference, subtract from last installments
            if (differenceInCents > 0) {
                // Add 0.01 to first 'differenceInCents' installments
                if (i <= differenceInCents) {
                    installmentAmount = installmentAmount.add(new BigDecimal("0.01"));
                }
            } else if (differenceInCents < 0) {
                // Subtract 0.01 from last 'abs(differenceInCents)' installments
                int absDifference = Math.abs(differenceInCents);
                if (i > numberOfInstallments - absDifference) {
                    installmentAmount = installmentAmount.subtract(new BigDecimal("0.01"));
                }
            }
            
            schedule.add(InstallmentSchedule.builder()
                    .installmentNumber(i)
                    .dueDate(dueDate)
                    .amount(installmentAmount.setScale(2, RoundingMode.HALF_UP))
                    .build());
        }
        
        return schedule;
    }

    private LocalDate calculateDueDate(LocalDate firstDueDate, int monthsToAdd, int originalPurchaseDayOfMonth) {
        LocalDate targetDate = firstDueDate.plusMonths(monthsToAdd);
        
        // Try to use the same day-of-month as the original purchase date
        // If that day doesn't exist in the target month, use the last day of that month
        YearMonth targetYearMonth = YearMonth.from(targetDate);
        int lastDayOfMonth = targetYearMonth.lengthOfMonth();
        
        // Use the original purchase day-of-month, not the firstDueDate's day
        int targetDay = Math.min(originalPurchaseDayOfMonth, lastDayOfMonth);
        
        return targetDate.withDayOfMonth(targetDay);
    }

    private String generateContractId() {
        return "MC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String generateContractSummary(
            BigDecimal commodityCost,
            BigDecimal totalPayable,
            BigDecimal profitAmount,
            Integer numberOfInstallments,
            BigDecimal installmentAmount) {
        
        return String.format(
            "This Murabaha contract confirms our purchase of the commodity on your behalf for SAR %s. " +
            "We are selling it to you at a total price of SAR %s, which includes our profit of SAR %s. " +
            "This amount is to be paid in %d monthly installments of approximately SAR %s each, " +
            "with the final installment adjusted to ensure the exact total is paid.",
            commodityCost.setScale(2, RoundingMode.HALF_UP),
            totalPayable.setScale(2, RoundingMode.HALF_UP),
            profitAmount.setScale(2, RoundingMode.HALF_UP),
            numberOfInstallments,
            installmentAmount.setScale(2, RoundingMode.HALF_UP)
        );
    }
}
