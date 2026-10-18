// @pca:start
// @id(settings.profilecard)
// @kind(component)
// @limit(lines: 110)
// @contract(composable: SettingsProfileCard(profile, onEditProfile, modifier))
// @relates(settings.models)
// @relates(core.theme)
// @desc(Tarjeta de perfil sintético con avatar de iniciales, nombre, rol, correo y acceso a edición)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.settings.model.UserProfile

private val PROFILE_BORDER_WIDTH = 1.dp
private val AVATAR_SIZE = 60.dp

/**
 * Cabecera de la pantalla de Ajustes: avatar circular con las iniciales del [profile], nombre, rol,
 * correo y el botón de edición ([onEditProfile]).
 */
@Composable
fun SettingsProfileCard(
    profile: UserProfile,
    onEditProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(PROFILE_BORDER_WIDTH, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            ProfileAvatar(initials = profile.initials)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = profile.role,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = profile.email,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onEditProfile) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = stringResource(R.string.settings_profile_edit),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

/** Avatar circular con las iniciales del perfil (alternativa textual a una foto real). */
@Composable
private fun ProfileAvatar(initials: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(AVATAR_SIZE)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}
