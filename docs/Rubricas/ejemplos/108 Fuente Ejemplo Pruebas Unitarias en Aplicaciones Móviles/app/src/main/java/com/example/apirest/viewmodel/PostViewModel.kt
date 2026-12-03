// ================================================================================================
// Clase     : PostViewModel
// Paquete   : com.example.apirest.viewmodel
// Propósito : Mantiene el estado de la pantalla (PostUiState) y pide los posts al repositorio.
//             Sobrevive a la rotación de pantalla, por lo que no se repite la descarga.
// ================================================================================================
package com.example.apirest.viewmodel  // Paquete del ViewModel

import androidx.lifecycle.ViewModel                   // Clase base ViewModel
import androidx.lifecycle.viewModelScope              // Alcance de corrutinas del VM
import com.example.apirest.data.model.Post            // Modelo de datos (Parte 6)
import com.example.apirest.repository.PostRepository  // Fuente de datos
import kotlinx.coroutines.flow.MutableStateFlow       // Flujo de estado modificable
import kotlinx.coroutines.flow.StateFlow              // Flujo de estado de solo lectura
import kotlinx.coroutines.flow.asStateFlow            // Convierte a solo lectura
import kotlinx.coroutines.flow.update                 // Modifica el estado actual (Parte 6)
import kotlinx.coroutines.launch                      // Lanza una corrutina

