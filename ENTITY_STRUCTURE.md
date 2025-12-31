# Entity Structure - User-Based Murabaha System

## Overview

The system has been refactored to a user-based model with four primary entities: **Customer**, **MurabahaContract**, **Installment**, and **PromoCode**.

## Entity Relationships

```
Customer (1) ────< (Many) MurabahaContract
MurabahaContract (1) ────< (Many) Installment
PromoCode (Many) ────> (0..1) MurabahaContract
```

## Entity Details

### 1. Customer

**Purpose**: Represents customers/users in the system

**Fields**:
- `customerId` (String, unique) - Unique customer identifier
- `name` (String) - Customer name
- `email` (String, unique) - Customer email
- `phone` (String) - Customer phone number
- `isActive` (Boolean) - Active status
- Inherits from `BaseEntity`: id, createdAt, updatedAt, version

**Relationships**:
- One-to-Many with `MurabahaContract`

### 2. MurabahaContract

**Purpose**: Represents a Murabaha financing contract

**Fields**:
- `contractId` (String, unique) - Unique contract identifier
- `customerId` (String) - Reference to customer
- `commodityType` (String) - Type of commodity
- `cost` (BigDecimal) - Original commodity cost
- `marginPercentage` (BigDecimal) - Final profit margin percentage applied
- `profitAmount` (BigDecimal) - Calculated profit amount
- `totalPayable` (BigDecimal) - Total amount customer owes
- `numberOfInstallments` (Integer) - Number of installments (2-12)
- `purchaseDate` (LocalDate) - Date of purchase
- `promotionalCode` (String, optional) - Promo code used
- `contractSummary` (String) - Contract summary text
- `status` (String) - Contract status (ACTIVE, etc.)
- Inherits from `BaseEntity`: id, createdAt, updatedAt, version

**Relationships**:
- Many-to-One with `Customer`
- One-to-Many with `Installment`
- Many-to-One with `PromoCode` (optional)

**Key Features**:
- Owns cost, margin, profit, total payable, number of installments
- Schedule is stored in related `Installment` entities
- Monthly same date schedule (handles February edge cases)

### 3. Installment

**Purpose**: Represents individual installment payments

**Fields**:
- `contractId` (String) - Reference to MurabahaContract
- `installmentNumber` (Integer) - Installment number (1, 2, 3, ...)
- `dueDate` (LocalDate) - Due date for this installment
- `amount` (BigDecimal) - Amount due
- `isPaid` (Boolean) - Payment status
- Inherits from `BaseEntity`: id, createdAt, updatedAt, version

**Relationships**:
- Many-to-One with `MurabahaContract`

**Schedule Logic**:
- First installment: 1 month after purchase date
- Subsequent installments: Same day of month (or last day if month doesn't have that day)
- Example: Purchase Jan 31 → Installment 1: Feb 28/29, Installment 2: Mar 31

### 4. PromoCode

**Purpose**: Custom promotional codes with configurable discount and margin floor

**Fields**:
- `code` (String, unique) - Promo code string
- `description` (String) - Description of the promo code
- `discountPercentage` (BigDecimal) - Discount percentage (0-100)
- `minimumMarginFloor` (BigDecimal) - Minimum margin floor (default 5%)
- `validFrom` (LocalDate) - Start date
- `validUntil` (LocalDate, optional) - End date
- `isActive` (Boolean) - Active status
- `usageLimit` (Integer, optional) - Maximum usage limit
- `usageCount` (Integer) - Current usage count
- `createdBy` (String) - Creator identifier
- Inherits from `BaseEntity`: id, createdAt, updatedAt, version

**Relationships**:
- One-to-Many with `MurabahaContract` (optional)

**Key Features**:
- Custom promo code creation
- Configurable discount percentage
- Configurable minimum margin floor (ensures profit protection)
- Date-based validity
- Usage limit tracking
- Automatic usage count increment

## Floor Plan (Minimum Margin)

The system enforces a minimum margin floor to ensure profitability:

1. **Default Floor**: 5% (applied when no promo code)
2. **Promo Code Floor**: Configurable per promo code (minimum 5%)
3. **Enforcement**: After applying promo code discount, margin cannot fall below the floor

**Example**:
- Base margin: 12%
- Promo code discount: 20%
- Discounted margin: 12% - (12% × 20%) = 9.6%
- If promo code floor is 7%, final margin = max(9.6%, 7%) = 9.6%
- If promo code floor is 10%, final margin = max(9.6%, 10%) = 10%

## API Endpoints

### Customer Management
- `POST /api/v1/customers` - Create customer
- `GET /api/v1/customers/{customerId}` - Get customer

### Promo Code Management
- `POST /api/v1/promo-codes` - Create promo code
- `GET /api/v1/promo-codes/{code}` - Get promo code
- `GET /api/v1/promo-codes` - Get all active promo codes
- `PUT /api/v1/promo-codes/{code}` - Update promo code
- `DELETE /api/v1/promo-codes/{code}` - Deactivate promo code

### Murabaha Contract
- `POST /api/v1/murabaha/repayment-plan` - Create contract

## Database Schema

### Tables

1. **customers**
   - Primary key: id
   - Unique: customer_id, email
   - Indexes: customer_id, email

2. **promo_codes**
   - Primary key: id
   - Unique: code
   - Indexes: code, is_active

3. **murabaha_contracts**
   - Primary key: id
   - Unique: contract_id
   - Foreign key: customer_id → customers.customer_id
   - Indexes: contract_id, customer_id, purchase_date

4. **installments**
   - Primary key: id
   - Foreign key: contract_id → murabaha_contracts.contract_id (CASCADE)
   - Indexes: contract_id, due_date

## Key Improvements

1. ✅ **User-Based**: Customer entity for user management
2. ✅ **Proper Naming**: MurabahaContract instead of RepaymentPlan
3. ✅ **Custom Promo Codes**: Full CRUD for promo code management
4. ✅ **Floor Plan**: Configurable minimum margin per promo code
5. ✅ **Relationships**: Proper foreign keys and cascading
6. ✅ **Schedule Ownership**: Installments belong to contracts
7. ✅ **Date Handling**: Monthly same date schedule with edge case handling

## Example Flow

1. **Create Customer**
   ```json
   POST /api/v1/customers
   {
     "customerId": "CUST001",
     "name": "John Doe",
     "email": "john@example.com"
   }
   ```

2. **Create Promo Code**
   ```json
   POST /api/v1/promo-codes
   {
     "code": "SAVE15",
     "discountPercentage": 15.00,
     "minimumMarginFloor": 6.00,
     "validFrom": "2024-01-01",
     "validUntil": "2024-12-31"
   }
   ```

3. **Create Murabaha Contract**
   ```json
   POST /api/v1/murabaha/repayment-plan
   {
     "customerId": "CUST001",
     "commodityCost": 1000.00,
     "commodityType": "electronics",
     "numberOfInstallments": 6,
     "purchaseDate": "2024-01-15",
     "promotionalCode": "SAVE15"
   }
   ```

4. **Result**: Contract created with:
   - Cost: 1000.00
   - Base margin: 12%
   - After SAVE15: 10.2% (12% - 15% discount)
   - Final margin: max(10.2%, 6%) = 10.2%
   - Profit: 102.00
   - Total: 1102.00
   - 6 installments starting Feb 15

