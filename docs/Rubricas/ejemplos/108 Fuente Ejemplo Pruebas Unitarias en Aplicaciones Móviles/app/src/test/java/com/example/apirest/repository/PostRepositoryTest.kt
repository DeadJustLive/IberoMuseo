// ================================================================================================
// Prueba Unitaria: Simulación de Respuesta de una API REST con MockK
// Archivo   : PostRepositoryTest.kt (src/test: prueba unitaria, se ejecuta en el PC sin emulador)
// Propósito : Verifica que PostRepository entregue lo que responde la API, usando una ApiService
//             simulada con MockK. No se conecta al servidor real.
// ================================================================================================
package com.example.apirest.repository  // Mismo paquete que la clase probada

import com.example.apirest.data.model.Post          // Modelo de datos
import com.example.apirest.data.remote.ApiService   // Dependencia que se simula
import io.kotest.assertions.throwables.shouldThrow  // Verifica que se lance una excepción
import io.kotest.matchers.shouldBe                  // Verifica que dos valores sean iguales
import io.mockk.coEvery                             // Programa la respuesta de una función suspend
import io.mockk.coVerify                            // Comprueba que una función suspend se llamó
import io.mockk.mockk                               // Crea un objeto simulado (mock)
import kotlinx.coroutines.test.runTest              // Ejecuta código suspend dentro de una prueba
import org.junit.Test                               // Marca cada función como prueba
import java.io.IOException                          // Error típico de red

// ================================================================================================
// Clase     : PostRepositoryTest
// Propósito : Agrupa las pruebas de PostRepository.
// ================================================================================================
class PostRepositoryTest {

    private val api = mockk<ApiService>()           // API falsa: no hace peticiones HTTP
    private val repository = PostRepository(api)    // Repositorio real que usa la API falsa

    private val postsDePrueba = listOf(             // Datos que "responderá" la API falsa
        Post(userId = 1, id = 1, title = "Título 1", body = "Cuerpo 1"),
        Post(userId = 1, id = 2, title = "Título 2", body = "Cuerpo 2")
    )

    // --------------------------------------------------------------------------------------------
    // Prueba    : getPosts devuelve los posts de la API
    // Verifica  : que el repositorio entregue exactamente la lista que respondió la API y que
    //             haya llamado una sola vez al endpoint GET /posts.
    // --------------------------------------------------------------------------------------------
    @Test
    fun getPosts_devuelveLosPostsDeLaApi() = runTest {
        /*
         * coEvery es una función de MockK que se ejecuta en esta línea para configurar
         * una simulación, pero NO ejecuta realmente api.getPosts(). Lo que hace es
         * registrar una regla: cuando posteriormente alguien invoque api.getPosts(),
         * MockK interceptará esa llamada y devolverá automáticamente postsDePrueba,
         * sin conectarse a la API REST real. Se utiliza coEvery porque getPosts()
         * es una función suspendida (suspend) de Kotlin.
         */
        coEvery { api.getPosts() } returns postsDePrueba

        val resultado = repository.getPosts()       // Actuar: se llama al método probado

        resultado shouldBe postsDePrueba            // Verificar: misma lista que la API
        coVerify(exactly = 1) { api.getPosts() }    // Verificar: se llamó una sola vez a la API
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : getPost devuelve el post pedido
    // Verifica  : que el repositorio pase el id correcto a GET /posts/{id} y entregue su respuesta.
    // --------------------------------------------------------------------------------------------
    @Test
    fun getPost_devuelveElPostPedido() = runTest {
        coEvery { api.getPost(2) } returns postsDePrueba[1]  // Solo responde si piden el id 2

        val resultado = repository.getPost(2)   // Pide el post 2

        resultado.title shouldBe "Título 2"         // Es el post esperado
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : getPosts propaga los errores de red
    // Verifica  : que el repositorio no oculte el error, para que el ViewModel pueda mostrarlo.
    // --------------------------------------------------------------------------------------------
    @Test
    fun getPosts_cuandoFallaLaRed_lanzaLaExcepcion() = runTest {
        coEvery { api.getPosts() } throws IOException("Sin conexión")  // La API falsa falla

        val error = shouldThrow<IOException> {      // Se espera que se lance IOException
            repository.getPosts()
        }

        error.message shouldBe "Sin conexión"       // Es el mismo error de la API
    }
}
