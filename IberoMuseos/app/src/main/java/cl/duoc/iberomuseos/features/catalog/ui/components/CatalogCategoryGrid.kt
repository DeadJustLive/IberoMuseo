// @pca:start
// @id(feature.catalog.categorygrid)
// @kind(component)
// @limit(lines: 155)
// @contract(composable: CatalogCategoryHomeContent(countsByCategory, onSelectCategory, onShowAll, modifier)
// @relates(feature.catalog.model)
// @relates(feature.catalog.statecontent)
// @relates(core.theme)
// @desc(Vista Home de Categorías 2x2 de catalog_home.html y tira horizontal de mini-cards de catalog_products_grid.html)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.catalog.model.CatalogCategory

@Composable
fun CatalogCategoryHomeContent(
    countsByCategory: Map<CatalogCategory, Int>,
    onSelectCategory: (CatalogCategory) -> Unit,
    onShowAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        Text("Explorar por categoría", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
            CatalogCategory.entries.chunked(2).forEach { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    rowItems.forEach { category ->
                        CategoryHomeCard(
                            category = category,
                            itemCount = countsByCategory[category] ?: 0,
                            onClick = { onSelectCategory(category) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
        Text("Ver todo", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = spacing.xs))
        OutlinedButton(onClick = onShowAll, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Ver todos los productos y cursos")
        }
    }
}

@Composable
private fun CategoryHomeCard(
    category: CatalogCategory,
    itemCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (containerColor, contentColor) = when (category) {
        CatalogCategory.COURSES -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        CatalogCategory.PUBLICATIONS -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        CatalogCategory.MERCH -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        CatalogCategory.MATERIALS -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        onClick = onClick,
        modifier = modifier.height(128.dp),
        shape = MaterialTheme.shapes.large,
        color = containerColor,
        tonalElevation = 2.dp
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(spacing.sm)) {
            Surface(
                modifier = Modifier.align(Alignment.TopEnd),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
            ) {
                Text(
                    text = "$itemCount ítems",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = spacing.xs, vertical = spacing.xxs)
                )
            }
            Column(modifier = Modifier.align(Alignment.BottomStart), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Text(text = category.emoji, style = MaterialTheme.typography.headlineSmall)
                Text(text = category.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = contentColor)
            }
        }
    }
}

@Composable
fun CatalogCategoryMiniStrip(
    selectedCategory: CatalogCategory?,
    onSelectCategory: (CatalogCategory?) -> Unit,
    onBackToCategories: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = spacing.xxs),
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item { AssistChip(onClick = onBackToCategories, label = { Text("← Categorías") }) }
        item { FilterChip(selected = selectedCategory == null, onClick = { onSelectCategory(null) }, label = { Text("Todos") }) }
        items(CatalogCategory.entries) { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = { onSelectCategory(category) },
                label = { Text("${category.emoji} ${category.shortTitle}") },
                modifier = Modifier.width(136.dp)
            )
        }
    }
}
