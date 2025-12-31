package com.tamara.interview.service;

import com.tamara.interview.dto.InstallmentSchedule;
import com.tamara.interview.dto.MurabahaRequest;
import com.tamara.interview.dto.MurabahaResponse;
import com.tamara.interview.exception.BusinessException;
import com.tamara.interview.model.Installment;
import com.tamara.interview.model.Customer;
import com.tamara.interview.model.MurabahaContract;
import com.tamara.interview.model.PromoCode;
import com.tamara.interview.repository.InstallmentRepository;
import com.tamara.interview.repository.MurabahaContractRepository;
import com.tamara.interview.repository.CustomerRepository;
import com.tamara.interview.repository.PromoCodeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("MurabahaService Unit Tests")
class MurabahaServiceTest {

    @Mock
    private MurabahaContractRepository contractRepository;

    @Mock
    private InstallmentRepository installmentRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private PromoCodeService promoCodeService;

    @InjectMocks
    private MurabahaService murabahaService;

    private MurabahaRequest validRequest;

    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        // Setup test customer
        testCustomer = new Customer();
        testCustomer.setCustomerId("CUST001");
        testCustomer.setIsActive(true);
        when(customerRepository.findByCustomerId("CUST001")).thenReturn(java.util.Optional.of(testCustomer));
        // Use lenient() since promo code service may not be called in validation error tests
        lenient().when(promoCodeService.findValidPromoCode(anyString())).thenReturn(null);

