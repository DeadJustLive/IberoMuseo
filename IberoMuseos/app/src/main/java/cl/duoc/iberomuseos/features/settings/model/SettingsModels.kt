// @pca:start
// @id(settings.models)
// @kind(model)
// @limit(lines: 40)
// @contract(models: UserProfile)
// @desc(Modelo del perfil sintético que encabeza la pantalla de Configuración y Perfil)
// @pca:end
package cl.duoc.iberomuseos.features.settings.model

import androidx.compose.runtime.Immutable

/**
 * Perfil sintético del usuario para la cabecera de Ajustes.
 *
 * Todos los campos son de ejemplo (Leyes N.º 21.719 y N.º 19.628): no representan a una persona
 * real. [initials] se precalcula aquí porque el avatar solo dibuja texto y la UI no deriva datos.
 */
@Immutable
data class UserProfile(
    val name: String,
    val role: String,
    val email: String,
    val initials: String,
)
