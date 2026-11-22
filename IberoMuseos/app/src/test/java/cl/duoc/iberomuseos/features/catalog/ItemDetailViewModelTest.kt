package cl.duoc.iberomuseos.features.catalog

import cl.duoc.iberomuseos.core.network.external.ExchangeRateApiService
import cl.duoc.iberomuseos.core.network.external.ExchangeRateResponseDto
import cl.duoc.iberomuseos.features.catalog.data.CatalogSampleData
import cl.duoc.iberomuseos.features.catalog.ui.detail.ItemDetailUiState
import cl.duoc.iberomuseos.features.catalog.viewmodel.ItemDetailViewModel
import cl.duoc.iberomuseos.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ItemDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val exchangeRateApi: ExchangeRateApiService = mockk()

    @Test
    fun `loadItem obtiene tasas de cambio externas y actualiza foreignPricesLabel`() = runTest {
        coEvery { exchangeRateApi.getClpRates() } returns ExchangeRateResponseDto(
            result = "success",
            baseCode = "CLP",
            rates = mapOf("USD" to 0.0011, "EUR" to 0.0010),
        )

        val vm = ItemDetailViewModel(exchangeRateApi, Dispatchers.Unconfined)
        advanceUntilIdle()

        val state = vm.uiState.value
        assertTrue(state is ItemDetailUiState.Success)
        val success = state as ItemDetailUiState.Success
        assertNotNull(success.foreignPricesLabel)
        assertTrue(success.foreignPricesLabel!!.contains("US$"))
        assertTrue(success.foreignPricesLabel!!.contains("€"))
    }

    @Test
    fun `incrementar y decrementar cantidad respeta limites en producto fisico`() = runTest {
        coEvery { exchangeRateApi.getClpRates() } throws RuntimeException("offline")

        val physicalId = CatalogSampleData.materials.first().id
        val vm = ItemDetailViewModel(exchangeRateApi, Dispatchers.Unconfined)
        vm.loadItem(physicalId)
        advanceUntilIdle()

        val initial = vm.uiState.value as ItemDetailUiState.Success
        assertEquals(1, initial.quantity)

        vm.onIncrementQty()
        assertEquals(2, (vm.uiState.value as ItemDetailUiState.Success).quantity)

        vm.onDecrementQty()
        assertEquals(1, (vm.uiState.value as ItemDetailUiState.Success).quantity)

        vm.onAddToCartFeedback()
        assertNotNull((vm.uiState.value as ItemDetailUiState.Success).addedFeedback)
    }
}
