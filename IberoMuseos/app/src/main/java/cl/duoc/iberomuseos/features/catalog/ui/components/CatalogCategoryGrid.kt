// @pca:start
// @id(feature.catalog.categorygrid)
// @kind(component)
// @limit(lines: 155)
// @contract(composable: CatalogCategoryHomeContent(countsByCategory, onSelectCategory, onShowAll, modifier)
// @relates(feature.catalog.model)
// @relates(feature.catalog.statecontent)
// @relates(core.theme)
// @desc(Vista Home de Categorías 2x2 y tira horizontal de mini-cards con fotografías reales, overlay degradado y semántica TalkBack)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.catalog.model.CatalogCategory
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade

@Composable
fun CatalogCategoryHomeContent(
    countsByCategory: Map<CatalogCategory, Int>,
    onSelectCategory: (CatalogCategory) -> Unit,
    onShowAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        Text("Explorar por categoría", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.semantics { heading() })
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
        Text("Ver todo", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = spacing.xs).semantics { heading() })
        OutlinedButton(onClick = onShowAll, modifier = Modifier.fillMaxWidth()) { Text("Ver todos los productos y cursos") }
    }
}

@Composable
private fun CategoryHomeCard(category: CatalogCategory, itemCount: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val fallback = ColorPainter(MaterialTheme.colorScheme.surfaceVariant)
    val scrim = MaterialTheme.colorScheme.scrim
    Surface(
        onClick = onClick,
        modifier = modifier.height(128.dp).semantics(mergeDescendants = true) {
            contentDescription = "Categoría ${category.title}, $itemCount elementos disponibles. Toca dos veces para explorar"
        },
        shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceVariant, tonalElevation = 2.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(model = ImageRequest.Builder(LocalContext.current).data(category.imageUrl).crossfade(true).build(), contentDescription = null, contentScale = ContentScale.Crop, placeholder = fallback, error = fallback, modifier = Modifier.matchParentSize())
            Box(modifier = Modifier.matchParentSize().background(Brush.verticalGradient(listOf(scrim.copy(alpha = 0.35f), scrim.copy(alpha = 0.88f)))))
            Surface(modifier = Modifier.align(Alignment.TopEnd).padding(spacing.sm), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)) {
                Text("$itemCount ítems", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(horizontal = spacing.xs, vertical = spacing.xxs))
            }
            Column(modifier = Modifier.align(Alignment.BottomStart).padding(spacing.sm), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Text(category.shortTitle.uppercase(), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                Text(category.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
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
    val fallback = ColorPainter(MaterialTheme.colorScheme.surfaceVariant)
    val scrim = MaterialTheme.colorScheme.scrim
    LazyRow(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = spacing.xxs), horizontalArrangement = Arrangement.spacedBy(spacing.xs), verticalAlignment = Alignment.CenterVertically) {
        item {
            AssistChip(onClick = onBackToCategories, leadingIcon = { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp)) }, label = { Text("Categorías") })
        }
        item { FilterChip(selected = selectedCategory == null, onClick = { onSelectCategory(null) }, label = { Text("Todos") }) }
        items(CatalogCategory.entries) { category ->
            val selected = selectedCategory == category
            Surface(
                onClick = { onSelectCategory(category) },
                modifier = Modifier.width(128.dp).height(40.dp).semantics(mergeDescendants = true) {
                    stateDescription = if (selected) "Categoría activa" else "Categoría inactiva"
                    contentDescription = "Categoría ${category.title}. Toca dos veces para explorar"
                },
                shape = MaterialTheme.shapes.medium,
                border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    AsyncImage(model = ImageRequest.Builder(LocalContext.current).data(category.imageUrl).crossfade(true).build(), contentDescription = null, contentScale = ContentScale.Crop, placeholder = fallback, error = fallback, modifier = Modifier.matchParentSize())
                    Box(modifier = Modifier.matchParentSize().background(Brush.verticalGradient(listOf(scrim.copy(alpha = 0.35f), scrim.copy(alpha = 0.88f)))))
                    Text(category.shortTitle, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
