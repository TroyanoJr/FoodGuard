package com.troyadev.foodguard

import com.google.gson.Gson
import com.troyadev.foodguard.data.model.HealthResponse
import com.troyadev.foodguard.data.remote.HealthApiService
import com.troyadev.foodguard.data.repository.HealthRepositoryImpl
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class HealthRepositoryTest {
    private fun repository(block: suspend () -> HealthResponse) =
        HealthRepositoryImpl { object : HealthApiService {
            override suspend fun checkHealth(): HealthResponse = block()
        } }

    @Test fun acceptsExpectedHealth() = runBlocking {
        val result = repository { HealthResponse("UP", "foodguard") }.getHealthStatus()
        assertEquals(HealthResponse("UP", "foodguard"), result.getOrThrow())
    }

    @Test fun rejectsWrongStatus() = runBlocking {
        assertTrue(repository { HealthResponse("DOWN", "foodguard") }.getHealthStatus().isFailure)
    }

    @Test fun rejectsWrongApplication() = runBlocking {
        assertTrue(repository { HealthResponse("UP", "other") }.getHealthStatus().isFailure)
    }

    @Test fun rejectsMissingJsonFields() = runBlocking {
        val malformed = Gson().fromJson("{}", HealthResponse::class.java)
        assertTrue(repository { malformed }.getHealthStatus().isFailure)
    }

    @Test fun reportsNetworkFailure() = runBlocking {
        val exception = IOException("offline")
        assertSame(exception, repository { throw exception }.getHealthStatus().exceptionOrNull())
    }

    @Test fun propagatesCancellation() = runBlocking {
        try {
            repository { throw CancellationException("cancelled") }.getHealthStatus()
            fail("Cancellation must propagate")
        } catch (_: CancellationException) {
            // Expected.
        }
    }
}
