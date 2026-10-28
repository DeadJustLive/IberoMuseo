// @pca:start
// @id(home.sampledata)
// @kind(util)
// @limit(lines: lines: 130)
// @contract(data: panels, activeOrder, recentlyViewedFlow, recordViewed(item))
// @relates(home.models)
// @relates(feature.shell.destination)
// @relates(feature.catalog.model)
// @desc(Datos sintéticos locales del Home (paneles con fotografías de museo y arte, y pedido activo)
// @pca:end
package cl.duoc.iberomuseos.features.home.data

import cl.duoc.iberomuseos.features.catalog.model.CatalogCategory
import cl.duoc.iberomuseos.features.home.model.ActiveOrderSummary
import cl.duoc.iberomuseos.features.home.model.HomePanel
import cl.duoc.iberomuseos.features.home.model.RecentItemKind
import cl.duoc.iberomuseos.features.home.model.RecentlyViewedItem
import cl.duoc.iberomuseos.features.shell.navigation.Destination
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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
            targetCategory = null,
        ),
        HomePanel(
            destination = Destination.CATALOG,
            kicker = "Academia y Audiencias",
            title = "Cursos y Formación",
            subtitle = "Especializaciones en museografía contemporánea, conservación preventiva y gestión cultural.",
            cta = "Ver Cursos Disponibles",
            imageUrl = "https://images.unsplash.com/photo-1513364776144-60967b0f800f?auto=format&fit=crop&w=900&q=80",
            onClickLabel = "Ver los cursos y programas de formación",
            targetCategory = CatalogCategory.COURSES,
        ),
        HomePanel(
            destination = Destination.CATALOG,
            kicker = "Insumos",
            title = "Materiales",
            subtitle = "Papel Japón, adhesivos y materiales de archivo patrimonial.",
            cta = "Catálogo",
            imageUrl = "https://images.unsplash.com/photo-1460661419201-fd4cecdf8a8b?auto=format&fit=crop&w=900&q=80",
            onClickLabel = "Ver el catálogo de materiales de conservación",
            targetCategory = CatalogCategory.MATERIALS,
        ),
        HomePanel(
            destination = Destination.CATALOG,
            kicker = "Publicaciones",
            title = "Libros & Merch",
            subtitle = "Manuales técnicos y publicaciones de difusión del museo.",
            cta = "Explorar",
            imageUrl = "https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?auto=format&fit=crop&w=900&q=80",
            onClickLabel = "Explorar publicaciones y merchandising",
            targetCategory = CatalogCategory.PUBLICATIONS,
        ),
        HomePanel(
            destination = Destination.PODCAST,
            kicker = "Difusión y Voces",
            title = "Podcast Patrimonial",
            subtitle = "Conversaciones y entrevistas con curadores, restauradores y directores de museos iberoamericanos.",
            cta = "Escuchar Episodios",
            imageUrl = "https://images.unsplash.com/photo-1478737270239-2f02b77fc618?auto=format&fit=crop&w=900&q=80",
            onClickLabel = "Escuchar episodios del podcast patrimonial",
            targetCategory = null,
        ),
    )

    val activeOrder: ActiveOrderSummary = ActiveOrderSummary(
        id = "2026-04",
        title = "Pedido #2026-04",
        status = "En proceso",
        detail = "Despacho vía Starken (CL) · 2 ítems físicos",
        progress = 0.6f,
    )

    private val _recentlyViewedFlow = MutableStateFlow(
        listOf(
            RecentlyViewedItem(
                id = "CUR-001",
                kind = RecentItemKind.COURSE,
                title = "Curso: Museografía Contemporánea",
                subtitle = "40 horas · Certificado",
                imageUrl = "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?auto=format&fit=crop&w=900&q=80",
            ),
            RecentlyViewedItem(
                id = "LIB-001",
                kind = RecentItemKind.PRODUCT,
                title = "Manual ICOM de Conservación Preventiva",
                subtitle = "Editorial IberoMuseos · 320 págs.",
                imageUrl = "https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?auto=format&fit=crop&w=900&q=80",
            ),
            RecentlyViewedItem(
                id = "CL-MNBA",
                kind = RecentItemKind.MUSEUM,
                title = "Museo Nacional de Bellas Artes",
                subtitle = "Santiago, Chile · Arte Contemporáneo",
                imageUrl = "https://images.unsplash.com/photo-1554907984-15263bfd63bd?auto=format&fit=crop&w=900&q=80",
            ),
        )
    )
    val recentlyViewedFlow: StateFlow<List<RecentlyViewedItem>> = _recentlyViewedFlow.asStateFlow()

    fun recordViewed(item: RecentlyViewedItem) {
        _recentlyViewedFlow.update { current ->
            (listOf(item) + current.filterNot { it.id == item.id && it.kind == item.kind }).take(8)
        }
    }
}
