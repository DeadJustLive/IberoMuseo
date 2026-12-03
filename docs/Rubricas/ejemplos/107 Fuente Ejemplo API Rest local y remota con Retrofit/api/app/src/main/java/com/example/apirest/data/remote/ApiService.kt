// ================================================================================================
// Interfaz  : ApiService
// Paquete   : com.example.apirest.data.remote
// Propósito : Declara los endpoints HTTP de la API. Retrofit genera la implementación.
// ================================================================================================
package com.example.apirest.data.remote  // Paquete de acceso remoto

import com.example.apirest.data.model.Post  // Modelo que devuelve la API
import retrofit2.Response                   // Respuesta HTTP completa (Parte 6)
import retrofit2.http.Body                  // Objeto enviado como JSON (Parte 6)
import retrofit2.http.DELETE                // Anotación para DELETE (Parte 6)
import retrofit2.http.GET                   // Anotación para peticiones GET
import retrofit2.http.POST                  // Anotación para POST (Parte 6)
import retrofit2.http.PUT                   // Anotación para PUT (Parte 6)
import retrofit2.http.Path                  // Reemplaza {id} en la ruta (Parte 6)

interface ApiService {  // Contrato de la API REST

    // --------------------------------------------------------------------------------------------
    // Función   : getPosts
    // Propósito : GET https://jsonplaceholder.typicode.com/posts -> lista de 100 posts.
    // --------------------------------------------------------------------------------------------
    @GET("posts")                       // Ruta relativa a la URL base
    suspend fun getPosts(): List<Post>  // suspend: se ejecuta en corrutina

    // ============================================================================================
    // DESAFÍO (Parte 6 de la guía): otros métodos HTTP sobre el mismo recurso /posts.
    // ============================================================================================

    // --------------------------------------------------------------------------------------------
    // Función   : getPost
    // Propósito : GET /posts/{id} -> un solo post.
    // --------------------------------------------------------------------------------------------
    @GET("posts/{id}")                              // {id} se reemplaza por el parámetro
    suspend fun getPost(@Path("id") id: Int): Post  // @Path: valor que va en la URL

    // --------------------------------------------------------------------------------------------
    // Función   : createPost
    // Propósito : POST /posts -> crea un post. La API responde con el post y un id nuevo (101).
    // --------------------------------------------------------------------------------------------
    @POST("posts")                                  // Ruta del recurso
    suspend fun createPost(@Body post: Post): Post  // @Body: Gson envía el objeto como JSON

    // --------------------------------------------------------------------------------------------
    // Función   : updatePost
    // Propósito : PUT /posts/{id} -> reemplaza un post existente.
    // --------------------------------------------------------------------------------------------
    @PUT("posts/{id}")                                                   // Post a reemplazar
    suspend fun updatePost(@Path("id") id: Int, @Body post: Post): Post  // ID y datos nuevos

    // --------------------------------------------------------------------------------------------
    // Función   : deletePost
    // Propósito : DELETE /posts/{id} -> elimina un post. No trae datos, solo el código HTTP.
    // --------------------------------------------------------------------------------------------
    @DELETE("posts/{id}")                                        // Post a eliminar
    suspend fun deletePost(@Path("id") id: Int): Response<Unit>  // Response permite ver el código
}
