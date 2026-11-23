// @pca:start
// @id(home.screen)
// @kind(component)
// @limit(lines: 285)
// @contract(composable: HomeScreen(uiState, onNavigateTo, onRetry, modifier, recentlyViewed, onOpenItemDetail, onNavigateToCategory))
// @relates(home.uistate)
// @relates(home.models)
// @relates(home.sampledata)
// @relates(home.artpanel)
// @relates(home.activeordercard)
// @relates(home.featuredcoursecard)
// @relates(home.recentlyviewed)
// @relates(feature.catalog.model)
// @relates(feature.shell.destination)
// @relates(data.local.session)
// @relates(feature.auth.benefits.dialog)
// @relates(core.theme)
// @desc(Pantalla de inicio stateless: paneles de acceso, slot de pedido o destacado, modal de beneficios por rol y vistos recientemente)
// @pca:end
package cl.duoc.iberomuseos.features.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.data.local.UserSessionStore
import cl.duoc.iberomuseos.features.auth.model.UserRole
import cl.duoc.iberomuseos.features.admin.ui.AdminRequestsUiState
import cl.duoc.iberomuseos.features.admin.ui.components.HomeAdminOverviewPanel
import cl.duoc.iberomuseos.features.admin.ui.toDashboardSummary
import cl.duoc.iberomuseos.features.admin.ui.toDiagnosticMessage
import cl.duoc.iberomuseos.features.admin.ui.toSecurityState
import cl.duoc.iberomuseos.features.auth.ui.components.RoleBenefitsWelcomeDialog
import cl.duoc.iberomuseos.features.catalog.model.CatalogCategory
import cl.duoc.iberomuseos.features.home.data.HomeSampleData
import cl.duoc.iberomuseos.features.home.model.HomePanel
import cl.duoc.iberomuseos.features.home.model.RecentItemKind
import cl.duoc.iberomuseos.features.home.model.RecentlyViewedItem
import cl.duoc.iberomuseos.features.home.ui.components.AcquiredItemsSection
import cl.duoc.iberomuseos.features.home.ui.components.ActiveOrderCard
import cl.duoc.iberomuseos.features.home.ui.components.ArtPanel
import cl.duoc.iberomuseos.features.home.ui.components.ExternalArtworksSection
import cl.duoc.iberomuseos.features.home.ui.components.FeaturedCourseCard
import cl.duoc.iberomuseos.features.home.ui.components.OrdersAccessCard
import cl.duoc.iberomuseos.features.home.ui.components.RecentlyViewedSection
import cl.duoc.iberomuseos.features.shell.navigation.Destination

private val HERO_PANEL_HEIGHT = 190.dp
private val WIDE_PANEL_HEIGHT = 155.dp
private val COMPACT_PANEL_HEIGHT = 145.dp

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onNavigateTo: (Destination) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    recentlyViewed: List<RecentlyViewedItem> = HomeSampleData.recentlyViewedFlow.value,
    onOpenItemDetail: (String) -> Unit = { onNavigateTo(Destination.CATALOG) },
    onNavigateToCategory: (CatalogCategory) -> Unit = {},
    isAdmin: Boolean = false,
    adminUiState: AdminRequestsUiState? = null,
    onRefreshAdminToken: () -> Unit = {},
) {
    val session by UserSessionStore.sessionFlow.collectAsStateWithLifecycle()
    var showBenefitsDialog by rememberSaveable { mutableStateOf(session.hasDiscount) }

    if (showBenefitsDialog && session.hasDiscount) {
        RoleBenefitsWelcomeDialog(
            session = session,
            onDismiss = { showBenefitsDialog = false },
        )
    }

    when (uiState) {
        HomeUiState.Loading -> Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        HomeUiState.Empty -> HomeMessage(
            message = stringResource(R.string.home_empty_message),
            modifier = modifier,
        )
        is HomeUiState.Error -> HomeError(
            message = uiState.message,
            onRetry = onRetry,
            modifier = modifier,
        )
        is HomeUiState.Success -> HomeContent(
            state = uiState,
            recentlyViewed = recentlyViewed,
            onNavigateTo = onNavigateTo,
            onOpenItemDetail = onOpenItemDetail,
            onNavigateToCategory = onNavigateToCategory,
            isAdmin = isAdmin,
            adminUiState = adminUiState,
            onRefreshAdminToken = onRefreshAdminToken,
            pendingRequestedRole = if (session.role == UserRole.GENERAL) session.pendingRequestedRole else "",
            modifier = modifier,
        )
    }
}

