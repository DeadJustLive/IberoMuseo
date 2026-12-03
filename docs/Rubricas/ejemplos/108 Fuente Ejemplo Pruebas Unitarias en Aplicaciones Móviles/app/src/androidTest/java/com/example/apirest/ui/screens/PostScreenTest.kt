// ================================================================================================
// Archivo   : PostScreenTest.kt (src/androidTest: prueba instrumentada, requiere un emulador)
// Propósito : Verifica que PostScreen muestre el indicador de carga, los textos de los posts y el
//             error, usando una API simulada. No se conecta a ningún servidor.
// ================================================================================================
package com.example.apirest.ui.screens  // Mismo paquete que la pantalla probada

import androidx.compose.ui.test.assertIsDisplayed      // Verifica que un elemento se vea
import androidx.compose.ui.test.junit4.createComposeRule  // Prepara Compose para la prueba
import androidx.compose.ui.test.onNodeWithTag          // Busca un elemento por su testTag
import androidx.compose.ui.test.onNodeWithText         // Busca un elemento por su texto
import com.example.apirest.data.model.Post             // Modelo de datos
import com.example.apirest.data.remote.ApiService      // Contrato que se simula
import com.example.apirest.repository.PostRepository   // Repositorio real
import com.example.apirest.ui.theme.ApiRestTheme       // Tema de la app
import com.example.apirest.viewmodel.PostViewModel     // ViewModel real
import kotlinx.coroutines.awaitCancellation            // Espera para siempre (simula lentitud)
import org.junit.Rule                                  // Regla de JUnit4
import org.junit.Test                                  // Marca cada función como prueba
import retrofit2.Response                              // Tipo de respuesta de deletePost
import java.io.IOException                             // Error típico de red

// ================================================================================================
// Clase     : PostScreenTest
// Propósito : Agrupa las pruebas de interfaz de PostScreen.
// ================================================================================================
class PostScreenTest {

    @get:Rule
    val composeRule = createComposeRule()              // Permite dibujar y revisar la pantalla

    // --------------------------------------------------------------------------------------------
    // Función   : mostrarPantalla
    // Propósito : Dibuja PostScreen con un ViewModel y un repositorio reales, pero con una API
    //             simulada que responde lo que indique cada prueba.
    // Parámetros: respuesta -> lo que hará la API falsa al pedir la lista de posts.
    // --------------------------------------------------------------------------------------------
    private fun mostrarPantalla(respuesta: suspend () -> List<Post>) {
        val viewModel = PostViewModel(PostRepository(ApiFalsa(respuesta)))  // Sin red real
        composeRule.setContent {                       // Dibuja la pantalla en el emulador
            ApiRestTheme { PostScreen(viewModel = viewModel) }
        }
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : muestra el indicador de carga
    // Verifica  : que mientras la API no responde se vea el indicador (buscado por su testTag).
    // --------------------------------------------------------------------------------------------
    @Test
    fun mientrasCarga_muestraElIndicador() {
        mostrarPantalla { awaitCancellation() }        // La API nunca responde

        composeRule.onNodeWithTag(TAG_CARGANDO).assertIsDisplayed()  // Se ve el indicador
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : muestra los textos de los posts
    // Verifica  : que la barra superior, el título con su número y el cuerpo aparezcan en pantalla.
    // --------------------------------------------------------------------------------------------
    @Test
    fun conDatos_muestraLosPosts() {
        mostrarPantalla {                              // La API responde un post
            listOf(Post(userId = 1, id = 1, title = "Título de prueba", body = "Cuerpo de prueba"))
        }

        composeRule.onNodeWithText("Listado de Posts").assertIsDisplayed()     // Barra superior
        composeRule.onNodeWithText("#1 - Título de prueba").assertIsDisplayed() // Título del post
        composeRule.onNodeWithText("Cuerpo de prueba").assertIsDisplayed()     // Cuerpo del post
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : muestra el error y el botón Reintentar
    // Verifica  : que si la API falla, la pantalla informe el error en vez de cerrarse.
    // --------------------------------------------------------------------------------------------
    @Test
    fun siFallaLaRed_muestraElError() {
        mostrarPantalla { throw IOException("Sin conexión") }  // La API falla

        composeRule.onNodeWithText("Reintentar").assertIsDisplayed()  // Botón para reintentar
    }
}

// ================================================================================================
// Clase     : ApiFalsa
// Propósito : Implementación de prueba de ApiService. En el emulador es más simple escribirla a
//             mano que usar MockK. Solo getPosts importa en estas pruebas; el resto no se usa.
// ================================================================================================
private class ApiFalsa(private val respuesta: suspend () -> List<Post>) : ApiService {
    override suspend fun getPosts(): List<Post> = respuesta()      // Responde lo que pida la prueba
    override suspend fun getPost(id: Int): Post = error("No se usa")   // No se usa en estas pruebas
    override suspend fun createPost(post: Post): Post = error("No se usa")
    override suspend fun updatePost(id: Int, post: Post): Post = error("No se usa")
    override suspend fun deletePost(id: Int): Response<Unit> = error("No se usa")
}
