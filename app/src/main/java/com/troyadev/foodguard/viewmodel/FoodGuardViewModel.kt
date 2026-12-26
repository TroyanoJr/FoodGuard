package com.troyadev.foodguard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.troyadev.foodguard.data.model.*
import com.troyadev.foodguard.data.repository.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

sealed interface LoadState<out T> {
    object Idle : LoadState<Nothing>
    object Loading : LoadState<Nothing>
    data class Data<T>(val value: T) : LoadState<T>
    data class Error(val failure: FoodFailure) : LoadState<Nothing>
}
enum class MutationKind { CREATE, UPDATE, DELETE, COMPLETE }
sealed interface MutationState {
    object Idle : MutationState
    object Loading : MutationState
    data class Success(val kind: MutationKind, val id: Long) : MutationState
    data class Error(val failure: FoodFailure) : MutationState
}

// Activity-scoped, all public methods called on Main. Token never exposed through UI state.
class FoodGuardViewModel(private val repository: FoodRepository = FoodRepositoryImpl()) : ViewModel() {
    private var token: String? = null
    private var epoch = 0L
    private val jobs = mutableMapOf<String, Job>()
    private val _account = MutableStateFlow<Account?>(null)
    val account = _account.asStateFlow()
    private val _auth = MutableStateFlow<LoadState<Account>>(LoadState.Idle)
    val auth = _auth.asStateFlow()
    private val _sessionMessage = MutableStateFlow<String?>(null)
    val sessionMessage = _sessionMessage.asStateFlow()
    private val _dashboard = MutableStateFlow<LoadState<Dashboard>>(LoadState.Idle)
    val dashboard = _dashboard.asStateFlow()
    private val _inventory = MutableStateFlow<LoadState<List<FoodView>>>(LoadState.Idle)
    val inventory = _inventory.asStateFlow()
    private val _detail = MutableStateFlow<LoadState<FoodView>>(LoadState.Idle)
    val detail = _detail.asStateFlow()
    private val _history = MutableStateFlow<LoadState<List<FoodView>>>(LoadState.Idle)
    val history = _history.asStateFlow()
    private val _statistics = MutableStateFlow<LoadState<Statistics>>(LoadState.Idle)
    val statistics = _statistics.asStateFlow()
    private val _inventoryFilter = MutableStateFlow(InventoryFilter())
    val inventoryFilter = _inventoryFilter.asStateFlow()
    private val _historyFilter = MutableStateFlow(HistoryFilter())
    val historyFilter = _historyFilter.asStateFlow()
    private val _statisticsMonth = MutableStateFlow(BusinessDates.month())
    val statisticsMonth = _statisticsMonth.asStateFlow()
    private val _mutation = MutableStateFlow<MutationState>(MutationState.Idle)
    val mutation = _mutation.asStateFlow()
    private val _revision = MutableStateFlow(0L)
    val revision = _revision.asStateFlow()

