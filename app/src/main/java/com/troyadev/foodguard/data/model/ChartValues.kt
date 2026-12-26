package com.troyadev.foodguard.data.model

import java.math.BigDecimal

object ChartValues {
    fun countRatio(count: Long, maximum: Long): Float =
        if (maximum <= 0L || count <= 0L) 0f else (count.toDouble() / maximum.toDouble()).coerceIn(0.0, 1.0).toFloat()
    fun percentageRatio(value: BigDecimal?): Float =
        value?.movePointLeft(2)?.coerceIn(BigDecimal.ZERO, BigDecimal.ONE)?.toFloat() ?: 0f
    fun percentageLabel(value: BigDecimal?): String = value?.let { "${it.toPlainString()}%" } ?: "—"
    fun consumedSweep(consumed: Long, wasted: Long): Float {
        val total = consumed.toDouble() + wasted.toDouble()
        return if (total <= 0.0) 0f else (360.0 * consumed.toDouble() / total).toFloat().coerceIn(0f, 360f)
    }
}
