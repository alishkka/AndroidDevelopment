package com.example.capitallog

import com.example.capitallog.domain.model.ExchangeRate
import com.example.capitallog.domain.repository.ExchangeRateRepository
import com.example.capitallog.domain.usecase.ObserveExchangeRatesUseCase
import com.example.capitallog.domain.usecase.RefreshExchangeRatesUseCase
import com.example.capitallog.presentation.rates.ExchangeRatesUiState
import com.example.capitallog.presentation.rates.ExchangeRatesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ExchangeRatesViewModelTest {

    // Фейк: cache играет роль таблицы Room, online — есть ли сеть.
    private class FakeRepository(var online: Boolean) : ExchangeRateRepository {
        val cache = MutableStateFlow<List<ExchangeRate>>(emptyList())

        override fun observeRates(): Flow<List<ExchangeRate>> = cache

        override suspend fun refreshRates(): Int {
            if (!online) throw IOException("offline")
            cache.value = listOf(ExchangeRate("USD", 520.0, 1L), ExchangeRate("EUR", 560.0, 1L))
            return cache.value.size
        }
    }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(repository: FakeRepository) = ExchangeRatesViewModel(
        ObserveExchangeRatesUseCase(repository),
        RefreshExchangeRatesUseCase(repository),
    )

    @Test
    fun onlineLoadShowsRates() = runTest(UnconfinedTestDispatcher()) {
        val vm = viewModel(FakeRepository(online = true))
        backgroundScope.launch { vm.uiState.collect {} }

        val state = vm.uiState.value as ExchangeRatesUiState.Content
        assertEquals(listOf("USD", "EUR"), state.rates.map { it.currency })
        assertEquals(false, state.isOffline)
    }

    @Test
    fun offlineWithoutCacheShowsErrorAndRetryRecovers() = runTest(UnconfinedTestDispatcher()) {
        val repository = FakeRepository(online = false)
        val vm = viewModel(repository)
        backgroundScope.launch { vm.uiState.collect {} }
        assertEquals(ExchangeRatesUiState.Error, vm.uiState.value)

        repository.online = true
        vm.onRetry()
        assertTrue(vm.uiState.value is ExchangeRatesUiState.Content)
    }

    @Test
    fun offlineWithCacheShowsCachedRates() = runTest(UnconfinedTestDispatcher()) {
        val repository = FakeRepository(online = false)
        repository.cache.value = listOf(ExchangeRate("USD", 500.0, 1L))
        val vm = viewModel(repository)
        backgroundScope.launch { vm.uiState.collect {} }

        val state = vm.uiState.value as ExchangeRatesUiState.Content
        assertTrue(state.isOffline)
        assertEquals(500.0, state.rates.single().rateInTenge, 0.0)
    }

    @Test
    fun invalidRatesAreFilteredOut() = runTest(UnconfinedTestDispatcher()) {
        val repository = FakeRepository(online = false)
        repository.cache.value = listOf(ExchangeRate("USD", 500.0, 1L), ExchangeRate("XXX", 0.0, 1L))
        val vm = viewModel(repository)
        backgroundScope.launch { vm.uiState.collect {} }

        val state = vm.uiState.value as ExchangeRatesUiState.Content
        assertEquals(listOf("USD"), state.rates.map { it.currency })
    }
}
