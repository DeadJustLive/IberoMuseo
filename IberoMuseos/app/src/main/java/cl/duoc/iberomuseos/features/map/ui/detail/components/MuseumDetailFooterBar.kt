// @pca:start
// @id(feature.map.detail.footer)
// @kind(component)
// @limit(lines: 75)
// @contract(composable: MuseumDetailFooterBar(virtualVisitUrl, onOpenVirtualVisit, onShare, modifier)
// @relates(feature.map.detail.screen)
// @relates(core.ui.icons)
// @relates(core.theme)
// @desc(Barra de acciones fija en el pie del detalle de museo con iconos SVG)
// @pca:end
package cl.duoc.iberomuseos.features.map.ui.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.theme.LocalSpacing
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons

@Composable
fun MuseumDetailFooterBar(
    virtualVisitUrl: String?,
    onOpenVirtualVisit: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalSpacing.current
    Surface(modifier = modifier.fillMaxWidth(), tonalElevation = 3.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(s.md),
            horizontalArrangement = Arrangement.spacedBy(s.sm),
        ) {
            Button(
                onClick = onOpenVirtualVisit,
                enabled = !virtualVisitUrl.isNullOrBlank(),
                modifier = Modifier.weight(1f),
            ) {
                Icon(imageVector = MuseoIcons.Globe, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.museum_detail_visit_virtual),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            OutlinedButton(
                onClick = onShare,
                modifier = Modifier.weight(1f),
            ) {
                Icon(imageVector = MuseoIcons.ShareNodes, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.museum_detail_share),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
