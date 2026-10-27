// @pca:start
// @id(feature.map.floating.topbar)
// @kind(component)
// @limit(lines: 205)
// @contract(composable: MapFloatingTopBar(searchQuery, onSearchQueryChange, activeCount, allMuseums, selectedCountry, onCountrySelected, onOpenMuseumList, modifier)
// @relates(feature.map.screen)
// @relates(feature.map.model)
// @relates(feature.map.peek.card)
// @relates(core.ui.icons)
// @relates(core.i18n.strings)
// @relates(core.accessibility)
// @relates(core.theme)
// @desc(Barra superior flotante de mapa con emblema SVG, buscador centralizado, chips de países con banderas y etiquetas semánticas TalkBack)
// @pca:end
package cl.duoc.iberomuseos.features.map.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.accessibility.a11yMergedCard
import cl.duoc.iberomuseos.core.i18n.appStrings
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons
import cl.duoc.iberomuseos.features.map.model.VirtualMuseum

@Composable
fun MapFloatingTopBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    activeCount: Int,
    allMuseums: List<VirtualMuseum>,
    selectedCountry: String?,
    onCountrySelected: (String?) -> Unit,
    onOpenMuseumList: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val s = appStrings.map
    val a11y = appStrings.a11y

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable(onClick = onOpenMuseumList),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = MuseoIcons.Museum,
                    contentDescription = "Ver lista de museos virtuales",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 6.dp,
                modifier = Modifier.weight(1f).height(44.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = s.searchPlaceholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth().semantics { contentDescription = s.searchPlaceholder },
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = s.activeMuseumsBadge(activeCount),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }
        }

        val countriesWithCount = allMuseums
            .groupBy { it.country }
            .mapValues { it.value.size }
            .toList()
            .sortedBy { it.first }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            item {
                val allSelected = selectedCountry == null
                MapFilterChip(
                    label = "🌎 ${s.filterAll} (${allMuseums.size})",
                    selected = allSelected,
                    spokenLabel = a11y.filterCountrySpoken(s.filterAll, allMuseums.size),
                    spokenState = if (allSelected) a11y.selectedState else a11y.notSelectedState,
                    onClick = { onCountrySelected(null) },
                )
            }
            items(countriesWithCount) { (country, count) ->
                val flag = countryFlag(country)
                val isSelected = selectedCountry == country
                MapFilterChip(
                    label = "$flag $country ($count)",
                    selected = isSelected,
                    spokenLabel = a11y.filterCountrySpoken(country, count),
                    spokenState = if (isSelected) a11y.selectedState else a11y.notSelectedState,
                    onClick = { onCountrySelected(if (isSelected) null else country) },
                )
            }
        }
    }
}

@Composable
private fun MapFilterChip(
    label: String,
    selected: Boolean,
    spokenLabel: String,
    spokenState: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 3.dp,
        modifier = Modifier
            .a11yMergedCard(spokenSummary = spokenLabel, stateLabel = spokenState, isButton = true)
            .clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}