// PRUEBAS: el repositorio llega por el constructor (inyección de dependencias) para que las pruebas
// puedan entregar uno simulado. El valor por defecto mantiene el funcionamiento normal de la app.
class PostViewModel(                                          // Hereda de ViewModel
    private val repository: PostRepository = PostRepository()  // Repositorio de posts
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostUiState())        // Estado interno (modificable)
    val uiState: StateFlow<PostUiState> = _uiState.asStateFlow()  // Estado público (solo lectura)

    init {            // Se ejecuta al crear el VM
        fetchPosts()  // Carga inicial de datos
    }

    // --------------------------------------------------------------------------------------------
    // Función   : fetchPosts
    // Propósito : Descarga los posts en segundo plano y actualiza el estado según el resultado.
    //             Es pública para que la pantalla pueda reintentar si ocurre un error.
    // --------------------------------------------------------------------------------------------
    fun fetchPosts() {                                                      // Obtiene los posts
        viewModelScope.launch {                                             // Corrutina en el VM
            _uiState.value = PostUiState(isLoading = true)                  // Estado: cargando
            try {                                                           // Intenta la petición
                val posts = repository.getPosts()                           // Llamada a la API
                _uiState.value = PostUiState(posts = posts)                 // Estado: datos listos
            } catch (e: Exception) {                                        // Sin red o timeout
                _uiState.value = PostUiState(errorMessage = buildError(e))  // Estado: error
            }
        }
    }

    // --------------------------------------------------------------------------------------------
    // Función   : buildError
    // Propósito : Construye un mensaje legible a partir de la excepción recibida.
    // --------------------------------------------------------------------------------------------
    private fun buildError(e: Exception): String {         // Función auxiliar privada
        val detail = e.message ?: "error desconocido"      // Detalle o texto por defecto
        return "No se pudieron cargar los posts: $detail"  // Mensaje para el usuario
    }

    // ============================================================================================
    // DESAFÍO (Parte 6 de la guía): funciones públicas para los demás métodos HTTP.
    // JSONPlaceholder simula las escrituras: responde bien, pero no guarda nada. Por eso cada
    // función actualiza también la lista local, para que el cambio se vea en la pantalla.
    // Si una acción falla, la lista se mantiene y solo se informa con un mensaje.
    // ============================================================================================

    // --------------------------------------------------------------------------------------------
    // Función   : getPost
    // Propósito : GET /posts/{id}. Consulta un post y muestra su título en un mensaje.
    // --------------------------------------------------------------------------------------------
    fun getPost(id: Int) {                                     // ID del post a consultar
        viewModelScope.launch {                                // Corrutina en el VM
            try {                                              // Intenta la petición
                val post = repository.getPost(id)              // Llamada a la API
                showMessage("GET #${post.id}: ${post.title}")  // Informa el resultado
            } catch (e: Exception) {                           // Sin red o error HTTP
                showMessage("GET #$id falló: ${e.message}")    // Informa el error
            }
        }
    }

    // --------------------------------------------------------------------------------------------
    // Función   : createPost
    // Propósito : POST /posts. Crea un post de ejemplo y lo agrega al inicio de la lista.
    //             La API siempre responde id = 101, así que localmente se calcula un id libre:
    //             LazyColumn falla si dos filas tienen la misma clave (key).
    // --------------------------------------------------------------------------------------------
    fun createPost() {                                                   // Crea un post de ejemplo
        val newPost = Post(                                              // Datos que se enviarán
            userId = 1,                                                  // Autor de ejemplo
            id = 0,                                                      // El id lo asigna la API
            title = "Post creado desde la app",                          // Título de ejemplo
            body = "Enviado con @POST y Retrofit."                       // Cuerpo de ejemplo
        )
        viewModelScope.launch {                                          // Corrutina en el VM
            try {                                                        // Intenta la petición
                val created = repository.createPost(newPost)             // Llamada a la API
                _uiState.update { state ->                               // Actualiza el estado
                    val freeId = (state.posts.maxOfOrNull { it.id } ?: 0) + 1  // Siguiente id libre
                    state.copy(                                          // Copia con cambios
                        posts = listOf(created.copy(id = freeId)) + state.posts,  // Va al inicio
                        message = "POST: la API respondió id ${created.id}"  // Informa el resultado
                    )
                }
            } catch (e: Exception) {                                     // Sin red o error HTTP
                showMessage("POST falló: ${e.message}")                  // Informa el error
            }
        }
    }

    // --------------------------------------------------------------------------------------------
    // Función   : updatePost
    // Propósito : PUT /posts/{id}. Marca el título como editado y reemplaza el post en la lista.
    //             Los posts creados en la app no existen en la API: su PUT responde con error.
    // --------------------------------------------------------------------------------------------
    fun updatePost(post: Post) {                                         // Post a modificar
        val edited = post.copy(                                          // Copia con el cambio
            title = post.title.removeSuffix(EDITED_MARK) + EDITED_MARK   // Evita repetir la marca
        )
        viewModelScope.launch {                                          // Corrutina en el VM
            try {                                                        // Intenta la petición
                val updated = repository.updatePost(edited)              // Llamada a la API
                _uiState.update { state ->                               // Actualiza el estado
                    state.copy(                                          // Copia con cambios
                        posts = state.posts.map {                        // Recorre la lista
                            if (it.id == post.id) updated else it        // Reemplaza solo ese post
                        },
                        message = "PUT #${post.id}: post actualizado"    // Informa el resultado
                    )
                }
            } catch (e: Exception) {                                     // Sin red o error HTTP
                showMessage("PUT #${post.id} falló: ${e.message}")       // Informa el error
            }
        }
    }

    // --------------------------------------------------------------------------------------------
    // Función   : deletePost
    // Propósito : DELETE /posts/{id}. Si la API responde con éxito, lo quita de la lista.
    // --------------------------------------------------------------------------------------------
    fun deletePost(id: Int) {                                            // ID del post a eliminar
        viewModelScope.launch {                                          // Corrutina en el VM
            try {                                                        // Intenta la petición
                val response = repository.deletePost(id)                 // Llamada a la API
                if (response.isSuccessful) {                             // Código HTTP 2xx
                    _uiState.update { state ->                           // Actualiza el estado
                        state.copy(                                      // Copia con cambios
                            posts = state.posts.filter { it.id != id },  // Quita el post
                            message = "DELETE #$id: HTTP ${response.code()}"  // Informa el resultado
                        )
                    }
                } else {                                                 // Código HTTP de error
                    showMessage("DELETE #$id falló: HTTP ${response.code()}")  // Informa el error
                }
            } catch (e: Exception) {                                     // Sin red o timeout
                showMessage("DELETE #$id falló: ${e.message}")           // Informa el error
            }
        }
    }

    // --------------------------------------------------------------------------------------------
    // Función   : clearMessage
    // Propósito : Borra el mensaje cuando la pantalla ya lo mostró, para no repetirlo.
    // --------------------------------------------------------------------------------------------
    fun clearMessage() {                             // La llama PostScreen
        _uiState.update { it.copy(message = null) }  // Quita el mensaje del estado
    }

    // --------------------------------------------------------------------------------------------
    // Función   : showMessage
    // Propósito : Publica un mensaje sin alterar la lista de posts.
    // --------------------------------------------------------------------------------------------
    private fun showMessage(text: String) {          // Función auxiliar privada
        _uiState.update { it.copy(message = text) }  // Solo cambia el mensaje
    }

    private companion object {                       // Constantes de la clase
        const val EDITED_MARK = " (editado)"         // Marca del título editado
    }
}