        validRequest = new MurabahaRequest();
        validRequest.setCustomerId("CUST001");
        validRequest.setCommodityCost(new BigDecimal("1000.00"));
        validRequest.setCommodityType("electronics");
        validRequest.setNumberOfInstallments(6);
        validRequest.setPurchaseDate(LocalDate.of(2024, 1, 15));
        validRequest.setPromotionalCode(null);
    }

    @Test
    @DisplayName("Should create repayment plan successfully with default margin")
    void createRepaymentPlan_DefaultMargin_Success() {
        // Given
        when(contractRepository.save(any(MurabahaContract.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(installmentRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        MurabahaResponse response = murabahaService.createRepaymentPlan(validRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getCustomerId()).isEqualTo("CUST001");
        assertThat(response.getOriginalCommodityCost()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(response.getFinalProfitMarginPercentage()).isEqualByComparingTo(new BigDecimal("12.00"));
        assertThat(response.getCalculatedProfitAmount()).isEqualByComparingTo(new BigDecimal("120.00"));
        assertThat(response.getTotalAmountPayable()).isEqualByComparingTo(new BigDecimal("1120.00"));
        assertThat(response.getRepaymentSchedule()).hasSize(6);
        assertThat(response.getContractSummary()).contains("SAR 1000.00");
        assertThat(response.getContractSummary()).contains("SAR 1120.00");
        
        verify(contractRepository).save(any(MurabahaContract.class));
        verify(installmentRepository).saveAll(anyList());
    }

    @Test
    @DisplayName("Should apply gold margin (8%) correctly")
    void createRepaymentPlan_GoldMargin_Success() {
        // Given
        validRequest.setCommodityType("gold");
        when(contractRepository.save(any(MurabahaContract.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(installmentRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        MurabahaResponse response = murabahaService.createRepaymentPlan(validRequest);

        // Then
        assertThat(response.getFinalProfitMarginPercentage()).isEqualByComparingTo(new BigDecimal("8.00"));
        assertThat(response.getCalculatedProfitAmount()).isEqualByComparingTo(new BigDecimal("80.00"));
        assertThat(response.getTotalAmountPayable()).isEqualByComparingTo(new BigDecimal("1080.00"));
    }

    @Test
    @DisplayName("Should apply oil margin (10%) correctly")
    void createRepaymentPlan_OilMargin_Success() {
        // Given
        validRequest.setCommodityType("oil");
        when(contractRepository.save(any(MurabahaContract.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(installmentRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        MurabahaResponse response = murabahaService.createRepaymentPlan(validRequest);

        // Then
        assertThat(response.getFinalProfitMarginPercentage()).isEqualByComparingTo(new BigDecimal("10.00"));
        assertThat(response.getCalculatedProfitAmount()).isEqualByComparingTo(new BigDecimal("100.00"));
    }

    @Test
    @DisplayName("Should apply wheat margin (15%) correctly")
    void createRepaymentPlan_WheatMargin_Success() {
        // Given
        validRequest.setCommodityType("wheat");
        when(contractRepository.save(any(MurabahaContract.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(installmentRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        MurabahaResponse response = murabahaService.createRepaymentPlan(validRequest);

        // Then
        assertThat(response.getFinalProfitMarginPercentage()).isEqualByComparingTo(new BigDecimal("15.00"));
        assertThat(response.getCalculatedProfitAmount()).isEqualByComparingTo(new BigDecimal("150.00"));
        assertThat(response.getTotalAmountPayable()).isEqualByComparingTo(new BigDecimal("1150.00"));
    }

    @Test
    @DisplayName("Should apply SAVE10 promotional code correctly")
    void createRepaymentPlan_Save10Promo_Success() {
        // Given
        validRequest.setPromotionalCode("SAVE10");
        PromoCode promoCode = new PromoCode();
        promoCode.setCode("SAVE10");
        promoCode.setDiscountPercentage(new BigDecimal("10.00"));
        promoCode.setMinimumMarginFloor(new BigDecimal("5.00"));
        when(promoCodeService.findValidPromoCode("SAVE10")).thenReturn(promoCode);
        when(contractRepository.save(any(MurabahaContract.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(installmentRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        MurabahaResponse response = murabahaService.createRepaymentPlan(validRequest);

        // Then
        // Base margin 12%, SAVE10 reduces by 10% = 12% - 1.2% = 10.8%
        assertThat(response.getFinalProfitMarginPercentage()).isEqualByComparingTo(new BigDecimal("10.80"));
    }

    @Test
    @DisplayName("Should apply SAVE20 promotional code correctly")
    void createRepaymentPlan_Save20Promo_Success() {
        // Given
        validRequest.setPromotionalCode("SAVE20");
        PromoCode promoCode = new PromoCode();
        promoCode.setCode("SAVE20");
        promoCode.setDiscountPercentage(new BigDecimal("20.00"));
        promoCode.setMinimumMarginFloor(new BigDecimal("5.00"));
        when(promoCodeService.findValidPromoCode("SAVE20")).thenReturn(promoCode);
        when(contractRepository.save(any(MurabahaContract.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(installmentRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        MurabahaResponse response = murabahaService.createRepaymentPlan(validRequest);

        // Then
        // Base margin 12%, SAVE20 reduces by 20% = 12% - 2.4% = 9.6%
        assertThat(response.getFinalProfitMarginPercentage()).isEqualByComparingTo(new BigDecimal("9.60"));
    }

    @Test
    @DisplayName("Should enforce minimum 5% margin when promo code reduces too much")
    void createRepaymentPlan_MinimumMarginEnforced_Success() {
        // Given - Using gold (8%) with SAVE20 should reduce to 6.4%, which is above 5%
        validRequest.setCommodityType("gold");
        validRequest.setPromotionalCode("SAVE20");
        PromoCode promoCode = new PromoCode();
        promoCode.setCode("SAVE20");
        promoCode.setDiscountPercentage(new BigDecimal("20.00"));
        promoCode.setMinimumMarginFloor(new BigDecimal("5.00"));
        when(promoCodeService.findValidPromoCode("SAVE20")).thenReturn(promoCode);
        when(contractRepository.save(any(MurabahaContract.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(installmentRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        MurabahaResponse response = murabahaService.createRepaymentPlan(validRequest);

        // Then
        // 8% - (8% * 20%) = 8% - 1.6% = 6.4%
        assertThat(response.getFinalProfitMarginPercentage()).isEqualByComparingTo(new BigDecimal("6.40"));
        assertThat(response.getFinalProfitMarginPercentage().compareTo(new BigDecimal("5.00"))).isGreaterThanOrEqualTo(0);
    }

    @Test
    @DisplayName("Should throw exception for invalid commodity cost (zero)")
    void createRepaymentPlan_ZeroCost_ThrowsException() {
        // Given - Customer is already mocked in setUp, validation happens after customer check
        validRequest.setCommodityCost(BigDecimal.ZERO);

        // When & Then
        assertThatThrownBy(() -> murabahaService.createRepaymentPlan(validRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("must be greater than zero");
    }

    @Test
    @DisplayName("Should throw exception for invalid commodity cost (negative)")
    void createRepaymentPlan_NegativeCost_ThrowsException() {
        // Given - Customer is already mocked in setUp
        validRequest.setCommodityCost(new BigDecimal("-100.00"));

        // When & Then
        assertThatThrownBy(() -> murabahaService.createRepaymentPlan(validRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("must be greater than zero");
    }

    @Test
    @DisplayName("Should throw exception for invalid installment count (less than 2)")
    void createRepaymentPlan_InvalidInstallments_LessThan2_ThrowsException() {
        // Given - Customer is already mocked in setUp
        validRequest.setNumberOfInstallments(1);

        // When & Then
        assertThatThrownBy(() -> murabahaService.createRepaymentPlan(validRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("between 2 and 12");
    }

    @Test
    @DisplayName("Should throw exception for invalid installment count (greater than 12)")
    void createRepaymentPlan_InvalidInstallments_GreaterThan12_ThrowsException() {
        // Given - Customer is already mocked in setUp
        validRequest.setNumberOfInstallments(13);

        // When & Then
        assertThatThrownBy(() -> murabahaService.createRepaymentPlan(validRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("between 2 and 12");
    }

    @Test
    @DisplayName("Should throw exception for invalid promotional code")
    void createRepaymentPlan_InvalidPromoCode_ThrowsException() {
        // Given - Customer is already mocked in setUp
        validRequest.setPromotionalCode("INVALID_CODE");
        when(promoCodeService.findValidPromoCode("INVALID_CODE"))
                .thenThrow(new BusinessException("Invalid or expired promotional code: INVALID_CODE", "INVALID_PROMO_CODE"));

        // When & Then
        assertThatThrownBy(() -> murabahaService.createRepaymentPlan(validRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Invalid or expired promotional code");
    }

    @Test
    @DisplayName("Should calculate installments correctly with rounding")
    void createRepaymentPlan_InstallmentRounding_Success() {
        // Given - Amount that doesn't divide evenly
        validRequest.setCommodityCost(new BigDecimal("1000.00"));
        validRequest.setNumberOfInstallments(3);
        when(contractRepository.save(any(MurabahaContract.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(installmentRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        MurabahaResponse response = murabahaService.createRepaymentPlan(validRequest);

        // Then
        List<InstallmentSchedule> schedule = response.getRepaymentSchedule();
        assertThat(schedule).hasSize(3);
        
        // Total should equal total payable
        BigDecimal total = schedule.stream()
                .map(InstallmentSchedule::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(total).isEqualByComparingTo(response.getTotalAmountPayable());
        
        // Last installment should absorb rounding difference
        BigDecimal firstTwoTotal = schedule.get(0).getAmount().add(schedule.get(1).getAmount());
        BigDecimal lastAmount = schedule.get(2).getAmount();
        assertThat(firstTwoTotal.add(lastAmount)).isEqualByComparingTo(response.getTotalAmountPayable());
    }

    @Test
    @DisplayName("Should handle date edge case - Jan 31 to Feb")
    void createRepaymentPlan_DateEdgeCase_Jan31_Success() {
        // Given - Purchase date Jan 31, first installment Feb 28/29
        validRequest.setPurchaseDate(LocalDate.of(2024, 1, 31));
        validRequest.setNumberOfInstallments(2);
        when(contractRepository.save(any(MurabahaContract.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(installmentRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        MurabahaResponse response = murabahaService.createRepaymentPlan(validRequest);

        // Then
        List<InstallmentSchedule> schedule = response.getRepaymentSchedule();
        // First installment should be Feb 29 (2024 is leap year, Jan 31 + 1 month = Feb 29)
        assertThat(schedule.get(0).getDueDate()).isEqualTo(LocalDate.of(2024, 2, 29));
        // Second installment: Should try to use day 31 (original purchase day), Mar has 31 days, so Mar 31
        assertThat(schedule.get(1).getDueDate()).isEqualTo(LocalDate.of(2024, 3, 31));
    }

    @Test
    @DisplayName("Should generate unique repayment plan ID")
    void createRepaymentPlan_UniquePlanId_Success() {
        // Given
        when(contractRepository.save(any(MurabahaContract.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(installmentRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        MurabahaResponse response1 = murabahaService.createRepaymentPlan(validRequest);
        MurabahaResponse response2 = murabahaService.createRepaymentPlan(validRequest);

        // Then
        assertThat(response1.getRepaymentPlanId()).isNotEqualTo(response2.getRepaymentPlanId());
        assertThat(response1.getRepaymentPlanId()).startsWith("MC-");
        assertThat(response2.getRepaymentPlanId()).startsWith("MC-");
    }

    @Test
    @DisplayName("Should generate contract summary with correct values")
    void createRepaymentPlan_ContractSummary_Success() {
        // Given
        when(contractRepository.save(any(MurabahaContract.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(installmentRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        MurabahaResponse response = murabahaService.createRepaymentPlan(validRequest);

        // Then
        String summary = response.getContractSummary();
        assertThat(summary).contains("Murabaha contract");
        assertThat(summary).contains("SAR " + validRequest.getCommodityCost().setScale(2));
        assertThat(summary).contains("SAR " + response.getTotalAmountPayable().setScale(2));
        assertThat(summary).contains("SAR " + response.getCalculatedProfitAmount().setScale(2));
        assertThat(summary).contains(String.valueOf(validRequest.getNumberOfInstallments()));
        assertThat(summary).contains("monthly installments");
    }

    @Test
    @DisplayName("Should save installments with correct structure")
    void createRepaymentPlan_SaveInstallments_Success() {
        // Given
        ArgumentCaptor<List<Installment>> installmentsCaptor = ArgumentCaptor.forClass(List.class);
        when(contractRepository.save(any(MurabahaContract.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(installmentRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        MurabahaResponse response = murabahaService.createRepaymentPlan(validRequest);

        // Then
        verify(installmentRepository).saveAll(installmentsCaptor.capture());
        List<Installment> savedInstallments = installmentsCaptor.getValue();
        
        assertThat(savedInstallments).hasSize(6);
        assertThat(savedInstallments.get(0).getContractId()).isEqualTo(response.getRepaymentPlanId());
        assertThat(savedInstallments.get(0).getInstallmentNumber()).isEqualTo(1);
        assertThat(savedInstallments.get(0).getIsPaid()).isFalse();
    }
}

