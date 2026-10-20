// @pca:start
// @id(home.screen)
// @kind(component)
// @limit(lines: lines: 190)
// @contract(composable: HomeScreen(uiState, onNavigateTo, onRetry, modifier)
// @relates(home.uistate)
// @relates(home.models)
// @relates(home.sampledata)
// @relates(home.artpanel)
// @relates(home.activeordercard)
// @relates(home.featuredcoursecard)
// @relates(home.recentlyviewed)
// @relates(feature.shell.destination)
// @relates(core.theme)
// @desc(Pantalla de inicio stateless: cuatro paneles de acceso, slot de solicitud o destacado y estados Loading/Empty/Error)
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.home.data.HomeSampleData
import cl.duoc.iberomuseos.features.home.model.RecentItemKind
import cl.duoc.iberomuseos.features.home.model.RecentlyViewedItem
import cl.duoc.iberomuseos.features.home.ui.components.ActiveOrderCard
import cl.duoc.iberomuseos.features.home.ui.components.ArtPanel
import cl.duoc.iberomuseos.features.home.ui.components.FeaturedCourseCard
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
) {
    when (uiState) {
        HomeUiState.Loading -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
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
    modifier: Modifier = Modifier,
) {
    val panels = state.panels
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        panels.getOrNull(0)?.let { hero ->
            item(key = "hero") {
                ArtPanel(
                    panel = hero,
                    onClick = { onNavigateTo(hero.destination) },
                    panelHeight = HERO_PANEL_HEIGHT,
                )
            }
        }
        panels.getOrNull(1)?.let { wide ->
            item(key = "wide") {
                ArtPanel(
                    panel = wide,
                    onClick = { onNavigateTo(wide.destination) },
                    panelHeight = WIDE_PANEL_HEIGHT,
                )
            }
        }
        val dualPanels = panels.drop(2).take(2)
        if (dualPanels.isNotEmpty()) {
            item(key = "dual") {
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    dualPanels.forEach { panel ->
                        ArtPanel(
                            panel = panel,
                            onClick = { onNavigateTo(panel.destination) },
                            panelHeight = COMPACT_PANEL_HEIGHT,
                            compact = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
        item(key = "highlight") {
            val order = state.activeOrder
            if (order != null) {
                ActiveOrderCard(order = order, onClick = { onNavigateTo(Destination.ORDERS) })
            } else {
                state.featuredCourse?.let { course ->
                    FeaturedCourseCard(course = course, onClick = { onNavigateTo(Destination.CATALOG) })
                }
            }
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
    }
}

@Composable
private fun HomeMessage(message: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize().padding(spacing.lg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun HomeError(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            onClick = onRetry,
            modifier = Modifier.padding(top = spacing.md),
        ) {
            Text(text = stringResource(R.string.home_retry))
        }
    }
}
