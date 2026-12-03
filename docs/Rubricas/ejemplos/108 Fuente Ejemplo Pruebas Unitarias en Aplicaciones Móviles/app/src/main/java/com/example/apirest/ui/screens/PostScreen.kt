// ================================================================================================
// Archivo   : PostScreen.kt
// Paquete   : com.example.apirest.ui.screens
// Propósito : Pantalla principal. Observa el estado del ViewModel y muestra carga, error o lista.
// ================================================================================================
package com.example.apirest.ui.screens  // Paquete de pantallas

import androidx.compose.foundation.layout.Arrangement        // Separación entre elementos
import androidx.compose.foundation.layout.Box                // Contenedor apilado
import androidx.compose.foundation.layout.Column             // Contenedor vertical
import androidx.compose.foundation.layout.PaddingValues      // Márgenes internos de listas
import androidx.compose.foundation.layout.Row                // Contenedor horizontal (Parte 6)
import androidx.compose.foundation.layout.Spacer             // Espacio vacío
import androidx.compose.foundation.layout.fillMaxSize        // Ocupa todo el espacio
import androidx.compose.foundation.layout.fillMaxWidth       // Ocupa todo el ancho
import androidx.compose.foundation.layout.height             // Alto fijo
import androidx.compose.foundation.layout.padding            // Margen interno
import androidx.compose.foundation.lazy.LazyColumn           // Lista vertical eficiente
import androidx.compose.foundation.lazy.items                // Recorre una lista en LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState  // Posición de la lista (Parte 6)
import androidx.compose.material3.Button                     // Botón Material 3
import androidx.compose.material3.Card                       // Tarjeta Material 3
import androidx.compose.material3.CardDefaults               // Valores por defecto de Card
import androidx.compose.material3.CircularProgressIndicator  // Indicador de carga
import androidx.compose.material3.ExperimentalMaterial3Api   // API experimental de M3
import androidx.compose.material3.FloatingActionButton       // Botón flotante (Parte 6)
import androidx.compose.material3.MaterialTheme              // Acceso al tema
import androidx.compose.material3.Scaffold                   // Estructura base de pantalla
import androidx.compose.material3.SnackbarHost               // Zona de mensajes (Parte 6)
import androidx.compose.material3.SnackbarHostState          // Estado de mensajes (Parte 6)
import androidx.compose.material3.Text                       // Texto
import androidx.compose.material3.TextButton                 // Botón de texto (Parte 6)
import androidx.compose.material3.TopAppBar                  // Barra superior
import androidx.compose.runtime.Composable                   // Anotación @Composable
import androidx.compose.runtime.LaunchedEffect               // Efecto con corrutina (Parte 6)
import androidx.compose.runtime.collectAsState               // Flow -> State de Compose
import androidx.compose.runtime.getValue                     // Permite usar "by"
import androidx.compose.runtime.mutableIntStateOf            // Estado entero (Parte 6)
import androidx.compose.runtime.remember                     // Conserva un valor (Parte 6)
import androidx.compose.runtime.saveable.rememberSaveable    // Conserva al rotar (Parte 6)
import androidx.compose.runtime.setValue                     // Permite "var ... by" (Parte 6)
import androidx.compose.ui.Alignment                         // Alineaciones
import androidx.compose.ui.Modifier                          // Modificadores de UI
import androidx.compose.ui.platform.testTag                  // Etiqueta para pruebas de UI
import androidx.compose.ui.unit.dp                           // Unidad dp
import com.example.apirest.data.model.Post                   // Modelo de datos
import com.example.apirest.viewmodel.PostViewModel           // ViewModel de la pantalla

// PRUEBAS: etiqueta (testTag) del indicador de carga. Las pruebas de UI la buscan por este nombre,
// porque el indicador no tiene texto visible.
const val TAG_CARGANDO = "cargando"

