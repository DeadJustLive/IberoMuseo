// @pca:start
// @id(feature.catalog.sampledata)
// @kind(util)
// @limit(lines: 175)
// @contract(data: allProducts, courses, materials, publications, favoriteIds, toggleFavorite, removeFavorite, findProductById)
// @relates(feature.catalog.state)
// @relates(feature.catalog.viewmodel)
// @relates(feature.catalog.model)
// @desc(Datos sintéticos de las 4 categorías del Catálogo y store reactivo de Favoritos en memoria)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.data

import cl.duoc.iberomuseos.features.catalog.model.CatalogCategory
import cl.duoc.iberomuseos.features.catalog.model.CatalogCourse
import cl.duoc.iberomuseos.features.catalog.model.CatalogMaterial
import cl.duoc.iberomuseos.features.catalog.model.CatalogProduct
import cl.duoc.iberomuseos.features.catalog.model.CatalogPublication
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object CatalogSampleData {
    private val _favoriteIds = MutableStateFlow(setOf("course-001", "publication-001", "material-001"))
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    fun toggleFavorite(id: String) {
        val current = _favoriteIds.value
        _favoriteIds.value = if (id in current) current - id else current + id
    }

    fun removeFavorite(id: String) {
        _favoriteIds.value = _favoriteIds.value - id
    }

    val courses = listOf(
        CatalogCourse(
            id = "course-001",
            title = "Curso: Museografía Contemporánea",
            description = "Programa especializado para profesionales y gestores culturales sobre diseño expositivo, mediación interactiva y desarrollo de públicos en Iberoamérica.",
            instructor = "Dr. Martínez",
            durationHours = 40,
            level = "Intermedio",
            price = 45000.0,
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/8/8b/Museo_Nacional_de_Bellas_Artes_de_Santiago_07.jpg/640px-Museo_Nacional_de_Bellas_Artes_de_Santiago_07.jpg",
            subtitle = "40 horas · Certificado",
            specs = listOf("Duración" to "40 horas cronológicas", "Modalidad" to "Asincrónico + 4 talleres", "Certificación" to "Museo de los Museos", "Cupos" to "Disponibilidad inmediata")
        ),
        CatalogCourse(
            id = "course-002",
            title = "Curso: Conservación Preventiva",
            description = "Principios de conservación preventiva y control higrotérmico para colecciones patrimoniales.",
            instructor = "MSc. Rivera",
            durationHours = 24,
            level = "Básico",
            price = 38000.0,
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3e/Interior_de_museo_con_vitrinas.jpg/640px-Interior_de_museo_con_vitrinas.jpg",
            subtitle = "24 horas · Certificado",
            specs = listOf("Duración" to "24 horas cronológicas", "Modalidad" to "100% Virtual", "Certificación" to "Red IberoMuseos", "Nivel" to "Básico / Inicial")
        ),
        CatalogCourse(
            id = "course-003",
            title = "Diplomado: Documentación Patrimonial",
            description = "Sistemas de catalogación normalizada, fotografía técnica y registro para reservas museológicas.",
            instructor = "Lic. Torres",
            durationHours = 60,
            level = "Avanzado",
            price = 65000.0,
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a4/Archive_files.jpg/640px-Archive_files.jpg",
            subtitle = "60 horas · Diplomado",
            specs = listOf("Duración" to "60 horas cronológicas", "Modalidad" to "Sincrónico + Aula", "Certificación" to "IberoMuseos", "Nivel" to "Avanzado")
        )
    )

    val publications = listOf(
        CatalogPublication(
            id = "publication-001",
            title = "Guía de Conservación Preventiva",
            description = "Manual técnico imprescindible para conservadores, archivistas y estudiantes sobre control ambiental y almacenamiento seguro.",
            author = "Red IberoMuseos",
            isbn = "978-956-123-456-7",
            price = 18500.0,
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/7/76/Book_open_page.jpg/640px-Book_open_page.jpg",
            weightKg = 0.45,
            subtitle = "Tapa dura · Edición 2026",
            specs = listOf("Editorial" to "Publicaciones DSY1105", "Encuadernación" to "Tapa dura · 320 págs.", "Dimensiones" to "24 × 17 × 3 cm", "Inventario" to "Disponible en bodega")
        ),
        CatalogPublication(
            id = "publication-002",
            title = "Catálogo Patrimonial Iberoamericano",
            description = "Compendio ilustrado de 120 obras maestras pertenecientes a la red de museos de América Latina y la Península Ibérica.",
            author = "Comité Editorial",
            isbn = "978-956-123-457-7",
            price = 24000.0,
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/2/2b/Open_magazines_stacked.jpg/640px-Open_magazines_stacked.jpg",
            weightKg = 0.85,
            subtitle = "Edición de lujo · 280 págs.",
            specs = listOf("Editorial" to "IberoMuseos Press", "Encuadernación" to "Papel couché · 280 págs.", "Peso" to "0.85 kg", "ISBN" to "978-956-123-457-7")
        )
    )

    val materials = listOf(
        CatalogMaterial(
            id = "material-001",
            title = "Papel Japón Libre de Ácido (100 pliegos)",
            description = "Pliegos de fibra kozo de pH neutro para consolidación, reintegración e interfoliado de obra gráfica y archivo histórico.",
            category = "Restauración y archivo",
            stock = 50,
            price = 28000.0,
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/6/68/Old_bookshelves_in_library.jpg/640px-Old_bookshelves_in_library.jpg",
            weightKg = 1.2,
            subtitle = "Restauración y archivo",
            specs = listOf("Gramaje" to "18 g/m² · Fibra Kozo", "Reserva alcalina" to "Libre de ácido (pH 7.2)", "Formato" to "100 pliegos · 50×70 cm", "Peso flete" to "1.20 kg")
        ),
        CatalogMaterial(
            id = "material-002",
            title = "Kit Básico de Limpieza Textil",
            description = "Instrumental museológico con brochas de pelo suave, aspiración microcontrolada y guantes de nitrilo sin polvo.",
            category = "Conservación textil",
            stock = 30,
            price = 32000.0,
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1c/Cleaning_supplies.jpg/640px-Cleaning_supplies.jpg",
            weightKg = 1.1,
            subtitle = "Instrumental de laboratorio",
            specs = listOf("Contenido" to "12 piezas certificadas", "Estuche" to "Polipropileno inerte", "Uso" to "Textiles y tapicería", "Peso flete" to "1.10 kg")
        )
    )

    val allProducts: List<CatalogProduct> = buildList {
        courses.forEach { c ->
            add(CatalogProduct(c.id, CatalogCategory.COURSES, c.title, c.subtitle, c.description, c.price, 0.0, c.imageUrl, "🏛️", c.specs))
        }
        publications.forEach { p ->
            add(CatalogProduct(p.id, CatalogCategory.PUBLICATIONS, p.title, p.subtitle, p.description, p.price, p.weightKg, p.imageUrl, "📕", p.specs))
        }
        materials.forEach { m ->
            add(CatalogProduct(m.id, CatalogCategory.MATERIALS, m.title, m.subtitle, m.description, m.price, m.weightKg, m.imageUrl, "📦", m.specs))
        }
        add(
            CatalogProduct(
                id = "merch-001",
                category = CatalogCategory.MERCH,
                title = "Polera Edición Museos Iberoamérica",
                subtitle = "100% Algodón orgánico",
                description = "Prenda oficial conmemorativa de la red IberoMuseos con serigrafía al agua de alta durabilidad.",
                price = 14990.0,
                weightKg = 0.25,
                imageUrl = "",
                emoji = "👕",
                specs = listOf("Material" to "Algodón orgánico 100%", "Tallas" to "S · M · L · XL", "Peso unitario" to "0.25 kg", "Origen" to "Comercio Justo")
            )
        )
        add(
            CatalogProduct(
                id = "merch-002",
                category = CatalogCategory.MERCH,
                title = "Tote Bag Lienzo Curaduría",
                subtitle = "Tela cruda 320 gr",
                description = "Bolso de lienzo reforzado para transporte de catálogos, bitácoras de campo y carpetas de archivo.",
                price = 9990.0,
                weightKg = 0.20,
                imageUrl = "",
                emoji = "👜",
                specs = listOf("Material" to "Lona cruda 320 g/m²", "Medidas" to "42 × 38 × 10 cm", "Peso unitario" to "0.20 kg", "Capacidad" to "Hasta 12 kg")
            )
        )
    }

    fun findProductById(id: String?): CatalogProduct =
        allProducts.firstOrNull { it.id == id } ?: allProducts.first()
}
