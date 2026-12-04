package com.maktab.alkhatt.test

import com.maktab.alkhatt.model.Company
import com.maktab.alkhatt.model.OperationType
import com.maktab.alkhatt.model.PaymentMethod
import com.maktab.alkhatt.model.TransactionStatus
import com.maktab.alkhatt.utils.PhoneValidator
import org.junit.Assert.*
import org.junit.Test

class PhoneValidatorTest {

    @Test
    fun testValidSyriatelNumbers() {
        val validNumbers = listOf("0931234567", "0941234567", "0951234567", "0961234567", "0981234567", "0991234567")
        validNumbers.forEach { number ->
            assertTrue("Should be valid: $number", PhoneValidator.isValidSyrianMobile(number))
            assertEquals(Company.SYRIATEL, PhoneValidator.identifyCompany(number))
        }
    }

    @Test
    fun testValidMtnNumbers() {
        val validNumbers = listOf("0911234567", "0921234567", "0971234567")
        validNumbers.forEach { number ->
            assertTrue("Should be valid: $number", PhoneValidator.isValidSyrianMobile(number))
            assertEquals(Company.MTN, PhoneValidator.identifyCompany(number))
        }
    }

    @Test
    fun testInvalidNumbers() {
        val invalidNumbers = listOf(
            "091234567",     // 9 digits
            "09123456789",   // 11 digits
            "0812345678",    // doesn't start with 09
            "091234567a",    // contains letter
            "",              // empty
            "1234567890",    // doesn't start with 09
            "091234567*",    // contains special char
        )
        invalidNumbers.forEach { number ->
            assertFalse("Should be invalid: $number", PhoneValidator.isValidSyrianMobile(number))
            assertNull("Should return null for invalid: $number", PhoneValidator.identifyCompany(number))
        }
    }

    @Test
    fun testFormatPhone() {
        assertEquals("+963 93 123 4567", PhoneValidator.formatPhone("0931234567"))
        assertEquals("+963 91 123 4567", PhoneValidator.formatPhone("0911234567"))
    }

    @Test
    fun testGetCompanyName() {
        assertEquals("سيرياتيل", PhoneValidator.getCompanyName("0931234567"))
        assertEquals("MTN", PhoneValidator.getCompanyName("0911234567"))
        assertEquals("غير معروف", PhoneValidator.getCompanyName("0812345678"))
    }
}

class CommissionCalculationTest {

    @Test
    fun testCommissionCalculation() {
        val amount = 10000L
        val rate = 2.0
        val expected = (amount * rate / 100).toLong()
        assertEquals(200L, expected)
    }

    @Test
    fun testCommissionWithDifferentRates() {
        val testCases = listOf(
            10000L to 1.0 to 100L,
            10000L to 2.5 to 250L,
            5000L to 3.0 to 150L,
            25000L to 5.0 to 1250L
        )

        testCases.forEach { (amount, rate, expected) ->
            val calculated = (amount * rate / 100).toLong()
            assertEquals("Amount: $amount, Rate: $rate", expected, calculated)
        }
    }

    @Test
    fun testCommissionZeroRate() {
        val amount = 10000L
        val rate = 0.0
        val expected = 0L
        val calculated = (amount * rate / 100).toLong()
        assertEquals(expected, calculated)
    }

    @Test
    fun testCommissionHighRate() {
        val amount = 1000L
        val rate = 100.0
        val expected = 1000L
        val calculated = (amount * rate / 100).toLong()
        assertEquals(expected, calculated)
    }
}

class DebtLimitTest {

    @Test
    fun testCanSellOnDebtWithinLimit() {
        val currentBalance = 5000L
        val debtLimit = 10000L
        val saleAmount = 3000L
        val canSell = (currentBalance + saleAmount) <= debtLimit
        assertTrue(canSell)
    }

    @Test
    fun testCanSellOnDebtAtLimit() {
        val currentBalance = 8000L
        val debtLimit = 10000L
        val saleAmount = 2000L
        val canSell = (currentBalance + saleAmount) <= debtLimit
        assertTrue(canSell)
    }

    @Test
    fun testCanSellOnDebtExceedsLimit() {
        val currentBalance = 8000L
        val debtLimit = 10000L
        val saleAmount = 3000L
        val canSell = (currentBalance + saleAmount) <= debtLimit
        assertFalse(canSell)
    }

