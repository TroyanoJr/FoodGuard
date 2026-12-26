package com.troyadev.foodguard

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runCurrent
import com.troyadev.foodguard.data.model.BusinessDates
import com.troyadev.foodguard.data.model.Account
import com.troyadev.foodguard.data.model.AuthResponse
import com.troyadev.foodguard.data.model.Credentials
import com.troyadev.foodguard.data.model.Dashboard
import com.troyadev.foodguard.data.model.ExpiryStatus
import com.troyadev.foodguard.data.model.FoodCategory
import com.troyadev.foodguard.data.model.FoodDraft
import com.troyadev.foodguard.data.model.FoodInput
import com.troyadev.foodguard.data.model.FoodStatus
import com.troyadev.foodguard.data.model.FoodUnit
import com.troyadev.foodguard.data.model.FoodView
import com.troyadev.foodguard.data.model.HistoryFilter
import com.troyadev.foodguard.data.model.InventoryFilter
import com.troyadev.foodguard.data.model.Statistics
import com.troyadev.foodguard.data.model.StorageLocation
import com.troyadev.foodguard.data.repository.FoodFailure
import com.troyadev.foodguard.data.repository.FoodRepository
import com.troyadev.foodguard.data.repository.FoodRequestException
import com.troyadev.foodguard.viewmodel.FoodGuardViewModel
import com.troyadev.foodguard.viewmodel.LoadState
import com.troyadev.foodguard.viewmodel.MutationKind
import com.troyadev.foodguard.viewmodel.MutationState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal

