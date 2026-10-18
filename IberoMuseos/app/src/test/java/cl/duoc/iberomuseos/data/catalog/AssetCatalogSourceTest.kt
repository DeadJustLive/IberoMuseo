// @pca:start
// @id(test.data.catalog)
// @kind(test)
// @limit(lines: 107)
// @contract(tests: parseo, destacado, JSON malformado y categoría desconocida)
// @relates(data.catalog.source)
// @relates(data.catalog.model)
// @relates(data.catalog.dto)
// @relates(data.assetreader)
// @desc(Pruebas JVM de la fuente de catálogo sobre asset con un lector JSON falso)
// @pca:end
package cl.duoc.iberomuseos.data.catalog

import cl.duoc.iberomuseos.core.error.AppError
import cl.duoc.iberomuseos.data.assets.JsonAssetReader
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Doble de prueba de [JsonAssetReader] que sirve un JSON en memoria. */
private class FakeJsonAssetReader(private val payload: String) : JsonAssetReader {
    override suspend fun readText(assetPath: String): String = payload
}

/**
 * Pruebas JVM de [AssetCatalogSource] (T05): parseo, destacado, JSON malformado y categoría
 * desconocida, sin leer assets reales ni depender del SDK de Android.
 */
class AssetCatalogSourceTest {

    private val validCatalog = """
        {
          "metadata": { "synthetic": true },
          "items": [
            {
              "id": "CUR-001", "name": "Curso de prueba", "description": "d",
              "category": "CURSOS", "modality": "VIRTUAL", "price": 45000, "weightKg": 0.0,
              "imageUrl": "u", "barcode": "7804072178888", "meta": "40 horas",
              "isFeatured": true
            },
            {
              "id": "PUB-001", "name": "Libro de prueba", "description": "d",
              "category": "PUBLICACIONES", "modality": "FISICO", "price": 18500, "weightKg": 0.45,
              "imageUrl": "u", "barcode": "7802956604447", "meta": "Tapa dura",
              "isFeatured": false
            }
          ]
        }
    """.trimIndent()

    private fun sourceWith(payload: String) = AssetCatalogSource(FakeJsonAssetReader(payload), Gson())

    @Test
    fun `parsea el catalogo y convierte categorias y modalidades`() = runBlocking {
        val items = sourceWith(validCatalog).loadItems().getOrThrow()
        assertEquals("Debían parsearse 2 ítems", 2, items.size)
        assertEquals(CatalogCategory.CURSOS, items[0].category)
        assertEquals(ItemModality.VIRTUAL, items[0].modality)
        assertEquals(CatalogCategory.PUBLICACIONES, items[1].category)
        assertEquals(ItemModality.FISICO, items[1].modality)
        assertEquals(45000, items[0].price)
    }

    @Test
    fun `loadFeaturedItem devuelve el unico item destacado`() = runBlocking {
        val featured = sourceWith(validCatalog).loadFeaturedItem().getOrThrow()
        assertEquals("CUR-001", featured.id)
        assertTrue("El destacado debe venir marcado como tal", featured.isFeatured)
    }

    @Test
    fun `JSON malformado devuelve failure sin lanzar excepcion`() = runBlocking {
        val result = sourceWith("{ esto no es json }").loadItems()
        assertTrue("Un JSON malformado debe resolverse como failure", result.isFailure)
    }

    @Test
    fun `JSON sin destacado devuelve failure con mensaje claro`() = runBlocking {
        val withoutFeatured = validCatalog.replace("\"isFeatured\": true", "\"isFeatured\": false")
        val result = sourceWith(withoutFeatured).loadFeaturedItem()
        assertTrue("Sin destacado debe fallar", result.isFailure)
        assertTrue(
            "El fallo debe ser un AppError de datos locales",
            result.exceptionOrNull() is AppError.Database.ReadError,
        )
    }

    @Test
    fun `categoria desconocida devuelve failure`() = runBlocking {
        val unknownCategory = validCatalog.replace("\"CURSOS\"", "\"JUGUETES\"")
        val result = sourceWith(unknownCategory).loadItems()
        assertTrue("Una categoría fuera del enum debe fallar", result.isFailure)
    }
}
