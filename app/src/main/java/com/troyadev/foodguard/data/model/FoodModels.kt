package com.troyadev.foodguard.data.model

import java.math.BigDecimal

enum class FoodCategory(val zh: String) {
    FRUIT("水果"), VEGETABLE("蔬菜"), MEAT("肉类"), SEAFOOD("水产"), DAIRY("乳制品"),
    EGGS("蛋类"), GRAIN("粮食谷物"), BEVERAGE("饮品"), OTHER("其他")
}
enum class StorageLocation(val zh: String) { REFRIGERATED("冷藏"), FROZEN("冷冻"), ROOM_TEMPERATURE("常温") }
enum class FoodUnit(val zh: String) {
    PIECE("个"), BOX("盒"), BAG("袋"), BOTTLE("瓶"), GRAM("克"), KILOGRAM("千克"),
    MILLILITER("毫升"), LITER("升"), PACK("包"), OTHER("其他")
}
enum class FoodStatus(val zh: String) { ACTIVE("在库"), CONSUMED("已食用"), WASTED("已浪费") }
enum class ExpiryStatus(val zh: String) { VALID("保质期内"), SOON("即将过期"), TODAY("今日到期"), EXPIRED("已过期") }

// Deliberately not data classes: their default toString must never expose credentials or tokens.
class Credentials(val username: String, val password: String)
class AuthResponse(val token: String, val tokenType: String, val expiresIn: Long, val userId: Long, val username: String)
data class Account(val userId: Long, val username: String)
data class FoodInput(val name: String, val category: FoodCategory, val storageLocation: StorageLocation,
    val quantity: BigDecimal, val unit: FoodUnit, val purchasePrice: BigDecimal, val purchaseDate: String, val expirationDate: String)
data class StatusInput(val status: FoodStatus)
data class FoodView(val id: Long, val name: String, val category: FoodCategory, val storageLocation: StorageLocation,
    val quantity: BigDecimal, val unit: FoodUnit, val purchasePrice: BigDecimal, val purchaseDate: String,
    val expirationDate: String, val status: FoodStatus, val completedAt: String?, val daysLeft: Long, val expiryStatus: ExpiryStatus)
data class Dashboard(val username: String, val today: String, val activeCount: Long, val validCount: Long,
    val soonCount: Long, val todayCount: Long, val expiredCount: Long, val recommendations: List<FoodView>,
    val expiredFoods: List<FoodView>, val consumedCount: Long, val wastedCount: Long, val utilizationRate: BigDecimal?)
data class Week(val week: Int, val startDate: String, val endDate: String, val consumedCount: Long, val wastedCount: Long)
data class CategoryWaste(val category: FoodCategory, val wastedCount: Long, val loss: BigDecimal, val percentage: BigDecimal?)
data class Statistics(val month: String, val consumedCount: Long, val wastedCount: Long, val utilizationRate: BigDecimal?,
    val totalLoss: BigDecimal, val weeklyTrend: List<Week>, val wasteByCategory: List<CategoryWaste>)
data class InventoryFilter(val q: String = "", val category: FoodCategory? = null,
    val storageLocation: StorageLocation? = null, val expiryStatus: ExpiryStatus? = null)
data class HistoryFilter(val month: String? = null, val status: FoodStatus? = null)
data class ApiError(val code: String?, val message: String?, val fields: Map<String, String>?)
