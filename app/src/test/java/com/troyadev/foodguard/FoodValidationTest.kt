package com.troyadev.foodguard

import com.troyadev.foodguard.data.model.*
import org.junit.Assert.*
import org.junit.Test
import java.math.BigDecimal

class FoodValidationTest {
    private val today = "2026-12-25"
    private val draft = FoodDraft(" 牛奶 ", FoodCategory.DAIRY, StorageLocation.REFRIGERATED, "1.125", FoodUnit.BOX, "8.50", "2026-12-24", "2026-12-28")
    @Test fun validDraftPreservesDecimalAndTrimsName() {
        val r = FoodValidation.food(draft, today)
        assertTrue(r.errors.isEmpty()); assertEquals("牛奶", r.input!!.name)
        assertEquals(BigDecimal("8.50"), r.input.purchasePrice)
        assertEquals(BigDecimal("1.125"), r.input.quantity)
    }
    @Test fun zeroQuantityAndExcessPrecisionRejected() {
        assertTrue(FoodValidation.food(draft.copy(quantity="0", purchasePrice="1.001"), today).errors.keys.containsAll(listOf("quantity","purchasePrice")))
        assertNull(FoodValidation.food(draft.copy(quantity="1e3"),today).input)
    }
    @Test fun expiredFoodIsAllowedButInvalidDatesAreNot() {
        assertNotNull(FoodValidation.food(draft.copy(purchaseDate="2026-12-20",expirationDate="2026-12-21"),today).input)
        assertTrue(FoodValidation.food(draft.copy(purchaseDate="2026-12-26",expirationDate="2026-12-23"),today).errors.keys.containsAll(listOf("purchaseDate","expirationDate")))
        assertFalse(BusinessDates.validDate("2026-02-29")); assertTrue(BusinessDates.validDate("2028-02-29"))
    }
    @Test fun credentialsCheckUnicodeBytesAndConfirmation() {
        assertTrue(FoodValidation.credentials("用户123", "password123", "password123").isEmpty())
        assertTrue(FoodValidation.credentials("abc", "密".repeat(25), "other").keys.containsAll(listOf("password","confirmation")))
        assertTrue(FoodValidation.credentials("a b", "password123").containsKey("username"))
    }
    @Test fun requiredSelectionsAndMonthValidation() {
        assertTrue(FoodValidation.food(FoodDraft(),today).errors.keys.containsAll(listOf("name","category","storageLocation","unit","quantity","purchasePrice","expirationDate")))
        assertTrue(BusinessDates.validMonth("2026-12")); assertFalse(BusinessDates.validMonth("2026-13")); assertFalse(BusinessDates.validMonth("1899-12"))
    }
}
