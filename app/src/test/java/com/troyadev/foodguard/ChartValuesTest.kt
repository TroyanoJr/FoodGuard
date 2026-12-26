package com.troyadev.foodguard

import com.troyadev.foodguard.data.model.ChartValues
import com.troyadev.foodguard.data.model.FoodValidation
import org.junit.Assert.*
import org.junit.Test
import java.math.BigDecimal

class ChartValuesTest {
    @Test fun zeroCountsAndRatiosRemainZero() {
        assertEquals(0f, ChartValues.countRatio(0, 5), 0f)
        assertEquals(0f, ChartValues.countRatio(0, 0), 0f)
        assertEquals(0.5f, ChartValues.countRatio(2, 4), 0f)
        assertEquals(1f, ChartValues.countRatio(4, 4), 0f)
        assertEquals(0f, ChartValues.percentageRatio(BigDecimal.ZERO), 0f)
        assertEquals(0f, ChartValues.percentageRatio(null), 0f)
        assertEquals(1f, ChartValues.percentageRatio(BigDecimal("100")), 0f)
    }
    @Test fun donutAnglesAndNullLabelsAreExact() {
        assertEquals(0f, ChartValues.consumedSweep(0, 0), 0f)
        assertEquals(0f, ChartValues.consumedSweep(0, 4), 0f)
        assertEquals(360f, ChartValues.consumedSweep(4, 0), 0f)
        assertEquals(180f, ChartValues.consumedSweep(4, 4), 0f)
        assertEquals("—", ChartValues.percentageLabel(null))
        assertEquals("0%", ChartValues.percentageLabel(BigDecimal.ZERO))
        assertEquals("50.0%", ChartValues.percentageLabel(BigDecimal("50.0")))
    }
    @Test fun fieldErrorsNeverExposeInternalCodes() {
        assertEquals("输入信息无效", FoodValidation.translateFieldError("username", "UNKNOWN_CODE"))
        assertEquals("请选择食品类别", FoodValidation.translateFieldError("category", "请选择食品类别"))
        assertTrue(FoodValidation.translateFieldError("password", "INVALID_VALUE").contains("密码"))
    }
}
