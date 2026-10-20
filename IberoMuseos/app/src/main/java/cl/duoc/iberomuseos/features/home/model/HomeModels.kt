// @pca:start
// @id(home.models)
// @kind(model)
// @limit(lines: lines: 70)
// @contract(models: HomePanel, ActiveOrderSummary, FeaturedCourse, RecentItemKind, RecentlyViewedItem)
// @relates(feature.shell.destination)
// @desc(Modelos de presentación del Home: panel visual, resumen de solicitud activa y curso destacado)
// @pca:end
package cl.duoc.iberomuseos.features.home.model

import cl.duoc.iberomuseos.features.shell.navigation.Destination

data class HomePanel(
    val destination: Destination,
    val kicker: String,
    val title: String,
    val subtitle: String,
    val cta: String,
    val imageUrl: String,
    val onClickLabel: String,
)

data class ActiveOrderSummary(
    val id: String,
    val title: String,
    val status: String,
    val detail: String,
    val progress: Float,
)

data class FeaturedCourse(
    val id: String,
    val title: String,
    val subtitle: String,
    val imageUrl: String,
)

enum class RecentItemKind(val badgeLabel: String) {
    COURSE("Curso"),
    PRODUCT("Producto"),
    MUSEUM("Museo"),
}

data class RecentlyViewedItem(
    val id: String,
    val kind: RecentItemKind,
    val title: String,
    val subtitle: String,
    val imageUrl: String,
)