    private fun failure(e: Exception) = (e as? FoodRequestException)?.failure ?: FoodFailure(null, "UNEXPECTED", "操作失败，请重试")
    private fun resetReads() {
        listOf("dashboard", "inventory", "detail", "history", "statistics").forEach { jobs.remove(it)?.cancel() }
        _dashboard.value = LoadState.Idle; _inventory.value = LoadState.Idle; _detail.value = LoadState.Idle
        _history.value = LoadState.Idle; _statistics.value = LoadState.Idle
    }
    fun logout(message: String? = null) {
        epoch++
        jobs.values.forEach { it.cancel() }; jobs.clear()
        token = null
        resetReads()
        _inventoryFilter.value = InventoryFilter(); _historyFilter.value = HistoryFilter()
        _statisticsMonth.value = BusinessDates.month()
        _mutation.value = MutationState.Idle; _auth.value = LoadState.Idle
        _sessionMessage.value = message
        _account.value = null
    }
    fun clearSessionMessage() { _sessionMessage.value = null }
    fun clearAuthError() { if (_auth.value is LoadState.Error) _auth.value = LoadState.Idle }
    fun clearMutation() { if (_mutation.value !is MutationState.Loading) _mutation.value = MutationState.Idle }
    fun authenticate(register: Boolean, username: String, password: String, confirmation: String? = null) {
        if (token != null || jobs["auth"]?.isActive == true) return
        val errors = FoodValidation.credentials(username, password, if (register) confirmation ?: "" else null)
        if (errors.isNotEmpty()) { _auth.value = LoadState.Error(FoodFailure(null, "VALIDATION_ERROR", "请检查输入的信息", errors)); return }
        val current = epoch
        _sessionMessage.value = null; _auth.value = LoadState.Loading
        jobs["auth"] = viewModelScope.launch {
            try {
                val r = repository.authenticate(register, Credentials(username, password))
                ensureActive()
                if (epoch != current) return@launch
                token = r.token
                val account = Account(r.userId, r.username)
                _auth.value = LoadState.Data(account); _account.value = account
            } catch (e: CancellationException) { throw e } catch (e: Exception) {
                ensureActive(); if (epoch == current) _auth.value = LoadState.Error(failure(e))
            }
        }
    }
    private fun <T> read(key: String, state: MutableStateFlow<LoadState<T>>, delayMs: Long = 0, block: suspend (String) -> T) {
        val t = token ?: return
        val current = epoch
        jobs.remove(key)?.cancel()
        state.value = LoadState.Loading
        jobs[key] = viewModelScope.launch {
            try {
                if (delayMs > 0) delay(delayMs)
                val value = block(t)
                ensureActive(); if (epoch == current) state.value = LoadState.Data(value)
            } catch (e: CancellationException) { throw e } catch (e: Exception) {
                ensureActive(); if (epoch != current) return@launch
                val f = failure(e)
                if (f.httpStatus == 401) logout("登录已失效，请重新登录") else state.value = LoadState.Error(f)
            }
        }
    }
    fun loadDashboard() = read("dashboard", _dashboard) { repository.dashboard(it) }
    fun loadInventory(filter: InventoryFilter = _inventoryFilter.value, debounce: Boolean = false) {
        _inventoryFilter.value = filter
        read("inventory", _inventory, if (debounce) 300 else 0) { repository.inventory(it, filter) }
    }
    fun loadDetail(id: Long) = read("detail", _detail) {
        repository.detail(it, id).also { food ->
            if (food.id != id) throw FoodRequestException(FoodFailure(null, "DETAIL_ID_MISMATCH", "食品信息不一致，请刷新后重试"))
        }
    }
    fun loadHistory(filter: HistoryFilter = _historyFilter.value) {
        _historyFilter.value = filter
        read("history", _history) { repository.history(it, filter) }
    }
    fun loadStatistics(month: String = _statisticsMonth.value) {
        if (!BusinessDates.validMonth(month)) return
        _statisticsMonth.value = month
        read("statistics", _statistics) { repository.statistics(it, month) }
    }
    private fun mutate(kind: MutationKind, block: suspend (String) -> Long) {
        val t = token ?: return
        if (jobs["mutation"]?.isActive == true || (_mutation.value is MutationState.Loading || _mutation.value is MutationState.Success)) return
        val current = epoch
        _mutation.value = MutationState.Loading
        jobs["mutation"] = viewModelScope.launch {
            try {
                val id = block(t)
                ensureActive(); if (epoch != current) return@launch
                resetReads(); _mutation.value = MutationState.Success(kind, id); _revision.value++
            } catch (e: CancellationException) { throw e } catch (e: Exception) {
                ensureActive(); if (epoch != current) return@launch
                val f = failure(e)
                if (f.httpStatus == 401) logout("登录已失效，请重新登录") else _mutation.value = MutationState.Error(f)
            }
        }
    }
    fun saveFood(draft: FoodDraft, id: Long? = null) {
        if (_mutation.value is MutationState.Loading || _mutation.value is MutationState.Success) return
        val validation = FoodValidation.food(draft)
        val input = validation.input
        if (input == null) { _mutation.value = MutationState.Error(FoodFailure(null, "VALIDATION_ERROR", "请检查输入的信息", validation.errors)); return }
        mutate(if (id == null) MutationKind.CREATE else MutationKind.UPDATE) { t ->
            if (id == null) repository.create(t, input).id else repository.update(t, id, input).id
        }
    }
    fun deleteFood(id: Long) = mutate(MutationKind.DELETE) { repository.delete(it, id); id }
    fun completeFood(id: Long, status: FoodStatus) {
        if (status == FoodStatus.ACTIVE) return
        mutate(MutationKind.COMPLETE) { repository.complete(it, id, status).id }
    }
}