// ================================================================================================
// Función   : PostScreen
// Propósito : Arma la pantalla con Scaffold y decide qué mostrar según el estado actual.
// Parámetros: viewModel -> instancia de PostViewModel creada en MainActivity.
// ================================================================================================
@OptIn(ExperimentalMaterial3Api::class)                       // TopAppBar es experimental
@Composable                                                   // Función de interfaz
fun PostScreen(viewModel: PostViewModel) {                    // Pantalla principal
    val uiState by viewModel.uiState.collectAsState()         // Observa el estado del VM
    val error = uiState.errorMessage                          // Copia local del error
    val snackbarHostState = remember { SnackbarHostState() }  // Controla los mensajes (Parte 6)

    // Parte 6: cada vez que cambia el mensaje del estado, se muestra en un Snackbar y se borra.
    LaunchedEffect(uiState.message) {             // Se relanza si cambia el mensaje
        uiState.message?.let { text ->            // Solo si hay un mensaje
            snackbarHostState.showSnackbar(text)  // Espera a que desaparezca
            viewModel.clearMessage()              // Evita mostrarlo otra vez
        }
    }

    Scaffold(                                                     // Estructura con barra superior
        topBar = {                                                // Contenido de la barra
            TopAppBar(title = { Text("Listado de Posts") })       // Título de la pantalla
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },       // Zona de mensajes (Parte 6)
        floatingActionButton = {                                  // Botón flotante (Parte 6)
            if (!uiState.isLoading && error == null) {            // Solo con la lista visible
                FloatingActionButton(onClick = { viewModel.createPost() }) {  // POST /posts
                    Text("+")                                     // Texto del botón
                }
            }
        }
    ) { innerPadding ->                                           // Márgenes seguros del sistema
        Box(                                                      // Contenedor del contenido
            modifier = Modifier                                   // Modificadores del Box
                .fillMaxSize()                                    // Ocupa toda la pantalla
                .padding(innerPadding),                           // Respeta barras (edge-to-edge)
            contentAlignment = Alignment.Center                   // Centra carga y error
        ) {
            when {                                                // Elige qué mostrar
                uiState.isLoading -> CircularProgressIndicator(   // 1) Cargando
                    modifier = Modifier.testTag(TAG_CARGANDO)     // Etiqueta para las pruebas
                )
                error != null -> ErrorContent(                    // 2) Hubo un error
                    message = error,                              // Texto del error
                    onRetry = { viewModel.fetchPosts() }          // Acción del botón
                )
                else -> PostList(                                 // 3) Datos listos
                    posts = uiState.posts,                        // Posts a mostrar
                    onView = { viewModel.getPost(it.id) },        // GET /posts/{id} (Parte 6)
                    onEdit = { viewModel.updatePost(it) },        // PUT /posts/{id} (Parte 6)
                    onDelete = { viewModel.deletePost(it.id) }    // DELETE /posts/{id} (Parte 6)
                )
            }
        }
    }
}

