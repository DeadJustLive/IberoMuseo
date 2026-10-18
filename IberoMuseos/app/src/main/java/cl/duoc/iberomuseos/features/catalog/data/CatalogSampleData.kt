// @pca:start
// @id(feature.catalog.sampledata)
// @kind(util)
// @limit(lines: 140)
// @relates(feature.catalog.state)
// @relates(feature.catalog.viewmodel)
// @relates(feature.catalog.model)
// @desc(Datos sintéticos para pestañas Cursos/Materiales/Publicaciones)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.data

import cl.duoc.iberomuseos.features.catalog.model.CatalogCourse
import cl.duoc.iberomuseos.features.catalog.model.CatalogMaterial
import cl.duoc.iberomuseos.features.catalog.model.CatalogPublication

object CatalogSampleData {
    val courses = listOf(
        CatalogCourse(
            id = "course-001",
            title = "Museología y Curaduría",
            description = "Introducción a la museología, curaduría y gestión de colecciones.",
            instructor = "Dr. Martínez",
            durationHours = 40,
            level = "Intermedio",
            price = 150000.0,
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/8/8b/Museo_Nacional_de_Bellas_Artes_de_Santiago_07.jpg/640px-Museo_Nacional_de_Bellas_Artes_de_Santiago_07.jpg"
        ),
        CatalogCourse(
            id = "course-002",
            title = "Conservación Preventiva",
            description = "Principios de conservación preventiva para materiales museables.",
            instructor = "MSc. Rivera",
            durationHours = 24,
            level = "Básico",
            price = 95000.0,
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3e/Interior_de_museo_con_vitrinas.jpg/640px-Interior_de_museo_con_vitrinas.jpg"
        ),
        CatalogCourse(
            id = "course-003",
            title = "Documentación Patrimonial",
            description = "Sistemas de catalogación y registro para colecciones patrimoniales.",
            instructor = "Lic. Torres",
            durationHours = 32,
            level = "Avanzado",
            price = 135000.0,
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a4/Archive_files.jpg/640px-Archive_files.jpg"
        )
    )

    val materials = listOf(
        CatalogMaterial(
            id = "material-001",
            title = "Guías de Conservación",
            description = "Manual práctico para conservación preventiva de textiles.",
            category = "Conservación",
            stock = 50,
            price = 25000.0,
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/6/68/Old_bookshelves_in_library.jpg/640px-Old_bookshelves_in_library.jpg"
        ),
        CatalogMaterial(
            id = "material-002",
            title = "Kits de Higiene Museal",
            description = "Materiales para mantenimiento controlado en salas de exposición.",
            category = "Mantenimiento",
            stock = 30,
            price = 18500.0,
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1c/Cleaning_supplies.jpg/640px-Cleaning_supplies.jpg"
        ),
        CatalogMaterial(
            id = "material-003",
            title = "Plantillas de Inventario",
            description = "Formularios para registro y control de colecciones.",
            category = "Documentación",
            stock = 100,
            price = 7500.0,
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/5/5e/Index_cards.jpg/640px-Index_cards.jpg"
        )
    )

    val publications = listOf(
        CatalogPublication(
            id = "publication-001",
            title = "Boletín de Museología",
            description = "Revista especializada en museología y patrimonio cultural.",
            author = "IberoMuseos",
            isbn = "978-956-123-456-0",
            price = 15000.0,
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/2/2b/Open_magazines_stacked.jpg/640px-Open_magazines_stacked.jpg"
        ),
        CatalogPublication(
            id = "publication-002",
            title = "Patrimonio Iberoamericano",
            description = "Estudios sobre patrimonio material e inmaterial en Iberoamérica.",
            author = "Red IberoMuseos",
            isbn = "978-956-123-457-7",
            price = 18500.0,
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/7/76/Book_open_page.jpg/640px-Book_open_page.jpg"
        ),
        CatalogPublication(
            id = "publication-003",
            title = "Museos y Comunidad",
            description = "Experiencias de mediación y vinculación comunitaria.",
            author = "Comité Académico",
            isbn = "978-956-123-458-4",
            price = 12000.0,
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/f/f1/Books_on_shelf.jpg/640px-Books_on_shelf.jpg"
        )
    )
}
