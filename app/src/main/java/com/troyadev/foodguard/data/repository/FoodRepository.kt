package com.troyadev.foodguard.data.repository

import com.google.gson.Gson
import com.troyadev.foodguard.data.model.*
import com.troyadev.foodguard.data.remote.FoodApiClient
import com.troyadev.foodguard.data.remote.FoodApiService
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

data class FoodFailure(val httpStatus: Int?, val code: String, val zh: String, val fields: Map<String, String> = emptyMap())
class FoodRequestException(val failure: FoodFailure) : RuntimeException(failure.zh)

interface FoodRepository {
    suspend fun authenticate(register: Boolean, credentials: Credentials): AuthResponse
    suspend fun dashboard(token: String): Dashboard
    suspend fun inventory(token: String, filter: InventoryFilter): List<FoodView>
    suspend fun detail(token: String, id: Long): FoodView
    suspend fun create(token: String, input: FoodInput): FoodView
    suspend fun update(token: String, id: Long, input: FoodInput): FoodView
    suspend fun delete(token: String, id: Long)
    suspend fun complete(token: String, id: Long, status: FoodStatus): FoodView
    suspend fun history(token: String, filter: HistoryFilter): List<FoodView>
    suspend fun statistics(token: String, month: String): Statistics
}
class FoodRepositoryImpl(private val api: FoodApiService = FoodApiClient.create()) : FoodRepository {
    private fun bearer(token: String) = "Bearer $token"
    private suspend fun <T> request(block: suspend () -> T): T = try { block() } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val body = runCatching { e.response()?.errorBody()?.use { Gson().fromJson(it.charStream(), ApiError::class.java) } }.getOrNull()
        val code = body?.code ?: when (e.code()) { 401 -> "UNAUTHORIZED"; 403 -> "FORBIDDEN"; 404 -> "FOOD_NOT_FOUND"; else -> "HTTP_ERROR" }
        val text = when (code) {
            "INVALID_CREDENTIALS" -> "用户名或密码错误"
            "UNAUTHORIZED" -> "登录已失效，请重新登录"
            "USERNAME_TAKEN" -> "用户名已存在"
            "PASSWORD_TOO_LONG" -> "密码不能超过72字节"
            "INVALID_USERNAME" -> "用户名格式无效"
            "VALIDATION_ERROR", "INVALID_REQUEST", "INVALID_NAME" -> "请检查输入的信息"
            "INVALID_DATES" -> "请检查购买日期和到期日期"
            "INVALID_MONTH" -> "请选择有效月份"
            "INVALID_STATUS" -> "操作状态无效"
            "FOOD_NOT_FOUND" -> "食品不存在或无法访问"
            "BATCH_COMPLETED" -> "该食品已处理，无法修改"
            "CONCURRENT_MODIFICATION" -> "数据已更新，请刷新后重试"
            "FORBIDDEN" -> "没有操作权限"
            else -> if (e.code() >= 500) "服务器暂时不可用，请稍后重试" else "请求失败，请检查后重试"
        }
        throw FoodRequestException(FoodFailure(e.code(), code, text, body?.fields.orEmpty()))
    } catch (e: IOException) {
        throw FoodRequestException(FoodFailure(null, "NETWORK_ERROR", "无法连接服务器，请检查网络后重试"))
    } catch (e: Exception) {
        throw FoodRequestException(FoodFailure(null, "UNEXPECTED", "数据处理失败，请稍后重试"))
    }
    override suspend fun authenticate(register: Boolean, credentials: Credentials) = request {
        val r = if (register) api.register(credentials) else api.login(credentials)
        require(r.token.isNotBlank() && r.tokenType == "Bearer" && r.userId > 0 && r.expiresIn > 0)
        r
    }
    override suspend fun dashboard(token: String) = request { api.dashboard(bearer(token)) }
    override suspend fun inventory(token: String, filter: InventoryFilter) = request { api.foods(bearer(token), filter.q.trim().ifEmpty { null }, filter.category?.name, filter.storageLocation?.name, filter.expiryStatus?.name) }
    override suspend fun detail(token: String, id: Long) = request { api.detail(bearer(token), id) }
    override suspend fun create(token: String, input: FoodInput) = request { api.create(bearer(token), input) }
    override suspend fun update(token: String, id: Long, input: FoodInput) = request { api.update(bearer(token), id, input) }
    override suspend fun delete(token: String, id: Long) { request { val r = api.delete(bearer(token), id); if (!r.isSuccessful) throw HttpException(r) } }
    override suspend fun complete(token: String, id: Long, status: FoodStatus) = request { api.complete(bearer(token), id, StatusInput(status)) }
    override suspend fun history(token: String, filter: HistoryFilter) = request { api.history(bearer(token), filter.month, filter.status?.name) }
    override suspend fun statistics(token: String, month: String) = request { api.statistics(bearer(token), month) }
}