@OptIn(ExperimentalCoroutinesApi::class)
class FoodGuardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakeFoodRepository
    private lateinit var viewModel: FoodGuardViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeFoodRepository()
        viewModel = FoodGuardViewModel(fakeRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun authenticate_success_updatesAccountState() = runTest {
        viewModel.authenticate(register = false, username = "demo_user", password = "password123")
        advanceUntilIdle()

        val auth = viewModel.auth.value
        val account = viewModel.account.value

        assertTrue(auth is LoadState.Data)
        assertEquals("demo_user", (auth as LoadState.Data).value.username)
        assertEquals("demo_user", account?.username)
    }

    @Test
    fun authenticate_validationFailure_setsErrorState() = runTest {
        viewModel.authenticate(register = false, username = "ab", password = "short")
        advanceUntilIdle()

        val auth = viewModel.auth.value
        assertTrue(auth is LoadState.Error)
        assertEquals("VALIDATION_ERROR", (auth as LoadState.Error).failure.code)
    }

    @Test
    fun logout_clearsAccountAndSessionState() = runTest {
        viewModel.authenticate(register = false, username = "demo_user", password = "password123")
        advanceUntilIdle()

        viewModel.logout("已退出登录")

        assertNull(viewModel.account.value)
        assertEquals("已退出登录", viewModel.sessionMessage.value)
        assertTrue(viewModel.auth.value is LoadState.Idle)
    }

    @Test
    fun saveFood_validDraft_executesCreateMutation() = runTest {
        viewModel.authenticate(register = false, username = "demo_user", password = "password123")
        advanceUntilIdle()

        val validDraft = FoodDraft(
            name = "苹果",
            category = FoodCategory.FRUIT,
            storageLocation = StorageLocation.ROOM_TEMPERATURE,
            quantity = "2.5",
            unit = FoodUnit.KILOGRAM,
            purchasePrice = "12.00",
            purchaseDate = "2026-12-24",
            expirationDate = "2026-12-30"
        )

        viewModel.saveFood(validDraft)
        advanceUntilIdle()

        val mutation = viewModel.mutation.value
        assertTrue(mutation is MutationState.Success)
        assertEquals(MutationKind.CREATE, (mutation as MutationState.Success).kind)
        assertEquals(101L, mutation.id)
    }

    @Test
    fun mutationIncrementsRevisionAndResetsReadStates() = runTest {
        viewModel.authenticate(register = false, username = "demo_user", password = "password123")
        advanceUntilIdle()

        viewModel.loadDashboard()
        viewModel.loadInventory()
        advanceUntilIdle()
        assertTrue(viewModel.dashboard.value is LoadState.Data)
        assertTrue(viewModel.inventory.value is LoadState.Data)
        val initialRevision = viewModel.revision.value
        viewModel.completeFood(101L, FoodStatus.CONSUMED)
        advanceUntilIdle()

        assertEquals(initialRevision + 1, viewModel.revision.value)
        assertTrue(viewModel.dashboard.value is LoadState.Idle)
        assertTrue(viewModel.inventory.value is LoadState.Idle)
    }

    @Test
    fun latestInventoryFilterWins() = runTest {
        viewModel.authenticate(register = false, username = "demo_user", password = "password123")
        advanceUntilIdle()

        viewModel.loadInventory(InventoryFilter(q = "奶"), debounce = true)
        viewModel.loadInventory(InventoryFilter(q = "果"), debounce = false)
        advanceUntilIdle()

        assertEquals("果", viewModel.inventoryFilter.value.q)
        assertEquals(listOf("果"), fakeRepository.inventoryQueries)
        val data = viewModel.inventory.value as LoadState.Data
        assertEquals("果", data.value.single().name)
    }

    @Test
    fun obsoleteInFlightSearchIsCancelledAndCannotPublish() = runTest {
        viewModel.authenticate(false, "demo_user", "password123")
        advanceUntilIdle()
        fakeRepository.searchGate = CompletableDeferred()
        viewModel.loadInventory(InventoryFilter(q = "old"))
        runCurrent()
        assertEquals(listOf("old"), fakeRepository.inventoryQueries)
        viewModel.loadInventory(InventoryFilter(q = "new"))
        advanceUntilIdle()
        assertTrue(fakeRepository.oldSearchCancelled)
        val data = viewModel.inventory.value as LoadState.Data
        assertEquals("new", data.value.single().name)
    }

    @Test
    fun duplicateMutationBlockedUntilSuccessConsumed() = runTest {
        viewModel.authenticate(false, "demo_user", "password123")
        advanceUntilIdle()
        fakeRepository.writeGate = CompletableDeferred()
        val draft = FoodDraft(name = "苹果", category = FoodCategory.FRUIT,
            storageLocation = StorageLocation.ROOM_TEMPERATURE, quantity = "2.5", unit = FoodUnit.KILOGRAM,
            purchasePrice = "12.00", purchaseDate = BusinessDates.today(), expirationDate = BusinessDates.today())
        viewModel.saveFood(draft)
        runCurrent()
        viewModel.saveFood(draft)
        assertEquals(1, fakeRepository.createCalls)
        fakeRepository.writeGate!!.complete(Unit)
        advanceUntilIdle()
        assertTrue(viewModel.mutation.value is MutationState.Success)
        viewModel.saveFood(draft)
        advanceUntilIdle()
        assertEquals(1, fakeRepository.createCalls)
        viewModel.clearMutation()
        viewModel.saveFood(draft)
        advanceUntilIdle()
        assertEquals(2, fakeRepository.createCalls)
    }

    @Test
    fun logoutCancelsInFlightReadsAndNextAccountStartsEmpty() = runTest {
        viewModel.authenticate(false, "demo_user", "password123")
        advanceUntilIdle()
        fakeRepository.searchGate = CompletableDeferred()
        viewModel.loadInventory(InventoryFilter(q = "old"))
        runCurrent()
        viewModel.logout()
        viewModel.authenticate(false, "another_user", "password123")
        advanceUntilIdle()
        assertTrue(fakeRepository.oldSearchCancelled)
        assertEquals("another_user", viewModel.account.value?.username)
        assertEquals(InventoryFilter(), viewModel.inventoryFilter.value)
        assertTrue(viewModel.inventory.value is LoadState.Idle)
        assertTrue(viewModel.dashboard.value is LoadState.Idle)
        assertTrue(viewModel.detail.value is LoadState.Idle)
        assertTrue(viewModel.history.value is LoadState.Idle)
        assertTrue(viewModel.statistics.value is LoadState.Idle)
    }

    @Test
    fun detailRejectsMismatchedResponseIdentity() = runTest {
        viewModel.authenticate(false, "demo_user", "password123")
        advanceUntilIdle()
        fakeRepository.detailResponseId = 99L
        viewModel.loadDetail(101L)
        advanceUntilIdle()
        assertEquals("DETAIL_ID_MISMATCH", (viewModel.detail.value as LoadState.Error).failure.code)
        fakeRepository.detailResponseId = 101L
        viewModel.loadDetail(101L)
        advanceUntilIdle()
        assertEquals(101L, (viewModel.detail.value as LoadState.Data).value.id)
    }

    @Test
    fun unauthorizedResponse_triggersAutomaticLogout() = runTest {
        viewModel.authenticate(register = false, username = "demo_user", password = "password123")
        advanceUntilIdle()

        fakeRepository.shouldReturn401 = true
        viewModel.loadDashboard()
        advanceUntilIdle()

        assertNull(viewModel.account.value)
        assertEquals("登录已失效，请重新登录", viewModel.sessionMessage.value)
    }
}

