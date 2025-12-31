# Murabaha Financing System Implementation

## Overview

This document describes the implementation of the Murabaha financing system for Tamara, following Islamic finance principles where Tamara purchases commodities on behalf of customers and resells them at a profit, payable in installments.

## Architecture

### Components

1. **DTOs (Data Transfer Objects)**
   - `MurabahaRequest` - Input request with validation
   - `MurabahaResponse` - Output response with repayment plan details
   - `InstallmentSchedule` - Individual installment details

2. **Entities**
   - `RepaymentPlan` - Main repayment plan entity
   - `Installment` - Individual installment records

3. **Service Layer**
   - `MurabahaService` - Core business logic for calculations

4. **Controller**
   - `MurabahaController` - REST API endpoint

5. **Repositories**
   - `RepaymentPlanRepository` - Data access for repayment plans
   - `InstallmentRepository` - Data access for installments

## Business Logic

### Profit Margins

| Commodity Type | Base Margin |
|---------------|-------------|
| Gold          | 8%          |
| Oil           | 10%         |
| Metals        | 12%         |
| Wheat         | 15%         |
| Default       | 12%         |

### Promotional Codes

- **SAVE10**: Reduces margin by 10%
- **SAVE20**: Reduces margin by 20%
- **Minimum Margin**: 5% (enforced after promo code application)

### Calculation Flow

1. **Get Base Margin**: Based on commodity type
2. **Apply Promotional Code**: If provided, reduce margin
3. **Enforce Minimum**: Ensure margin ≥ 5%
4. **Calculate Profit**: `profit = cost × margin / 100`
5. **Calculate Total Payable**: `total = cost + profit`
6. **Calculate Installments**: Divide total by number of installments
7. **Handle Rounding**: Last installment absorbs rounding difference

### Date Handling

- First installment due: **1 month after purchase date**
- Subsequent installments: **Same day of month** (or last day if month doesn't have that day)
- Examples:
  - Jan 31 → Feb 28/29 (leap year)
  - Jan 30 → Feb 28 (non-leap year)
  - May 31 → June 30

## API Endpoint

### POST `/api/v1/murabaha/repayment-plan`

**Request Body:**
```json
{
  "customerId": "CUST001",
  "commodityCost": 1000.00,
  "commodityType": "electronics",
  "numberOfInstallments": 6,
  "purchaseDate": "2024-01-15",
  "promotionalCode": "SAVE10"
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "message": "Repayment plan created successfully",
  "data": {
    "repaymentPlanId": "RP-12345678",
    "customerId": "CUST001",
    "originalCommodityCost": 1000.00,
    "finalProfitMarginPercentage": 10.80,
    "calculatedProfitAmount": 108.00,
    "totalAmountPayable": 1108.00,
    "baseInstallmentAmount": 184.67,
    "repaymentSchedule": [
      {
        "installmentNumber": 1,
        "dueDate": "2024-02-15",
        "amount": 184.67
      },
      ...
    ],
    "contractSummary": "This Murabaha contract confirms our purchase of the commodity on your behalf for SAR 1000.00. We are selling it to you at a total price of SAR 1108.00, which includes our profit of SAR 108.00. This amount is to be paid in 6 equal monthly installments of SAR 184.67.",
    "purchaseDate": "2024-01-15"
  }
}
```

## Validation Rules

### Input Validation

- **customerId**: Required, 1-100 characters
- **commodityCost**: Required, > 0, max 2 decimal places
- **commodityType**: Required, must be one of: electronics, fashion, home goods, travel, gold, oil, metals, wheat
- **numberOfInstallments**: Required, between 2 and 12
- **purchaseDate**: Required, valid date
- **promotionalCode**: Optional, must be SAVE10 or SAVE20 if provided

### Business Validation

- Commodity cost must be positive
- Installment count must be 2-12
- Promotional code must be valid (if provided)
- Margin never falls below 5%

## Edge Cases Handled

1. ✅ **Invalid Purchase Amount**
   - Zero or negative amounts rejected
   - Non-numeric values handled by validation

2. ✅ **Invalid Installment Count**
   - Less than 2 or greater than 12 rejected

3. ✅ **Invalid/Expired Promo Code**
   - Invalid codes rejected with clear error message

4. ✅ **Date Edge Cases**
   - Jan 31 → Feb 28/29 handled
   - Jan 30 → Feb 28 handled
   - May 31 → June 30 handled
   - All month-end dates handled correctly

5. ✅ **Rounding Precision**
   - Installments rounded to 2 decimal places
   - Last installment absorbs rounding difference
   - Total always equals sum of installments exactly

6. ✅ **Minimum Margin Enforcement**
   - Margin never falls below 5% after promo code

## Testing

### Unit Tests

- `MurabahaServiceTest` - Core business logic tests
- `MurabahaServiceEdgeCasesTest` - Edge case scenarios
- `MurabahaControllerTest` - API endpoint tests

### Test Coverage

- ✅ All commodity types
- ✅ All promotional codes
- ✅ Date edge cases
- ✅ Rounding scenarios
- ✅ Validation scenarios
- ✅ Minimum margin enforcement

## Database Schema

### Tables

1. **repayment_plans**
   - Stores repayment plan details
   - Indexed on customer_id and repayment_plan_id

2. **installments**
   - Stores individual installment records
   - Foreign key to repayment_plans
   - Indexed on repayment_plan_id and due_date

## Example Scenarios

### Scenario 1: Electronics with SAVE10

```
Input:
- Commodity: electronics
- Cost: 1000.00 SAR
- Installments: 6
- Promo: SAVE10

Calculation:
- Base margin: 12%
- After SAVE10: 12% - (12% × 10%) = 10.8%
- Profit: 1000 × 10.8% = 108.00 SAR
- Total: 1000 + 108 = 1108.00 SAR
- Installment: 1108 / 6 = 184.67 SAR (first 5)
- Last installment: 184.67 + 0.05 = 184.72 SAR
```

### Scenario 2: Gold with SAVE20

```
Input:
- Commodity: gold
- Cost: 5000.00 SAR
- Installments: 12
- Promo: SAVE20

Calculation:
- Base margin: 8%
- After SAVE20: 8% - (8% × 20%) = 6.4%
- Profit: 5000 × 6.4% = 320.00 SAR
- Total: 5000 + 320 = 5320.00 SAR
- Installment: 5320 / 12 = 443.33 SAR (first 11)
- Last installment: 443.33 + 0.37 = 443.70 SAR
```

## Running the Application

```bash
# Build
./gradlew clean build

# Run
./gradlew bootRun

# Run tests
./gradlew test

# Access Swagger UI
http://localhost:8080/swagger-ui.html
```

## Contract Summary Format

The contract summary follows this format:

> "This Murabaha contract confirms our purchase of the commodity on your behalf for SAR {cost}. We are selling it to you at a total price of SAR {total}, which includes our profit of SAR {profit}. This amount is to be paid in {installments} equal monthly installments of SAR {installment_amount}."

This format:
- ✅ Avoids lending/interest terminology
- ✅ Clearly states cost, total, profit, and installments
- ✅ Uses professional, compliant language
- ✅ Follows Islamic finance principles

