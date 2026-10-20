// @pca:start
// @id(home.sampledata)
// @kind(util)
// @limit(lines: 82)
// @contract(data: panels, activeOrder)
// @relates(home.models)
// @relates(feature.shell.destination)
// @desc(Datos sintéticos locales del Home (paneles con fotografías de museo y arte, y pedido activo)
// @pca:end
package cl.duoc.iberomuseos.features.home.data

import cl.duoc.iberomuseos.features.home.model.ActiveOrderSummary
import cl.duoc.iberomuseos.features.home.model.HomePanel
import cl.duoc.iberomuseos.features.shell.navigation.Destination

/**
 * Datos sintéticos locales del Home con fotografías de obras de arte y contexto museológico
 * servidas por URL HTTPS de alta disponibilidad para cada sección.
 */
object HomeSampleData {

    val panels: List<HomePanel> = listOf(
        HomePanel(
            destination = Destination.MAP,
            kicker = "Investigación Cartográfica",
            title = "Mapa de Museos Virtuales",
            subtitle = "Explora 35 iniciativas museográficas iberoamericanas con coordenadas interactivas y fichas de proyecto.",
            cta = "Abrir Mapa Interactivo",
            imageUrl = "https://images.unsplash.com/photo-1554907984-15263bfd63bd?auto=format&fit=crop&w=900&q=80",
            onClickLabel = "Abrir el Mapa de Museos Virtuales de Iberoamérica",
        ),
        HomePanel(
            destination = Destination.CATALOG,
            kicker = "Academia y Audiencias",
            title = "Cursos y Formación",
            subtitle = "Especializaciones en museografía contemporánea, conservación preventiva y gestión cultural.",
            cta = "Ver Cursos Disponibles",
            imageUrl = "https://images.unsplash.com/photo-1513364776144-60967b0f800f?auto=format&fit=crop&w=900&q=80",
            onClickLabel = "Ver los cursos y programas de formación",
        ),
        HomePanel(
            destination = Destination.CATALOG,
            kicker = "Insumos",
            title = "Materiales",
            subtitle = "Papel Japón, adhesivos y materiales de archivo patrimonial.",
            cta = "Catálogo",
            imageUrl = "https://images.unsplash.com/photo-1460661419201-fd4cecdf8a8b?auto=format&fit=crop&w=900&q=80",
            onClickLabel = "Ver el catálogo de materiales de conservación",
        ),
        HomePanel(
            destination = Destination.CATALOG,
            kicker = "Publicaciones",
            title = "Libros & Merch",
            subtitle = "Manuales técnicos y publicaciones de difusión del museo.",
            cta = "Explorar",
            imageUrl = "https://images.unsplash.com/photo-1507842229356-51c61504d3ab?auto=format&fit=crop&w=900&q=80",
            onClickLabel = "Explorar publicaciones y merchandising",
        ),
    )

    /** Pedido activo de ejemplo. Poner en `null` para ver la card de curso destacado. */
    val activeOrder: ActiveOrderSummary = ActiveOrderSummary(
        id = "2026-04",
        title = "Pedido #2026-04",
        status = "En proceso",
        detail = "Despacho vía Starken (CL) · 2 ítems físicos",
        progress = 0.6f,
    )
}
