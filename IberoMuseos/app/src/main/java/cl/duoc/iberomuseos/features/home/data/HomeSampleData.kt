// @pca:start
// @id(home.sampledata)
// @kind(util)
// @limit(lines: 100)
// @contract(data: panels, activeOrder, featuredCourse)
// @relates(home.models)
// @relates(feature.shell.destination)
// @desc(Datos sintéticos locales del Home (paneles, solicitud activa y curso destacado) listos para reemplazar por el repositorio)
// @pca:end
package cl.duoc.iberomuseos.features.home.data

import cl.duoc.iberomuseos.features.home.model.ActiveOrderSummary
import cl.duoc.iberomuseos.features.home.model.FeaturedCourse
import cl.duoc.iberomuseos.features.home.model.HomePanel
import cl.duoc.iberomuseos.features.shell.navigation.Destination

/**
 * Datos sintéticos locales del Home, coherentes con una respuesta de API real.
 *
 * Las URLs son obras de dominio público de Wikimedia Commons tomadas de
 * `mockups/home/home_screen.html`. T08/T16 reemplazarán esta fuente por el repositorio real;
 * la UI no cambia porque solo consume [cl.duoc.iberomuseos.features.home.ui.HomeUiState].
 */
object HomeSampleData {

    val panels: List<HomePanel> = listOf(
        HomePanel(
            destination = Destination.MAP,
            kicker = "Investigación Cartográfica",
            title = "Mapa de Museos Virtuales",
            subtitle = "Explora 35 iniciativas museográficas iberoamericanas con coordenadas interactivas y fichas de proyecto.",
            cta = "Abrir Mapa Interactivo",
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e9/Guti%C3%A9rrez%2C_the_Americas%2C_1562.jpg/960px-Guti%C3%A9rrez%2C_the_Americas%2C_1562.jpg",
            onClickLabel = "Abrir el Mapa de Museos Virtuales de Iberoamérica",
        ),
        HomePanel(
            destination = Destination.CATALOG,
            kicker = "Academia y Audiencias",
            title = "Cursos y Formación",
            subtitle = "Especializaciones en museografía contemporánea, conservación preventiva y gestión cultural.",
            cta = "Ver Cursos Disponibles",
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9d/Hampisch_Interior_of_a_gallery_of_paintings.jpg/960px-Hampisch_Interior_of_a_gallery_of_paintings.jpg",
            onClickLabel = "Ver los cursos y programas de formación",
        ),
        HomePanel(
            destination = Destination.CATALOG,
            kicker = "Insumos",
            title = "Materiales",
            subtitle = "Papel Japón, adhesivos y materiales de archivo patrimonial.",
            cta = "Catálogo",
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/3/30/Painting_Art_Conservation_%26_Restoration.jpg",
            onClickLabel = "Ver el catálogo de materiales de conservación",
        ),
        HomePanel(
            destination = Destination.CATALOG,
            kicker = "Publicaciones",
            title = "Libros & Merch",
            subtitle = "Manuales técnicos y publicaciones de difusión del museo.",
            cta = "Explorar",
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/4/47/Closeup_of_old_books_in_the_library.jpg/960px-Closeup_of_old_books_in_the_library.jpg",
            onClickLabel = "Explorar publicaciones y merchandising",
        ),
    )

    /** Solicitud activa de ejemplo. Poner en `null` para ver la card de curso destacado. */
    val activeOrder: ActiveOrderSummary = ActiveOrderSummary(
        id = "2026-04",
        title = "Solicitud #2026-04",
        status = "En proceso",
        detail = "Despacho vía Starken (CL) · 2 ítems físicos",
        progress = 0.6f,
    )

    val featuredCourse: FeaturedCourse = FeaturedCourse(
        id = "taller-conservacion-preventiva",
        title = "Taller de Conservación Preventiva",
        subtitle = "Modalidad online · Inicia el 4 de noviembre",
        imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9d/Hampisch_Interior_of_a_gallery_of_paintings.jpg/960px-Hampisch_Interior_of_a_gallery_of_paintings.jpg",
    )
}
