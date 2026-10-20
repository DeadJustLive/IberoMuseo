// @pca:start
// @id(feature.catalog.detail.screen)
// @kind(component)
// @limit(lines: 140)
// @contract(composable: ItemDetailScreen(uiState, onBack, onToggleFavorite, onAddToCart, onRetry, modifier, onDecrementQty, onIncrementQty)
// @relates(feature.catalog.detail.route)
// @relates(feature.catalog.detail.state)
// @relates(feature.catalog.detail.body)
// @relates(feature.catalog.screen)
// @relates(core.theme)
// @desc(ItemDetailScreen stateless: TopAppBar con volver/favorito, selector de cantidad y footer con subtotal calculado)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import cl.duoc.iberomuseos.core.theme.LocalSpacing
import cl.duoc.iberomuseos.features.catalog.ui.detail.components.ItemDetailAddToCartBar
import cl.duoc.iberomuseos.features.catalog.ui.detail.components.ItemDetailBody

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailScreen(
    uiState: ItemDetailUiState,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToCart: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onDecrementQty: () -> Unit = {},
    onIncrementQty: () -> Unit = {}
) {
    val success = uiState as? ItemDetailUiState.Success
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = "Detalle del Ítem", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (success != null) {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (success.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = if (success.isFavorite) "Quitar de favoritos" else "Añadir a favoritos",
                                tint = if (success.isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            if (success != null) {
                ItemDetailAddToCartBar(
                    isProcessing = success.isProcessing,
                    subtotalLabel = success.subtotalLabel,
                    quantity = success.quantity,
                    isVirtual = success.isVirtual,
                    addedFeedback = success.addedFeedback,
                    onAddToCart = onAddToCart
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
            when (uiState) {
                is ItemDetailUiState.Loading -> CircularProgressIndicator()
                is ItemDetailUiState.Error -> ItemDetailMessage(message = uiState.message, onRetry = onRetry)
                is ItemDetailUiState.Success -> ItemDetailBody(
                    item = uiState,
                    onDecrementQty = onDecrementQty,
                    onIncrementQty = onIncrementQty
                )
            }
        }
    }
}

@Composable
private fun ItemDetailMessage(message: String, onRetry: () -> Unit) {
    val s = LocalSpacing.current
    Column(
        modifier = Modifier.fillMaxWidth().padding(s.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(s.md)
    ) {
        Text(
            text = message.ifEmpty { "Ha ocurrido un error al cargar el ítem" },
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(onClick = onRetry) { Text(text = "Reintentar") }
    }
}
