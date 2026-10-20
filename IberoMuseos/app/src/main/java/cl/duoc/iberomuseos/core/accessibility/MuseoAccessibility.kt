// @pca:start
// @id(core.accessibility)
// @kind(util)
// @limit(lines: 120)
// @contract(helpers: a11yHeader, a11yLiveAnnouncement, a11yMergedCard, formatSpokenClp, formatSpokenWeight)
// @desc(Utilidades semánticas de accesibilidad para lectores de pantalla TalkBack orientadas a personas ciegas o con baja visión)
// @pca:end
package cl.duoc.iberomuseos.core.accessibility

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription

/**
 * Marca un elemento de texto como encabezado navegable (`heading`) para que usuarios ciegos con TalkBack
 * puedan saltar directamente entre secciones de cada pantalla deslizando hacia arriba/abajo.
 */
fun Modifier.a11yHeader(): Modifier = this.semantics {
    heading()
}

/**
 * Configura una región viva (`liveRegion`) para que TalkBack anuncie automáticamente cambios dinámicos
 * (como activación de Modo Offline, errores de red o confirmación de pago) sin mover el foco táctil.
 */
fun Modifier.a11yLiveAnnouncement(assertive: Boolean = false): Modifier = this.semantics {
    liveRegion = if (assertive) LiveRegionMode.Assertive else LiveRegionMode.Polite
}

/**
 * Fusiona los hijos de una tarjeta compleja en un único nodo táctil para lectores de pantalla,
 * dictando un resumen hablado natural y evitando que el usuario deba recorrer 6 nodos fragmentados.
 */
fun Modifier.a11yMergedCard(
    spokenSummary: String,
    stateLabel: String? = null,
    isButton: Boolean = false,
): Modifier = this.semantics(mergeDescendants = true) {
    contentDescription = spokenSummary
    if (stateLabel != null) {
        stateDescription = stateLabel
    }
    if (isButton) {
        role = Role.Button
    }
}

/**
 * Convierte montos numéricos CLP en una locución natural para síntesis de voz (TTS / TalkBack),
 * evitando que el lector lea puntuaciones como decimales.
 */
fun formatSpokenClp(amountClp: Int): String =
    if (amountClp <= 0) "cero pesos chilenos, exento de cobro" else "$amountClp pesos chilenos"

/**
 * Describe el peso físico de un ítem o pedido explicando la Regla de Negocio Capa 8 a personas ciegas.
 */
fun formatSpokenWeight(weightKg: Double): String =
    if (weightKg <= 0.0) "modalidad virtual sin peso físico, exento de envío" else "$weightKg kilogramos de peso físico"
