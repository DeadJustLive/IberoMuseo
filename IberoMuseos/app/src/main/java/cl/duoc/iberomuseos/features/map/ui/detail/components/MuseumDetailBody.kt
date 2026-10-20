// @pca:start
// @id(feature.map.detail.body)
// @kind(component)
// @limit(lines: 170)
// @contract(composable: MuseumDetailBody(item, modifier)
// @relates(feature.map.detail.screen)
// @relates(feature.map.detail.state)
// @relates(feature.map.peek.card)
// @relates(core.ui.icons)
// @relates(core.i18n.strings)
// @relates(core.accessibility)
// @relates(core.theme)
// @desc(Cuerpo visual del detalle de museo con fotografía real AsyncImage, bandera de país, encabezados TalkBack e iconos SVG)
// @pca:end
package cl.duoc.iberomuseos.features.map.ui.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.accessibility.a11yHeader
import cl.duoc.iberomuseos.core.i18n.appStrings
import cl.duoc.iberomuseos.core.theme.LocalSpacing
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons
import cl.duoc.iberomuseos.features.map.ui.components.countryFlag
import cl.duoc.iberomuseos.features.map.ui.detail.MuseumDetailUiState
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade

private const val DEFAULT_MUSEUM_PHOTO =
    "https://images.unsplash.com/photo-1554907984-15263bfd63bd?auto=format&fit=crop&w=900&q=80"

@Composable
fun MuseumDetailBody(
    item: MuseumDetailUiState.Success,
    modifier: Modifier = Modifier,
) {
    val s = LocalSpacing.current
    val mapStr = appStrings.map
    val photoUrl = item.imageUrl?.takeIf { it.isNotBlank() } ?: DEFAULT_MUSEUM_PHOTO

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(imageVector = MuseoIcons.Museum, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
            }
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(photoUrl).crossfade(true).build(),
                contentDescription = item.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                modifier = Modifier.align(Alignment.BottomStart).padding(s.sm),
            ) {
                Text(
                    text = "${countryFlag(item.country)} ${item.city} · ${item.country}",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(s.md),
            verticalArrangement = Arrangement.spacedBy(s.sm),
        ) {
            Text(text = item.name, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.a11yHeader())
            Text(
                text = "Tipología: ${item.typology}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(s.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Place,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "${mapStr.coordinatesLabel} ${item.coordinatesLabel}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            Text(
                text = mapStr.virtualProjectTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.a11yHeader(),
            )
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (item.specialties.isNotEmpty()) {
                Text(
                    text = mapStr.specialtiesTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.a11yHeader(),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(s.xs),
                ) {
                    item.specialties.forEach { specialty ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                        ) {
                            Text(
                                text = specialty,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