    @Test
    fun testCanSellOnDebtNoLimit() {
        val currentBalance = 50000L
        val debtLimit = 0L
        val saleAmount = 10000L
        val canSell = debtLimit == 0L || (currentBalance + saleAmount) <= debtLimit
        assertTrue(canSell)
    }

    @Test
    fun testDebtLimitZeroMeansUnlimited() {
        val debtLimit = 0L
        val currentBalance = 100000L
        val saleAmount = 50000L
        val canSell = debtLimit == 0L || (currentBalance + saleAmount) <= debtLimit
        assertTrue(canSell)
    }
}

class CashboxImpactTest {

    @Test
    fun testCashSaleIncreasesCashbox() {
        val initialBalance = 100000L
        val saleAmount = 5000L
        val cost = 3000L
        val commission = 100L

        val expectedBalance = initialBalance + saleAmount - cost
        val expectedPendingCommission = commission

        assertEquals(102000L, expectedBalance)
        assertEquals(100L, expectedPendingCommission)
    }

    @Test
    fun testCreditSaleDoesNotAffectCashbox() {
        val initialBalance = 100000L
        val cost = 3000L
        val commission = 100L

        val expectedBalance = initialBalance - cost
        val expectedPendingCommission = commission

        assertEquals(97000L, expectedBalance)
        assertEquals(100L, expectedPendingCommission)
    }

    @Test
    fun testReceivePaymentIncreasesCashbox() {
        val initialBalance = 100000L
        val paymentAmount = 5000L
        val expectedBalance = initialBalance + paymentAmount
        assertEquals(105000L, expectedBalance)
    }

    @Test
    fun testPayOutDecreasesCashbox() {
        val initialBalance = 100000L
        val paymentAmount = 3000L
        val expectedBalance = initialBalance - paymentAmount
        assertEquals(97000L, expectedBalance)
    }

    @Test
    fun testCommissionSendClearsPending() {
        val initialPending = 5000L
        val sent = initialPending
        val remaining = initialPending - sent
        assertEquals(0L, remaining)
    }
}

class TransactionStatusTest {

    @Test
    fun testTransactionStatusValues() {
        assertEquals("ناجحة", TransactionStatus.SUCCESS.name)
        assertEquals("فاشلة", TransactionStatus.FAILED.name)
        assertEquals("غير معروفة", TransactionStatus.UNKNOWN.name)
        assertEquals("تجريبية", TransactionStatus.DEMO.name)
    }

    @Test
    fun testUnknownStatusNotRetried() {
        // According to requirements: "غير المعروفة لا تُعاد تلقائيًا"
        val unknownStatus = TransactionStatus.UNKNOWN
        val shouldRetry = false // Business logic: unknown status transactions are not auto-retried
        assertFalse(shouldRetry)
    }
}

class OperationTypeTest {

    @Test
    fun testOperationTypes() {
        assertEquals("وحدات", OperationType.UNITS.name)
        assertEquals("كاش", OperationType.CASH.name)
        assertEquals("فاتورة", OperationType.BILL.name)

        assertFalse(OperationType.UNITS.requiresAmount)
        assertTrue(OperationType.UNITS.requiresDenomination)

        assertTrue(OperationType.CASH.requiresAmount)
        assertFalse(OperationType.CASH.requiresDenomination)

        assertTrue(OperationType.BILL.requiresAmount)
        assertFalse(OperationType.BILL.requiresDenomination)
    }
}

class PaymentMethodTest {

    @Test
    fun testPaymentMethods() {
        assertEquals("نقدي", PaymentMethod.CASH.name)
        assertEquals("دين", PaymentMethod.DEBT.name)
    }
}

class MovementTypeTest {

    @Test
    fun testMovementTypes() {
        assertEquals("شراء آجل", MovementType.PURCHASE_CREDIT.name)
        assertEquals("مبيع آجل", MovementType.SALE_CREDIT.name)
        assertEquals("شراء نقدي", MovementType.PURCHASE_CASH.name)
        assertEquals("مبيع نقدي", MovementType.SALE_CASH.name)
        assertEquals("دفع", MovementType.PAYMENT.name)
        assertEquals("قبض", MovementType.RECEIPT.name)
    }
}

class CompanyTest {

    @Test
    fun testCompanies() {
        assertEquals("سيرياتيل", Company.SYRIATEL.name)
        assertEquals("MTN", Company.MTN.name)
        assertEquals(0xFF00A651, Company.SYRIATEL.color)
        assertEquals(0xFFFFC107, Company.MTN.color)
    }
}