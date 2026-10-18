// @pca:start
// @id(home.models)
// @kind(model)
// @limit(lines: 70)
// @contract(models: HomePanel, ActiveOrderSummary, FeaturedCourse)
// @relates(feature.shell.destination)
// @desc(Modelos de presentación del Home: panel visual, resumen de solicitud activa y curso destacado)
// @pca:end
package cl.duoc.iberomuseos.features.home.model

import cl.duoc.iberomuseos.features.shell.navigation.Destination

/**
 * Panel visual del Home. Es un modelo de presentación: cada panel es un atajo a un [Destination]
 * con su propia imagen de obra (dominio público), su llamada a la acción visible y su etiqueta
 * accesible de acción.
 */
data class HomePanel(
    val destination: Destination,
    val kicker: String,
    val title: String,
    val subtitle: String,
    val cta: String,
    val imageUrl: String,
    val onClickLabel: String,
)

/**
 * Resumen de la solicitud activa del usuario que alimenta el widget de trazabilidad del Home.
 * [progress] va entre 0f y 1f. Cuando el Home recibe `null`, el slot muestra el destacado.
 */
data class ActiveOrderSummary(
    val id: String,
    val title: String,
    val status: String,
    val detail: String,
    val progress: Float,
)

/** Curso destacado que ocupa el slot inferior cuando no hay solicitud activa. */
data class FeaturedCourse(
    val id: String,
    val title: String,
    val subtitle: String,
    val imageUrl: String,
)
