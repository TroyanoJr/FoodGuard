package com.troyadev.foodguard.data.model

import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.text.ParsePosition
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object BusinessDates {
    private fun formatter(pattern: String) = SimpleDateFormat(pattern, Locale.ROOT).apply {
        isLenient = false
        timeZone = TimeZone.getTimeZone("Asia/Shanghai")
    }
    fun today(): String = formatter("yyyy-MM-dd").format(Date())
    fun month(): String = today().take(7)
    fun validDate(value: String): Boolean = Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}").matches(value) &&
        runCatching { formatter("yyyy-MM-dd").let { it.format(it.parse(value)!!) == value } }.getOrDefault(false)
    fun validMonth(value: String): Boolean = Regex("[0-9]{4}-(0[1-9]|1[0-2])").matches(value) && value.take(4).toInt() >= 1900

    fun shiftMonth(value: String, delta: Int): String {
        if (!validMonth(value)) return value
        val index = value.take(4).toInt() * 12 + value.takeLast(2).toInt() - 1 + delta
        val year = index / 12
        if (year !in 1900..9999) return value
        return String.format(Locale.ROOT, "%04d-%02d", year, index % 12 + 1)
    }

    fun formatIsoTimestamp(isoString: String?): String {
        // B1 uses Instant; accept ISO UTC/offset timestamps with 0-9 fractional digits.
        val match = Regex("([0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2})(?:\\.([0-9]{1,9}))?(Z|[+-][0-9]{2}:[0-9]{2})")
            .matchEntire(isoString.orEmpty()) ?: return "—"
        val fraction = match.groupValues[2].padEnd(3, '0').take(3)
        val normalized = "${match.groupValues[1]}.$fraction${match.groupValues[3]}"
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", Locale.ROOT).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val position = ParsePosition(0)
        val date = parser.parse(normalized, position) ?: return "—"
        return if (position.index == normalized.length) formatter("yyyy-MM-dd HH:mm").format(date) else "—"
    }
}

data class FoodDraft(val name: String = "", val category: FoodCategory? = null, val storageLocation: StorageLocation? = null,
    val quantity: String = "", val unit: FoodUnit? = null, val purchasePrice: String = "",
    val purchaseDate: String = BusinessDates.today(), val expirationDate: String = "") {
    companion object {
        fun from(food: FoodView) = FoodDraft(food.name, food.category, food.storageLocation, food.quantity.toPlainString(),
            food.unit, food.purchasePrice.toPlainString(), food.purchaseDate, food.expirationDate)
    }
}
data class DraftValidation(val errors: Map<String, String>, val input: FoodInput?)
object FoodValidation {
    fun credentials(username: String, password: String, confirmation: String? = null): Map<String, String> = buildMap {
        if (!Regex("[\\p{L}\\p{N}_]{3,32}").matches(username) || username.lowercase(Locale.ROOT).length > 32)
            put("username", "用户名须为3至32位字母、数字或下划线")
        if (password.isBlank() || password.length !in 8..72 || password.toByteArray(Charsets.UTF_8).size > 72)
            put("password", "密码至少8个字符，且不超过72字节")
        if (confirmation != null && confirmation != password) put("confirmation", "两次输入的密码不一致")
    }
    private fun decimal(value: String, scale: Int, min: String, max: String): BigDecimal? {
        if (!Regex("[0-9]+(?:\\.[0-9]{1,$scale})?").matches(value)) return null
        val n = value.toBigDecimalOrNull() ?: return null
        return n.takeIf { it >= BigDecimal(min) && it <= BigDecimal(max) }
    }
    fun food(draft: FoodDraft, today: String = BusinessDates.today()): DraftValidation {
        val errors = linkedMapOf<String, String>()
        val name = draft.name.trim()
        if (name.isBlank() || name.length > 100) errors["name"] = "请输入1至100个字符的食品名称"
        if (draft.category == null) errors["category"] = "请选择食品类别"
        if (draft.storageLocation == null) errors["storageLocation"] = "请选择储存方式"
        if (draft.unit == null) errors["unit"] = "请选择单位"
        val quantity = decimal(draft.quantity.trim(), 3, "0.001", "999999999.999")
        if (quantity == null) errors["quantity"] = "请输入大于0且最多3位小数的数量"
        val price = decimal(draft.purchasePrice.trim(), 2, "0", "999999999.99")
        if (price == null) errors["purchasePrice"] = "请输入非负金额（最多2位小数）"
        if (!BusinessDates.validDate(draft.purchaseDate) || draft.purchaseDate > today) errors["purchaseDate"] = "购买日期无效或晚于今天"
        if (!BusinessDates.validDate(draft.expirationDate) || draft.expirationDate < draft.purchaseDate) errors["expirationDate"] = "到期日期无效或早于购买日期"
        return if (errors.isNotEmpty()) DraftValidation(errors, null) else DraftValidation(emptyMap(),
            FoodInput(name, draft.category!!, draft.storageLocation!!, quantity!!, draft.unit!!, price!!, draft.purchaseDate, draft.expirationDate))
    }

    fun translateFieldError(field: String, code: String): String {
        return when (code) {
            "INVALID_VALUE", "INVALID_FORMAT" -> when (field) {
                "username" -> "请输入有效用户名（3至32位字母、数字或下划线）"
                "password" -> "请输入有效密码（至少8个字符，不超过72字节）"
                "quantity" -> "请输入有效数量（大于0，最多3位小数）"
                "purchasePrice" -> "请输入有效金额（非负，最多2位小数）"
                "purchaseDate" -> "购买日期格式无效"
                "expirationDate" -> "到期日期格式无效"
                else -> "输入内容格式或数值无效"
            }
            "NOT_BLANK", "REQUIRED" -> "该项不能为空"
            "INVALID_DATES" -> "到期日期不能早于购买日期，且购买日期不能晚于今天"
            "FUTURE_DATE" -> "日期不能晚于今天"
            else -> if (code.any { it in '\u3400'..'\u9fff' }) code else "输入信息无效"
        }
    }
}
