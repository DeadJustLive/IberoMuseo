// ================================================================================================
// Clase     : PostRepository
// Paquete   : com.example.apirest.repository
// Propósito : Única puerta de acceso a los datos. El ViewModel no sabe si vienen de la red
//             o de otra fuente; solo le pide los posts al repositorio.
// ================================================================================================
package com.example.apirest.repository  // Paquete del repositorio

import com.example.apirest.data.model.Post               // Modelo de datos
import com.example.apirest.data.remote.ApiService        // Contrato de la API (pruebas)
import com.example.apirest.data.remote.RetrofitInstance  // Acceso a la API
import retrofit2.Response                                // Respuesta HTTP (Parte 6)

// PRUEBAS: la API llega por el constructor para que las pruebas entreguen una simulada y no se
// conecten al servidor real. El valor por defecto mantiene el funcionamiento normal de la app.
class PostRepository(                                   // Repositorio de posts
    private val api: ApiService = RetrofitInstance.api  // Servicio de la API REST
) {

    // --------------------------------------------------------------------------------------------
    // Función   : getPosts
    // Propósito : Solicita la lista de posts a la API. Puede lanzar excepción si no hay red.
    // Retorna   : List<Post> con los posts recibidos.
    // --------------------------------------------------------------------------------------------
    suspend fun getPosts(): List<Post> {  // Función suspendida
        return api.getPosts()             // Llama al endpoint GET /posts
    }

    // ============================================================================================
    // DESAFÍO (Parte 6 de la guía): una función por cada endpoint nuevo.
    // ============================================================================================

    // --------------------------------------------------------------------------------------------
    // Función   : getPost
    // Propósito : Solicita un solo post por su ID.
    // --------------------------------------------------------------------------------------------
    suspend fun getPost(id: Int): Post {  // ID del post buscado
        return api.getPost(id)            // Llama a GET /posts/{id}
    }

    // --------------------------------------------------------------------------------------------
    // Función   : createPost
    // Propósito : Envía un post nuevo y devuelve el que responde la API.
    // --------------------------------------------------------------------------------------------
    suspend fun createPost(post: Post): Post {  // Datos del post nuevo
        return api.createPost(post)             // Llama a POST /posts
    }

    // --------------------------------------------------------------------------------------------
    // Función   : updatePost
    // Propósito : Reemplaza un post y devuelve el que responde la API.
    // --------------------------------------------------------------------------------------------
    suspend fun updatePost(post: Post): Post {  // Post con los datos nuevos
        return api.updatePost(post.id, post)    // Llama a PUT /posts/{id}
    }

    // --------------------------------------------------------------------------------------------
    // Función   : deletePost
    // Propósito : Elimina un post. Retorna la respuesta para revisar el código HTTP.
    // --------------------------------------------------------------------------------------------
    suspend fun deletePost(id: Int): Response<Unit> {  // ID del post a eliminar
        return api.deletePost(id)                      // Llama a DELETE /posts/{id}
    }
}
