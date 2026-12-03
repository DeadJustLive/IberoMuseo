// ================================================================================================
// Archivo   : PostViewModelTest.kt (src/test: prueba unitaria, se ejecuta en el PC sin emulador)
// Propósito : Verifica que PostViewModel cargue los posts desde un repositorio simulado (MockK),
//             que actualice el estado de la pantalla (PostUiState) y que maneje los errores.
// ================================================================================================
package com.example.apirest.viewmodel  // Mismo paquete que la clase probada

import com.example.apirest.data.model.Post               // Modelo de datos
import com.example.apirest.repository.PostRepository     // Dependencia que se simula
import io.kotest.matchers.collections.shouldBeEmpty      // Verifica que una lista esté vacía
import io.kotest.matchers.nulls.shouldBeNull             // Verifica que un valor sea null
import io.kotest.matchers.shouldBe                       // Verifica que dos valores sean iguales
import io.kotest.matchers.string.shouldContain           // Verifica que un texto contenga otro
import io.mockk.coEvery                                  // Programa la respuesta de una función suspend
import io.mockk.mockk                                    // Crea un objeto simulado (mock)
import kotlinx.coroutines.Dispatchers                    // Hilos donde corren las corrutinas
import kotlinx.coroutines.ExperimentalCoroutinesApi      // setMain/resetMain son experimentales
import kotlinx.coroutines.delay                          // Pausa (virtual en las pruebas)
import kotlinx.coroutines.test.StandardTestDispatcher    // Dispatcher controlado por la prueba
import kotlinx.coroutines.test.advanceUntilIdle          // Ejecuta todas las corrutinas pendientes
import kotlinx.coroutines.test.resetMain                 // Restaura Dispatchers.Main
import kotlinx.coroutines.test.runCurrent                // Ejecuta solo lo listo en este instante
import kotlinx.coroutines.test.runTest                   // Ejecuta código suspend en una prueba
import kotlinx.coroutines.test.setMain                   // Reemplaza Dispatchers.Main
import org.junit.After                                   // Se ejecuta después de cada prueba
import org.junit.Before                                  // Se ejecuta antes de cada prueba
import org.junit.Test                                    // Marca cada función como prueba
import java.io.IOException                               // Error típico de red

// ================================================================================================
// Clase     : PostViewModelTest
// Propósito : Agrupa las pruebas de PostViewModel.
// ================================================================================================
@OptIn(ExperimentalCoroutinesApi::class)
class PostViewModelTest {

    private val repository = mockk<PostRepository>()  // Repositorio falso: no usa la red

    private val postsDePrueba = listOf(               // Datos que "responderá" el repositorio
        Post(userId = 1, id = 1, title = "Título 1", body = "Cuerpo 1"),
        Post(userId = 1, id = 2, title = "Título 2", body = "Cuerpo 2")
    )

    // --------------------------------------------------------------------------------------------
    // Función   : prepararCorrutinas
    // Propósito : viewModelScope usa Dispatchers.Main, que no existe fuera de Android. Se reemplaza
    //             por un dispatcher de prueba; runTest lo usa para controlar el tiempo.
    // --------------------------------------------------------------------------------------------
    @Before
    fun prepararCorrutinas() {
        /*
         * Reemplaza el dispatcher Main de Android por StandardTestDispatcher(),
         * que permite controlar la ejecución de las corrutinas durante la prueba.
         * En lugar de ejecutarlas automáticamente en el hilo principal, podemos
         * decidir cuándo avanzan mediante funciones como advanceUntilIdle().
         * Así, las pruebas son predecibles y no necesitan ejecutar la interfaz
         * gráfica ni depender de los tiempos reales de ejecución.
         */
        Dispatchers.setMain(StandardTestDispatcher())  // Main controlado por la prueba
    }

    // --------------------------------------------------------------------------------------------
    // Función   : restaurarCorrutinas
    // Propósito : Devuelve Dispatchers.Main a su estado original para no afectar otras pruebas.
    // --------------------------------------------------------------------------------------------
    @After
    fun restaurarCorrutinas() {
        Dispatchers.resetMain()                        // Restaura Main
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : al crearse, carga los posts
    // Verifica  : que el estado final tenga los posts del repositorio, sin carga ni error.
    // --------------------------------------------------------------------------------------------
    @Test
    fun alCrearse_cargaLosPosts() = runTest {
        coEvery { repository.getPosts() } returns postsDePrueba  // Preparar: respuesta exitosa

        val viewModel = PostViewModel(repository)      // Actuar: init llama a fetchPosts()
        advanceUntilIdle()                             // Espera a que termine la corrutina

        val estado = viewModel.uiState.value           // Estado actual de la pantalla
        estado.posts shouldBe postsDePrueba            // Verificar: llegaron los posts
        estado.isLoading shouldBe false                // Ya no está cargando
        estado.errorMessage.shouldBeNull()             // Sin error
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : muestra "cargando" mientras espera la respuesta
    // Verifica  : que isLoading sea true durante la descarga y false al terminar.
    // --------------------------------------------------------------------------------------------
    @Test
    fun mientrasDescarga_estaCargando() = runTest {
        /*
         * coEvery configura una respuesta simulada para la función suspendida
         * repository.getPosts(), sin ejecutar realmente el repositorio.
         * A diferencia de returns, coAnswers permite ejecutar instrucciones
         * antes de devolver los datos. En este caso, delay(1_000) simula
         * que el repositorio tarda 1 segundo en responder, como podría ocurrir
         * al consultar una API REST. Si utilizamos runTest con un dispatcher
         * de prueba que comparte su planificador, ese segundo es virtual:
         * podemos avanzarlo con advanceUntilIdle() sin esperar realmente.
         * Finalmente, se devuelve postsDePrueba como respuesta simulada.
         */
        coEvery { repository.getPosts() } coAnswers {  // Respuesta que tarda 1 segundo
            delay(1_000)                     // Tiempo virtual: la prueba no espera
            postsDePrueba
        }

        val viewModel = PostViewModel(repository)        // Inicia la descarga
        runCurrent()                                     // Avanza hasta el delay, sin pasarlo

        viewModel.uiState.value.isLoading shouldBe true  // Verificar: está cargando

        advanceUntilIdle()                               // Termina el segundo virtual

        viewModel.uiState.value.isLoading shouldBe false // Verificar: terminó la carga
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : si falla el repositorio, guarda un mensaje de error
    // Verifica  : que la app no se cierre y que el estado tenga un error en vez de posts.
    // --------------------------------------------------------------------------------------------
    @Test
    fun siFallaLaRed_guardaElError() = runTest {
        coEvery { repository.getPosts() } throws IOException("Sin conexión")  // Preparar: falla

        val viewModel = PostViewModel(repository)      // Actuar
        advanceUntilIdle()                             // Espera a que termine la corrutina

        val estado = viewModel.uiState.value           // Estado actual de la pantalla
        estado.errorMessage!! shouldContain "Sin conexión"  // Verificar: mensaje no nulo con el detalle
        estado.posts.shouldBeEmpty()                   // Sin posts
        estado.isLoading shouldBe false                // Ya no está cargando
    }
}