class FakeFoodRepository : FoodRepository {
    var shouldReturn401 = false
    var searchGate: CompletableDeferred<Unit>? = null
    var writeGate: CompletableDeferred<Unit>? = null
    var oldSearchCancelled = false
    var createCalls = 0
    var detailResponseId: Long? = null
    val inventoryQueries = mutableListOf<String>()

    override suspend fun authenticate(register: Boolean, credentials: Credentials): AuthResponse {
        return AuthResponse(
            token = "fake_jwt_token",
            tokenType = "Bearer",
            expiresIn = 86400,
            userId = 1L,
            username = credentials.username
        )
    }

    override suspend fun dashboard(token: String): Dashboard {
        if (shouldReturn401) {
            throw FoodRequestException(FoodFailure(401, "UNAUTHORIZED", "登录已失效，请重新登录"))
        }
        return Dashboard(
            username = "demo_user",
            today = "2026-12-25",
            activeCount = 2,
            validCount = 2,
            soonCount = 0,
            todayCount = 0,
            expiredCount = 0,
            recommendations = emptyList(),
            expiredFoods = emptyList(),
            consumedCount = 1,
            wastedCount = 0,
            utilizationRate = BigDecimal("100.0")
        )
    }

    override suspend fun inventory(token: String, filter: InventoryFilter): List<FoodView> {
        inventoryQueries += filter.q
        if (filter.q == "old") {
            try { searchGate?.await() } finally { oldSearchCancelled = searchGate?.isCompleted == false }
        }
        return listOf(complete(token, 101L, FoodStatus.ACTIVE).copy(name = filter.q, completedAt = null))
    }
    override suspend fun detail(token: String, id: Long): FoodView {
        val responseId = detailResponseId ?: throw FoodRequestException(FoodFailure(404, "FOOD_NOT_FOUND", "食品不存在"))
        return complete(token, responseId, FoodStatus.ACTIVE).copy(completedAt = null)
    }

    override suspend fun create(token: String, input: FoodInput): FoodView {
        createCalls++
        writeGate?.await()
        return FoodView(
            id = 101L,
            name = input.name,
            category = input.category,
            storageLocation = input.storageLocation,
            quantity = input.quantity,
            unit = input.unit,
            purchasePrice = input.purchasePrice,
            purchaseDate = input.purchaseDate,
            expirationDate = input.expirationDate,
            status = FoodStatus.ACTIVE,
            completedAt = null,
            daysLeft = 5,
            expiryStatus = ExpiryStatus.VALID
        )
    }

    override suspend fun update(token: String, id: Long, input: FoodInput): FoodView {
        return create(token, input).copy(id = id)
    }

    override suspend fun delete(token: String, id: Long) {}

    override suspend fun complete(token: String, id: Long, status: FoodStatus): FoodView {
        return FoodView(
            id = id,
            name = "已完成食品",
            category = FoodCategory.OTHER,
            storageLocation = StorageLocation.ROOM_TEMPERATURE,
            quantity = BigDecimal.ONE,
            unit = FoodUnit.PIECE,
            purchasePrice = BigDecimal.TEN,
            purchaseDate = "2026-12-20",
            expirationDate = "2026-12-25",
            status = status,
            completedAt = "2026-12-25T10:00:00Z",
            daysLeft = 0,
            expiryStatus = ExpiryStatus.TODAY
        )
    }

    override suspend fun history(token: String, filter: HistoryFilter): List<FoodView> = emptyList()
    override suspend fun statistics(token: String, month: String): Statistics {
        return Statistics(
            month = month,
            consumedCount = 1,
            wastedCount = 0,
            utilizationRate = BigDecimal("100.0"),
            totalLoss = BigDecimal.ZERO,
            weeklyTrend = emptyList(),
            wasteByCategory = emptyList()
        )
    }
}