// ================================================================================================
// Función   : PostList
// Propósito : Muestra los posts en una lista desplazable; solo dibuja los elementos visibles.
// Parámetros: posts                    -> posts a mostrar.
//             onView, onEdit, onDelete -> acciones de los botones de cada tarjeta (Parte 6).
// ================================================================================================
@Composable                                               // Función de interfaz
private fun PostList(                                     // Lista de posts
    posts: List<Post>,                                    // Datos de la lista
    onView: (Post) -> Unit,                               // Acción "Ver"
    onEdit: (Post) -> Unit,                               // Acción "Editar"
    onDelete: (Post) -> Unit                              // Acción "Eliminar"
) {
    // Parte 6: un post nuevo queda sobre la primera fila, fuera de la vista, porque LazyColumn
    // mantiene su posición usando las claves. Por eso, si aparece un id mayor arriba, se sube.
    val listState = rememberLazyListState()               // Posición de la lista (Parte 6)
    val firstId = posts.firstOrNull()?.id ?: 0            // ID de la primera fila
    var lastFirstId by rememberSaveable { mutableIntStateOf(firstId) }  // Sobrevive a la rotación

    LaunchedEffect(firstId) {                             // Se relanza si cambia la primera fila
        if (firstId > lastFirstId) {                      // Hay un post nuevo arriba
            listState.animateScrollToItem(0)              // Sube hasta el inicio
        }
        lastFirstId = firstId                             // Recuerda la primera fila actual
    }

    LazyColumn(                                           // Lista vertical perezosa
        modifier = Modifier.fillMaxSize(),                // Ocupa todo el espacio
        state = listState,                                // Permite mover la lista (Parte 6)
        // bottom = 88.dp evita que el botón flotante tape la última tarjeta (Parte 6)
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)  // Separación entre tarjetas
    ) {
        items(posts, key = { it.id }) { post ->           // Una fila por cada post
            PostCard(                                     // Dibuja la tarjeta
                post = post,                              // Datos de la tarjeta
                onView = { onView(post) },                // Botón "Ver"
                onEdit = { onEdit(post) },                // Botón "Editar"
                onDelete = { onDelete(post) }             // Botón "Eliminar"
            )
        }
    }
}

// ================================================================================================
// Función   : PostCard
// Propósito : Tarjeta que muestra el número, el título y el cuerpo de un post, más sus acciones.
// ================================================================================================
@Composable                                                              // Función de interfaz
private fun PostCard(                                                    // Tarjeta de un post
    post: Post,                                                          // Post a mostrar
    onView: () -> Unit,                                                  // Acción "Ver"
    onEdit: () -> Unit,                                                  // Acción "Editar"
    onDelete: () -> Unit                                                 // Acción "Eliminar"
) {
    Card(                                                                // Tarjeta Material 3
        modifier = Modifier.fillMaxWidth(),                              // Ancho completo
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)  // Sombra
    ) {
        Column(modifier = Modifier.padding(16.dp)) {                     // Contenido en columna
            Text(                                                        // Título del post
                text = "#${post.id} - ${post.title}",                    // Número y título
                style = MaterialTheme.typography.titleMedium             // Estilo de título
            )
            Spacer(modifier = Modifier.height(4.dp))                     // Espacio de 4 dp
            Text(                                                        // Cuerpo del post
                text = post.body,                                        // Contenido del post
                style = MaterialTheme.typography.bodyMedium              // Estilo de cuerpo
            )
            Row(                                                         // Acciones (Parte 6)
                modifier = Modifier.fillMaxWidth(),                      // Ancho completo
                horizontalArrangement = Arrangement.End                  // Alinea a la derecha
            ) {
                TextButton(onClick = onView) { Text("Ver") }             // GET /posts/{id}
                TextButton(onClick = onEdit) { Text("Editar") }          // PUT /posts/{id}
                TextButton(onClick = onDelete) { Text("Eliminar") }      // DELETE /posts/{id}
            }
        }
    }
}

// ================================================================================================
// Función   : ErrorContent
// Propósito : Muestra el mensaje de error y un botón para volver a intentar la descarga.
// ================================================================================================
@Composable                                                       // Función de interfaz
private fun ErrorContent(message: String, onRetry: () -> Unit) {  // Vista de error
    Column(                                                       // Contenedor vertical
        modifier = Modifier.padding(24.dp),                       // Margen interno
        horizontalAlignment = Alignment.CenterHorizontally        // Centra horizontalmente
    ) {
        Text(                                                     // Mensaje de error
            text = message,                                       // Texto recibido
            color = MaterialTheme.colorScheme.error               // Color de error del tema
        )
        Spacer(modifier = Modifier.height(12.dp))                 // Espacio de 12 dp
        Button(onClick = onRetry) {                               // Botón reintentar
            Text("Reintentar")                                    // Texto del botón
        }
    }
}
