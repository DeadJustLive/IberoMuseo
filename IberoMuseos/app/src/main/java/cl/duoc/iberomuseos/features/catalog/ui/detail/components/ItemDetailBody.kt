// @pca:start
// @id(feature.catalog.detail.body)
// @kind(component)
// @limit(lines: 90)
// @contract(composable: ItemDetailBody(item, modifier); ItemDetailAddToCartBar(isProcessing, onAddToCart, modifier))
// @relates(feature.catalog.detail.screen)
// @relates(feature.catalog.detail.state)
// @relates(core.theme)
// @desc(Cuerpo visual del detalle (imagen, título, precio, descripción) y barra fija Añadir al carrito)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.LocalSpacing
import cl.duoc.iberomuseos.features.catalog.ui.detail.ItemDetailUiState
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade

@Composable
fun ItemDetailBody(
    modifier: Modifier = Modifier,
    item: ItemDetailUiState.Success
) {
    val s = LocalSpacing.current
    Column(
        modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState())
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(item.imageUrl.ifEmpty { null })
                .crossfade(true)
                .build(),
            contentDescription = item.title,
            modifier = Modifier.fillMaxWidth().height(260.dp),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier.fillMaxWidth().padding(s.md),
            verticalArrangement = Arrangement.spacedBy(s.sm)
        ) {
            Text(text = item.title, style = MaterialTheme.typography.headlineSmall)
            Text(
                text = item.priceLabel,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Barra inferior fija; el botón se deshabilita mientras [isProcessing] (CMP-EVT-01). */
@Composable
fun ItemDetailAddToCartBar(
    isProcessing: Boolean,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalSpacing.current
    Surface(modifier = modifier.fillMaxWidth(), tonalElevation = 3.dp) {
        Button(
            onClick = onAddToCart,
            enabled = !isProcessing,
            modifier = Modifier.fillMaxWidth().padding(s.md)
        ) {
            Icon(
                imageVector = Icons.Filled.ShoppingCart,
                contentDescription = null,
                modifier = Modifier.padding(end = s.xs)
            )
            Text(text = "Añadir al carrito")
        }
    }
}