@Composable
private fun HomeContent(
    state: HomeUiState.Success,
    recentlyViewed: List<RecentlyViewedItem>,
    onNavigateTo: (Destination) -> Unit,
    onOpenItemDetail: (String) -> Unit,
    onNavigateToCategory: (CatalogCategory) -> Unit,
    isAdmin: Boolean,
    adminUiState: AdminRequestsUiState?,
    onRefreshAdminToken: () -> Unit,
    pendingRequestedRole: String,
    modifier: Modifier = Modifier,
) {
    val panels = state.panels
    val onPanelClick: (HomePanel) -> Unit = { panel ->
        val target = panel.targetCategory
        if (target != null) {
            onNavigateToCategory(target)
        } else {
            onNavigateTo(panel.destination)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        if (pendingRequestedRole.isNotBlank()) {
            item(key = "pending_role_banner") {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillParentMaxWidth(),
                ) {
                    Text(
                        text = "Solicitud de rol '$pendingRequestedRole' pendiente de aprobación por un supervisor.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(spacing.sm),
                    )
                }
            }
        }
        if (isAdmin && adminUiState != null) {
            item(key = "admin_overview") {
                HomeAdminOverviewPanel(
                    summary = adminUiState.toDashboardSummary(),
                    security = adminUiState.toSecurityState(),
                    onOpenRequests = { onNavigateTo(Destination.ADMIN_REQUESTS) },
                    onRefreshToken = onRefreshAdminToken,
                    onOpenCatalogCrud = { onNavigateTo(Destination.ADMIN_CATALOG) },
                    diagnosticMessage = adminUiState.toDiagnosticMessage(),
                )
            }
        }
        panels.getOrNull(0)?.let { hero ->
            item(key = "hero") {
                ArtPanel(panel = hero, onClick = { onPanelClick(hero) }, panelHeight = HERO_PANEL_HEIGHT)
            }
        }
        panels.getOrNull(1)?.let { wide ->
            item(key = "wide") {
                ArtPanel(panel = wide, onClick = { onPanelClick(wide) }, panelHeight = WIDE_PANEL_HEIGHT)
            }
        }
        val dualPanels = panels.drop(2).take(2)
        if (dualPanels.isNotEmpty()) {
            item(key = "dual") {
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    dualPanels.forEach { panel ->
                        ArtPanel(
                            panel = panel,
                            onClick = { onPanelClick(panel) },
                            panelHeight = COMPACT_PANEL_HEIGHT,
                            compact = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
        val extraPanels = panels.drop(4)
        extraPanels.forEachIndexed { index, extraPanel ->
            item(key = "extra_panel_${extraPanel.destination.route}_$index") {
                ArtPanel(
                    panel = extraPanel,
                    onClick = { onPanelClick(extraPanel) },
                    panelHeight = WIDE_PANEL_HEIGHT,
                )
            }
        }
        item(key = "highlight") {
            val order = state.activeOrder
            if (order != null) {
                ActiveOrderCard(order = order, onClick = { onNavigateTo(Destination.ORDERS) })
            } else {
                OrdersAccessCard(onClick = { onNavigateTo(Destination.ORDERS) })
            }
        }
        state.featuredCourse?.let { course ->
            item(key = "featured_course") {
                FeaturedCourseCard(course = course, onClick = { onOpenItemDetail(course.id) })
            }
        }
        item(key = "acquired_items") {
            AcquiredItemsSection(
                onOpenLibrary = { onNavigateTo(Destination.MY_LIBRARY) },
                onOpenOrders = { onNavigateTo(Destination.ORDERS) },
            )
        }
        if (recentlyViewed.isNotEmpty()) {
            item(key = "recently_viewed") {
                RecentlyViewedSection(
                    items = recentlyViewed,
                    onItemClick = { recent ->
                        when (recent.kind) {
                            RecentItemKind.MUSEUM -> onNavigateTo(Destination.MAP)
                            RecentItemKind.COURSE, RecentItemKind.PRODUCT -> onOpenItemDetail(recent.id)
                        }
                    },
                )
            }
        }
        if (state.externalArtworks.isNotEmpty()) {
            item(key = "external_artworks") {
                ExternalArtworksSection(artworks = state.externalArtworks)
            }
        }
    }
}

@Composable
private fun HomeMessage(message: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().padding(spacing.lg), contentAlignment = Alignment.Center) {
        Text(text = message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun HomeError(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(spacing.lg).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = onRetry, modifier = Modifier.padding(top = spacing.md)) {
            Text(text = stringResource(R.string.home_retry))
        }
    }
}
