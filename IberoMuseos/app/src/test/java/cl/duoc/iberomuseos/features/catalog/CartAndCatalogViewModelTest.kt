package cl.duoc.iberomuseos.features.catalog

import cl.duoc.iberomuseos.core.network.api.IberoMuseosApiService
import cl.duoc.iberomuseos.core.network.api.RemoteCatalogItemDto
import cl.duoc.iberomuseos.features.cart.data.CartSampleData
import cl.duoc.iberomuseos.features.cart.data.InMemoryCartRepository
import cl.duoc.iberomuseos.features.cart.ui.CartUiState
import cl.duoc.iberomuseos.features.cart.viewmodel.CartViewModel
import cl.duoc.iberomuseos.features.catalog.model.CatalogCategory
import cl.duoc.iberomuseos.features.catalog.ui.CatalogUiState
import cl.duoc.iberomuseos.features.catalog.viewmodel.CatalogViewModel
import cl.duoc.iberomuseos.features.shipping.model.ShippingDestination
import cl.duoc.iberomuseos.features.shipping.ui.ShippingLabScenario
import cl.duoc.iberomuseos.features.shipping.ui.ShippingUiState
import cl.duoc.iberomuseos.features.shipping.viewmodel.ShippingViewModel
import cl.duoc.iberomuseos.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CartAndCatalogViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `CatalogViewModel navega categorias filtros y errores`() = runTest {
        val api = mockk<IberoMuseosApiService>()
        coEvery { api.getCatalogProducts() } returns emptyList()
        val vm = CatalogViewModel(backendApi = api, ioDispatcher = Dispatchers.Unconfined)
        advanceUntilIdle()
        assertTrue(vm.uiState.value is CatalogUiState.Success)

        vm.onSelectCategory(CatalogCategory.COURSES)
        val catState = vm.uiState.value as CatalogUiState.Success
        assertEquals(CatalogCategory.COURSES, catState.selectedCategory)

        vm.onApplyFilters(CatalogCategory.COURSES, maxPriceClp = 50000.0, onlyVirtual = true)
        assertTrue((vm.uiState.value as CatalogUiState.Success).hasActiveFilters)

        vm.onClearFilters()
        vm.onBackToCategories()
        vm.simulateApiError()
        assertTrue(vm.uiState.value is CatalogUiState.Error)

        vm.retry()
        advanceUntilIdle()
        assertTrue(vm.uiState.value is CatalogUiState.Success)
    }

    @Test
    fun `CartViewModel e InMemoryCartRepository incrementan decrementan y limpian`() = runTest {
        val repo = InMemoryCartRepository(CartSampleData.items)
        val vm = CartViewModel(repo)
        advanceUntilIdle()

        val initialState = vm.uiState.value
        assertTrue(initialState is CartUiState.Success)
        val firstId = (initialState as CartUiState.Success).items.first().id

        vm.onIncrement(firstId)
        vm.onDecrement(firstId)
        vm.onRemove(firstId)
        advanceUntilIdle()

        repo.clear()
        advanceUntilIdle()
        assertTrue(vm.uiState.value is CartUiState.Empty)
    }

    @Test
    fun `ShippingViewModel calcula cotizaciones y maneja escenarios de error`() = runTest {
        val vm = ShippingViewModel()
        vm.onDestinationChange(ShippingDestination.MEXICO)
        vm.onWeightInputChange("5.0")
        assertTrue(vm.uiState.value is ShippingUiState.Success)

        vm.applyScenario(ShippingLabScenario.API_ERROR)
        assertTrue(vm.uiState.value is ShippingUiState.Error)

        vm.useCachedRates()
        assertTrue(vm.uiState.value is ShippingUiState.Success)
    }
}
