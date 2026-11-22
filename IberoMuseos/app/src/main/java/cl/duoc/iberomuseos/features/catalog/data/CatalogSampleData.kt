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

import cl.duoc.iberomuseos.data.local.FavoriteEntity
import cl.duoc.iberomuseos.data.local.FavoriteLocalDao
import cl.duoc.iberomuseos.features.catalog.model.CatalogCategory
import cl.duoc.iberomuseos.features.catalog.model.CatalogCourse
import cl.duoc.iberomuseos.features.catalog.model.CatalogMaterial
import cl.duoc.iberomuseos.features.catalog.model.CatalogProduct
import cl.duoc.iberomuseos.features.catalog.model.CatalogPublication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object CatalogSampleData {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var favoriteDao: FavoriteLocalDao? = null

    private val _favoriteIds = MutableStateFlow(emptySet<String>())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    fun attachFavoriteDao(dao: FavoriteLocalDao) {
        favoriteDao = dao
        scope.launch {
            dao.observeFavoriteIds().collect { ids ->
                _favoriteIds.value = ids.toSet()
            }
        }
    }

    fun toggleFavorite(id: String) {
        val current = _favoriteIds.value
        val isFav = id in current
        val next = if (isFav) current - id else current + id
        _favoriteIds.value = next
        scope.launch {
            if (isFav) favoriteDao?.delete(id)
            else favoriteDao?.insert(FavoriteEntity(id, System.currentTimeMillis()))
        }
    }

    fun removeFavorite(id: String) {
        _favoriteIds.value = _favoriteIds.value - id
        scope.launch { favoriteDao?.delete(id) }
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
            imageUrl = "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?auto=format&fit=crop&w=900&q=80",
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
            imageUrl = "https://images.unsplash.com/photo-1518998053901-5348d3961a04?auto=format&fit=crop&w=900&q=80",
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
            imageUrl = "https://images.unsplash.com/photo-1561214115-f2f134cc4912?auto=format&fit=crop&w=900&q=80",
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
            imageUrl = "file:///android_asset/images/libros/pub-001.jpg",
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
            imageUrl = "file:///android_asset/images/libros/pub-002.jpg",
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
            imageUrl = "file:///android_asset/images/libros/pub-003.jpg",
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
            imageUrl = "file:///android_asset/images/libros/pub-004.jpg",
            weightKg = 1.1,
            subtitle = "Instrumental de laboratorio",
            specs = listOf("Contenido" to "12 piezas certificadas", "Estuche" to "Polipropileno inerte", "Uso" to "Textiles y tapicería", "Peso flete" to "1.10 kg")
        )
    )

    val allProducts: List<CatalogProduct> = courses.map {
        CatalogProduct(it.id, CatalogCategory.COURSES, it.title, it.subtitle, it.description, it.price, 0.0, it.imageUrl, it.specs)
    } + publications.map {
        CatalogProduct(it.id, CatalogCategory.PUBLICATIONS, it.title, it.subtitle, it.description, it.price, it.weightKg, it.imageUrl, it.specs)
    } + materials.map {
        CatalogProduct(it.id, CatalogCategory.MATERIALS, it.title, it.subtitle, it.description, it.price, it.weightKg, it.imageUrl, it.specs)
    } + listOf(
        CatalogProduct(
            id = "merch-001", category = CatalogCategory.MERCH, title = "Polera Edición Museos Iberoamérica", subtitle = "100% Algodón orgánico",
            description = "Prenda oficial conmemorativa de la red IberoMuseos con serigrafía al agua de alta durabilidad.",
            price = 14990.0, weightKg = 0.25, imageUrl = "file:///android_asset/images/mercancia/gorra.jpg",
            specs = listOf("Material" to "Algodón orgánico 100%", "Tallas" to "S · M · L · XL", "Peso unitario" to "0.25 kg", "Origen" to "Comercio Justo"),
        ),
        CatalogProduct(
            id = "merch-002", category = CatalogCategory.MERCH, title = "Tote Bag Lienzo Curaduría", subtitle = "Tela cruda 320 gr",
            description = "Bolso de lienzo reforzado para transporte de catálogos, bitácoras de campo y carpetas de archivo.",
            price = 9990.0, weightKg = 0.20, imageUrl = "file:///android_asset/images/mercancia/tote-bag.jpg",
            specs = listOf("Material" to "Lona cruda 320 g/m²", "Medidas" to "42 × 38 × 10 cm", "Peso unitario" to "0.20 kg", "Capacidad" to "Hasta 12 kg"),
        ),
    )

    private var remoteProductsCache: List<CatalogProduct> = emptyList()

    fun updateRemoteProducts(products: List<CatalogProduct>) {
        if (products.isNotEmpty()) remoteProductsCache = products
    }

    fun findProductById(id: String?): CatalogProduct =
        remoteProductsCache.firstOrNull { it.id == id }
            ?: allProducts.firstOrNull { it.id == id }
            ?: remoteProductsCache.firstOrNull()
            ?: allProducts.first()
}
