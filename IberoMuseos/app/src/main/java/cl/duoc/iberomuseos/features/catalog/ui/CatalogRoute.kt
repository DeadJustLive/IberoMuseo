// @pca:start
// @id(feature.catalog.route)
// @kind(component)
// @limit(lines: 175)
// @contract(composable: CatalogRoute(viewModel, targetCategory, onTargetCategoryConsumed, onItemClick, onAddToCart, onOpenFavorites, onOpenScanner, resetTrigger, modifier))
// @relates(feature.catalog.state)
// @relates(feature.catalog.viewmodel)
// @relates(feature.catalog.screen)
// @relates(feature.catalog.model)
// @relates(feature.catalog.filterdialog)
// @desc(Route stateful del Catálogo: conecta ViewModel, soporta resetTrigger de navbar, targetCategory de paneles, abre FilterFullScreenDialog y expone callbacks)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.features.catalog.data.CatalogSampleData
import cl.duoc.iberomuseos.features.catalog.model.CatalogCategory
import cl.duoc.iberomuseos.features.catalog.model.CatalogProduct
import cl.duoc.iberomuseos.features.catalog.model.formatClpPrice
import cl.duoc.iberomuseos.features.catalog.ui.components.FilterFullScreenDialog
import cl.duoc.iberomuseos.features.catalog.viewmodel.CatalogViewModel

@Composable
fun CatalogRoute(
    modifier: Modifier = Modifier,
    viewModel: CatalogViewModel = viewModel(),
    targetCategory: CatalogCategory? = null,
    onTargetCategoryConsumed: () -> Unit = {},
    onItemClick: (String) -> Unit = {},
    onAddToCart: (String) -> Unit = {},
    onOpenFavorites: () -> Unit = {},
    onOpenScanner: () -> Unit = {},
    resetTrigger: Int = 0,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var selectedTab by rememberSaveable { mutableStateOf(CatalogTabType.COURSES) }
    var showFilterDialog by remember { mutableStateOf(false) }
    var lastHandledResetTrigger by rememberSaveable { mutableIntStateOf(resetTrigger) }

    LaunchedEffect(resetTrigger) {
        if (resetTrigger > lastHandledResetTrigger) {
            lastHandledResetTrigger = resetTrigger
            query = ""
            viewModel.resetToCategoryHome()
        }
    }

    LaunchedEffect(targetCategory, uiState) {
        val target = targetCategory
        if (target != null && uiState is CatalogUiState.Success) {
            when (target) {
                CatalogCategory.COURSES -> selectedTab = CatalogTabType.COURSES
                CatalogCategory.MATERIALS -> selectedTab = CatalogTabType.MATERIALS
                CatalogCategory.PUBLICATIONS, CatalogCategory.MERCH -> selectedTab = CatalogTabType.PUBLICATIONS
            }
            viewModel.onSelectCategory(target)
            onTargetCategoryConsumed()
        }
    }

    val success = uiState as? CatalogUiState.Success
    var draftCategory by remember(success?.selectedCategory) { mutableStateOf(success?.selectedCategory) }
    var draftMaxPrice by remember(success?.maxPriceClp) { mutableStateOf(success?.maxPriceClp) }
    var draftOnlyVirtual by remember(success?.onlyVirtual) { mutableStateOf(success?.onlyVirtual ?: false) }

    val countsByCategory = remember(success) {
        val products = success?.allProducts.orEmpty().ifEmpty { CatalogSampleData.allProducts }
        CatalogCategory.entries.associateWith { cat -> products.count { it.category == cat } }
    }

    val isCategoryHomeMode = success != null &&
        success.selectedCategory == null &&
        !success.showAllProducts &&
        query.isBlank()

    val cards = remember(uiState, query, favoriteIds) {
        mapProductsToCards(uiState = uiState, query = query, favoriteIds = favoriteIds)
    }

    CatalogScreen(
        modifier = modifier,
        uiState = uiState,
        cards = cards,
        query = query,
        selectedTab = selectedTab,
        onTabSelected = { selectedTab = it },
        onQueryChanged = { query = it },
        onFilterClick = { showFilterDialog = true },
        onItemClick = { id, _ -> onItemClick(id) },
        onToggleFavorite = { id, _ -> viewModel.onToggleFavorite(id) },
        onAddToCart = { id, _ -> onAddToCart(id) },
        onRetry = viewModel::retry,
        isCategoryHomeMode = isCategoryHomeMode,
        countsByCategory = countsByCategory,
        selectedCategory = success?.selectedCategory,
        onSelectCategory = viewModel::onSelectCategory,
        onShowAllProducts = viewModel::onShowAllProducts,
        onBackToCategories = {
            query = ""
            viewModel.onBackToCategories()
        },
        onOpenFavorites = onOpenFavorites,
        onOpenScanner = onOpenScanner,
        hasActiveFilters = success?.hasActiveFilters == true,
    )

    FilterFullScreenDialog(
        isOpen = showFilterDialog,
        selectedCategory = draftCategory,
        maxPriceClp = draftMaxPrice,
        onlyVirtual = draftOnlyVirtual,
        onSelectCategory = { draftCategory = it },
        onSelectMaxPrice = { draftMaxPrice = it },
        onToggleOnlyVirtual = { draftOnlyVirtual = it },
        onDismiss = { showFilterDialog = false },
        onApply = {
            viewModel.onApplyFilters(draftCategory, draftMaxPrice, draftOnlyVirtual)
            showFilterDialog = false
        },
        onClearAll = {
            draftCategory = null
            draftMaxPrice = null
            draftOnlyVirtual = false
            viewModel.onClearFilters()
            showFilterDialog = false
        },
    )
}

private fun mapProductsToCards(
    uiState: CatalogUiState,
    query: String,
    favoriteIds: Set<String>,
): List<CatalogCardModel> {
    val success = uiState as? CatalogUiState.Success ?: return emptyList()
    val source: List<CatalogProduct> = success.allProducts.ifEmpty { CatalogSampleData.allProducts }
    return source
        .filter { product ->
            (success.selectedCategory == null || product.category == success.selectedCategory) &&
                (success.maxPriceClp == null || product.price <= success.maxPriceClp) &&
                (!success.onlyVirtual || product.isVirtual) &&
                (query.isBlank() || product.title.contains(query, ignoreCase = true) || product.subtitle.contains(query, ignoreCase = true))
        }
        .map { product ->
            CatalogCardModel(
                id = product.id,
                type = product.category.name,
                title = product.title,
                imageUrl = product.imageUrl,
                metadata = product.subtitle,
                priceLabel = formatClpPrice(product.price),
                isFavorite = product.id in favoriteIds,
                modalityBadge = product.modalityBadge,
            )
        }
}
