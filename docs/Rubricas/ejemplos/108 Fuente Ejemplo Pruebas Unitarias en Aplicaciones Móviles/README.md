# ApiRest: consumiendo una API REST con Retrofit

> **api-test:** copia del proyecto `api` dedicada a enseñar **pruebas en dispositivos móviles**. Ver
> la sección [Pruebas](#pruebas).

Proyecto de referencia de la **Guía 14 – Consumiendo una API REST** de la asignatura
*Desarrollo de Aplicaciones Móviles*. La app descarga 100 publicaciones (*posts*) desde
la API pública [JSONPlaceholder](https://jsonplaceholder.typicode.com/) y las muestra en una
lista hecha con Jetpack Compose, siguiendo la arquitectura **MVVM**.

**Qué hace la app**

- Muestra un indicador de carga, y luego la lista de posts.
- Si no hay Internet, muestra el error en rojo y un botón **Reintentar**, sin cerrarse.
- Al girar la pantalla conserva la lista sin volver a descargarla.
- Desafío de la Parte 6: cada tarjeta tiene los botones **Ver**, **Editar** y **Eliminar**, y el
  botón flotante **+** crea un post.

## Tecnología usada

| Tecnología | Versión | Para qué sirve |
|---|---|---|
| Android Gradle Plugin | 8.13.2 | Compila la app |
| Gradle | 8.13 | Herramienta de construcción |
| Kotlin | 2.2.20 | Lenguaje |
| Jetpack Compose (BOM) | 2025.08.00 | Interfaz declarativa con Material 3 |
| Retrofit | 2.11.0 | Cliente HTTP: convierte una interfaz Kotlin en llamadas a la API |
| Gson (`converter-gson`) | 2.11.0 | Convierte JSON en objetos Kotlin y viceversa |
| Corrutinas | 1.10.2 | Hacen la petición sin bloquear la pantalla |
| Lifecycle ViewModel | 2.9.2 | Guarda el estado y sobrevive a la rotación |
| Kotest (assertions) | 5.9.1 | Verificaciones legibles en las pruebas: `shouldBe` |
| MockK | 1.14.5 | Simula dependencias en las pruebas unitarias |
| kotlinx-coroutines-test | 1.10.2 | Controla las corrutinas en las pruebas: `runTest` |
| Compose UI Test | (BOM) | Pruebas de interfaz en el emulador |

Sistema operativo: `minSdk = 26` (**Android 8.0 Oreo**), `compileSdk` y `targetSdk = 36`.

> Si Android Studio sugiere actualizar el Android Gradle Plugin, responde que no: estas versiones
> están probadas en conjunto y cambiar una sola puede romper la compatibilidad.

## Diferencias con la guía

Quien desarrolle la guía debe tener presente lo siguiente:

| Tema | La guía | Este proyecto | Motivo |
|---|---|---|---|
| Versión mínima | `minSdk = 24` (Android 7.0) | `minSdk = 26` (Android 8.0) | El proyecto se pidió para Oreo. Es la única línea distinta en `app/build.gradle.kts`. |
| Parte 6 (desafío) | Se deja como investigación | Ya está resuelta | Todo lo agregado está marcado con `Parte 6` o `DESAFÍO` en los comentarios. |
| Íconos y `colors.xml` | Los genera la plantilla | Se crearon a mano | El proyecto no partió de la plantilla. Usa íconos adaptativos, disponibles desde Oreo. |
| Gradle | Se descarga de Internet | Viene incluido en el proyecto | No hay que descargarlo al abrir la app en otro PC. Ver la sección "Gradle incluido en el proyecto". |

Para obtener el código tal como aparece en la Parte 4 de la guía, ignora lo marcado como `Parte 6`.
Los archivos que cambian son `ApiService.kt`, `PostRepository.kt`, `PostUiState.kt`,
`PostViewModel.kt` y `PostScreen.kt`.

## Cómo ejecutarla

1. Abre la carpeta `api-test` en Android Studio (Narwhal 3 Feature Drop 2025.1.3 o superior).
2. Espera a que termine la sincronización de Gradle. En un PC nuevo, la primera vez descarga las
   librerías, por lo que necesita Internet. Gradle no se descarga: viene incluido.
3. Elige un emulador o teléfono con Android 8.0 o superior y presiona **Run ▶**.

También puedes instalarla desde la terminal:

```bash
gradlew.bat installDebug
```

## Pruebas

El proyecto tiene dos tipos de pruebas, en carpetas distintas de `app/src`:

| Tipo | Carpeta | Dónde corre | Librerías |
|---|---|---|---|
| Unitarias | `test/` | En el PC (JVM), sin emulador | JUnit4, Kotest (verificaciones), MockK (simulaciones), kotlinx-coroutines-test |
| Instrumentadas | `androidTest/` | En un emulador o teléfono | JUnit4, Compose UI Test |

### Archivos de prueba

| Archivo | Qué verifica |
|---|---|
| `test/.../repository/PostRepositoryTest.kt` | Que el repositorio entregue los posts de una `ApiService` simulada, pida el id correcto y propague los errores de red. |
| `test/.../viewmodel/PostViewModelTest.kt` | Que el ViewModel cargue los posts de un repositorio simulado, que `isLoading` sea `true` mientras descarga y que guarde un mensaje si ocurre un error. |
| `androidTest/.../ui/screens/PostScreenTest.kt` | Que la pantalla muestre el indicador de carga, los textos de un post y el botón **Reintentar** si hay error. |

Todas usan datos simulados: ninguna se conecta a JSONPlaceholder ni a `api-server`.

### Cómo ejecutarlas

En Android Studio: clic derecho sobre la carpeta `test` o `androidTest` (o sobre un archivo) y
**Run Tests**. Las instrumentadas necesitan un emulador encendido.

Desde la terminal:

```bash
gradlew.bat testDebugUnitTest
```

```bash
gradlew.bat connectedDebugAndroidTest
```

Los resultados se ven como página web en `app/build/reports/tests/testDebugUnitTest/index.html` y
`app/build/reports/androidTests/connected/debug/index.html`.

> `connectedDebugAndroidTest` corre en **todos** los dispositivos conectados y, al terminar,
> desinstala la app. Para usar solo el emulador, define antes la variable `ANDROID_SERIAL`, por
> ejemplo con `set ANDROID_SERIAL=emulator-5554`.

### Cambios al código original para poder probarlo

Solo tres cambios, marcados con `PRUEBAS` en los comentarios:

1. **`PostViewModel`** recibe el repositorio por su constructor:
   `class PostViewModel(private val repository: PostRepository = PostRepository())`.
2. **`PostRepository`** recibe la API por su constructor:
   `class PostRepository(private val api: ApiService = RetrofitInstance.api)`.
3. **`PostScreen`** agrega `Modifier.testTag(TAG_CARGANDO)` al indicador de carga, que no tiene texto
   por el cual buscarlo.

Antes, cada clase creaba su propia dependencia y una prueba no podía reemplazarla. Recibirla por el
constructor se llama **inyección de dependencias**. Gracias al valor por defecto, la app funciona
exactamente igual: `viewModel()` sigue creando el ViewModel sin argumentos.

### Conceptos clave

- **Mock (MockK):** objeto falso que imita una dependencia. Con `coEvery { ... } returns ...` se
  programa lo que responde una función `suspend`, y `coVerify { ... }` comprueba que se llamó.
- **Verificaciones (Kotest):** `resultado shouldBe esperado` se lee casi como una frase. Si no se
  cumple, la prueba falla y muestra ambos valores.
- **Corrutinas en pruebas:** `viewModelScope` usa `Dispatchers.Main`, que no existe en el PC. Por eso
  `Dispatchers.setMain(StandardTestDispatcher())` lo reemplaza, y `runTest` controla el tiempo:
  `runCurrent()` avanza sin terminar las esperas, y `advanceUntilIdle()` termina todo lo pendiente.
  Un `delay(1_000)` no espera un segundo real.
- **Compose UI Test:** `createComposeRule()` dibuja la pantalla en el emulador. `onNodeWithText` y
  `onNodeWithTag` buscan elementos, y `assertIsDisplayed()` verifica que se vean.
- **API falsa a mano:** en `PostScreenTest`, `ApiFalsa` implementa `ApiService`. En el emulador es
  más simple que usar MockK, que requiere una librería extra para Android.
- **Estructura Preparar, Actuar, Verificar:** cada prueba prepara la respuesta simulada, ejecuta lo
  que se prueba y luego verifica el resultado.

## Gradle incluido en el proyecto

- `gradle/wrapper/gradle-8.13-bin.zip`: la distribución de Gradle (131 MB).
- `gradle/dists/`: Gradle ya descomprimido (146 MB). Si falta, se regenera solo desde el zip.

`gradle-wrapper.properties` apunta al zip con una ruta relativa y usa `distributionBase=PROJECT`.
Las librerías (Compose, Retrofit, etc.) sí se descargan la primera vez en cada PC.

> **GitHub:** rechaza archivos de más de 100 MB, por lo que el `git push` de la Parte 3 de la guía
> fallará con este zip. `gradle/dists/` ya está en `.gitignore`. Para subir el proyecto, usa
> [Git LFS](https://git-lfs.com/) para el zip, o vuelve a la URL de descarga de la sección 5.5 de la
> guía y excluye el zip.

## Conectar un dispositivo Android por USB a un backend local

El comprimido del laboratorio incluye `api-server`, un servidor de prueba de ejemplo hecho en Flask
sobre el puerto 3000, con los mismos endpoints y donde los cambios son reales. **Este procedimiento
aplica exactamente igual a una API desarrollada en Spring Boot, conforme a los requerimientos de la
asignatura de Desarrollo de Aplicaciones Móviles.** Solo cambian el puerto y la ruta:

| | Flask (`api-server`) | Spring Boot |
|---|---|---|
| Puerto habitual | 3000 | 8080 |
| `adb reverse` | `adb reverse tcp:3000 tcp:3000` | `adb reverse tcp:8080 tcp:8080` |
| `BASE_URL` | `http://localhost:3000/api/posts/` | `http://localhost:8080/api/` (si el controlador publica `/api/posts`) |

La API debe responder las rutas y el JSON que espera `ApiService`. `BASE_URL` está en
`RetrofitInstance.kt` y **siempre debe terminar en `/`**. El proyecto apunta actualmente a
`http://localhost:3000/api/posts/`; para volver a JSONPlaceholder, usa la línea comentada en ese
archivo.

**Preparar el dispositivo**

1. En **Ajustes > Acerca del teléfono**, toca 7 veces **Número de compilación**. La ruta exacta varía
   según la marca.
2. En **Opciones de desarrollador**, activa **Depuración USB**.
3. Conecta el cable (debe permitir datos, no solo carga) y acepta la autorización en el teléfono.
4. Comprueba la conexión. El dispositivo debe aparecer con el estado `device`:

```bash
adb devices
```

**Opción A: `adb reverse` (recomendada)**

Dentro del teléfono, `localhost` es el propio teléfono, no tu PC. `adb reverse` redirige por el cable
un puerto del teléfono hacia el mismo puerto del PC:

```bash
adb reverse tcp:3000 tcp:3000
```

```kotlin
private const val BASE_URL = "http://localhost:3000/api/posts/"
```

No requiere Wi-Fi ni cambios en el manifest. Hay que repetir el comando cada vez que se reconecte el
cable o se reinicie el dispositivo.

**Opción B: IP local del PC**

Aquí el tráfico viaja **por Wi-Fi, no por el cable**. La depuración USB solo sirve para instalar y
depurar la app, y el teléfono y el PC deben estar en la misma red.

1. Averigua la IP del PC con `ipconfig` (por ejemplo, `192.168.1.50`).
2. Usa esa IP en la URL base: `http://192.168.1.50:3000/api/posts/`.
3. Android bloquea HTTP sin cifrar hacia otros equipos. Para permitirlo durante el desarrollo, esta
   app ya incluye este atributo en `<application>`, dentro de `AndroidManifest.xml`. Quítalo antes de
   publicar una app real:

   ```xml
   android:usesCleartextTraffic="true"
   ```

4. Permite el puerto en el Firewall de Windows. El backend debe escuchar en todas las interfaces:
   `api-server` ya usa `0.0.0.0`, y Spring Boot lo hace por defecto.

**Comprobar:** abre `http://localhost:3000/posts` en el navegador del teléfono (o la IP del PC, en la
opción B). Si ves el JSON, el teléfono ya llega al backend. El README de `api-server` incluye una
tabla con los errores más comunes.

## Arquitectura MVVM

Cada capa tiene una sola responsabilidad y solo conversa con la capa vecina. La pantalla nunca
llama directamente a la API.

```
PostScreen  --pide-->  PostViewModel  --pide-->  PostRepository  --GET /posts-->  API REST
PostScreen  <--StateFlow(PostUiState)--  PostViewModel  <--List<Post>--  PostRepository
```

```
app/src/main/java/com/example/apirest/
├── MainActivity.kt                Punto de entrada: tema y pantalla
├── data/
│   ├── model/Post.kt              Forma de un post (igual que el JSON)
│   └── remote/
│       ├── ApiService.kt          Endpoints HTTP
│       └── RetrofitInstance.kt    Cliente Retrofit único (singleton)
├── repository/PostRepository.kt   Punto único de acceso a los datos
├── viewmodel/
│   ├── PostUiState.kt             Lo que la pantalla debe mostrar
│   └── PostViewModel.kt           Guarda el estado y pide los datos
└── ui/
    ├── screens/PostScreen.kt      Dibuja carga, error o lista
    └── theme/                     Colores, tipografía y tema
```

## Aspectos relevantes del código

### 1. Permiso de Internet

Sin esta línea en `AndroidManifest.xml`, Android bloquea toda conexión y la app muestra un error:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

### 2. El modelo debe coincidir con el JSON

Gson asocia cada clave del JSON con la propiedad del mismo nombre. Si un nombre no coincide, ese
campo queda vacío, sin aviso.

```kotlin
data class Post(val userId: Int, val id: Int, val title: String, val body: String)
```

### 3. La interfaz de Retrofit

No se escribe código HTTP. Retrofit lee las anotaciones y genera la implementación. `suspend`
indica que la función se ejecuta dentro de una corrutina.

```kotlin
@GET("posts")
suspend fun getPosts(): List<Post>
```

### 4. El cliente es un singleton

Un `object` existe una sola vez en la app, y `by lazy` lo crea recién en el primer uso.
La URL base **debe terminar en `/`**: si no, Retrofit lanza una excepción al iniciar.

```kotlin
private const val BASE_URL = "https://jsonplaceholder.typicode.com/"
```

### 5. El estado baja y los eventos suben

- El ViewModel publica un `StateFlow<PostUiState>`. La versión modificable (`_uiState`) es privada,
  de modo que solo el ViewModel puede cambiar el estado.
- La pantalla lo observa con `collectAsState()` y se vuelve a dibujar cuando cambia.
- La pantalla solo pregunta tres cosas: ¿está cargando?, ¿hubo error? o ¿ya tengo los posts?

### 6. Los errores no cierran la app

La llamada va dentro de `try/catch`. Si falla, se guarda un mensaje en el estado:

```kotlin
try {
    val posts = repository.getPosts()
    _uiState.value = PostUiState(posts = posts)
} catch (e: Exception) {
    _uiState.value = PostUiState(errorMessage = buildError(e))
}
```

### 7. La rotación no repite la descarga

Al girar la pantalla, Android recrea la actividad, pero `viewModel()` entrega el mismo ViewModel.
La descarga se inicia en su bloque `init`, que se ejecuta una sola vez.

### 8. `innerPadding` en el Scaffold

`enableEdgeToEdge()` dibuja la app bajo las barras del sistema. Aplicar el `innerPadding` del
`Scaffold` evita que el contenido quede tapado.

## Parte 6: otros métodos HTTP

| Botón | Método | Endpoint | Función en `ApiService` |
|---|---|---|---|
| Ver | GET | `/posts/{id}` | `getPost(@Path("id") id: Int)` |
| + | POST | `/posts` | `createPost(@Body post: Post)` |
| Editar | PUT | `/posts/{id}` | `updatePost(@Path("id") id: Int, @Body post: Post)` |
| Eliminar | DELETE | `/posts/{id}` | `deletePost(@Path("id") id: Int)` |

El resultado de cada acción aparece en un mensaje inferior (Snackbar).

**JSONPlaceholder simula las escrituras:** responde como si guardara los cambios, pero no conserva
nada. Por eso:

- La app actualiza su lista local con cada respuesta. Si la cierras y la abres, vuelven los 100
  posts originales.
- **POST siempre responde `id = 101`.** Como `LazyColumn` falla si dos filas tienen la misma clave,
  el ViewModel asigna localmente el siguiente id libre (#101, #102...).
- **Los posts creados no existen en el servidor.** En ellos, **Ver** responde HTTP 404 y **Editar**
  responde HTTP 500. No es un error de la app: es el comportamiento esperado de esta API, y la app
  lo informa con un mensaje.
- **`DELETE` usa `Response<Unit>`** porque la respuesta no trae datos: solo interesa el código HTTP.

## Cómo verificar que funciona

1. **Lista:** al abrir la app aparece el indicador de carga y luego las tarjetas "#1 - sunt aut
   facere...".
2. **Errores:** activa el modo avión, cierra la app y ábrela. Debe aparecer el error en rojo y
   **Reintentar**. Desactiva el modo avión, espera unos segundos y presiona **Reintentar**.
3. **Rotación:** elimina un post y gira la pantalla. El post sigue eliminado, lo que demuestra que
   no se volvió a descargar la lista.
4. **Desafío:** prueba **+**, **Ver**, **Editar** y **Eliminar**, y lee el mensaje inferior.

## Problemas frecuentes

| Síntoma | Causa probable | Solución |
|---|---|---|
| "Unable to resolve host" en pantalla | El emulador no tiene Internet | Desactiva el modo avión o reinicia el emulador (Cold Boot) |
| "Failed to find target android-36" | Falta el SDK de API 36 | Instálalo en **Tools > SDK Manager** |
| Error de versión de Java al sincronizar | Gradle usa un JDK antiguo | En **Settings > Build, Execution, Deployment > Build Tools > Gradle**, elige `jbr-21` en Gradle JDK |
| "Expected BEGIN_ARRAY but was..." | El endpoint o el modelo no coinciden con el JSON | Verifica `@GET("posts")` y la URL base con `/` final |
| Unresolved reference en `com.example.apirest...` | El paquete del proyecto es otro | Revisa `namespace` y `applicationId`, y la primera línea de cada archivo `.kt` |

## GitHub y Trello (Parte 3 de la guía)

La parte colaborativa la realiza cada pareja. El nombre `ApiRest_GrupoX` en `settings.gradle.kts`
debe cambiarse por el número del grupo.

## Referencias

- [Retrofit](https://square.github.io/retrofit/)
- [Configurar Jetpack Compose](https://developer.android.com/develop/ui/compose/setup)
- [Corrutinas en Kotlin](https://kotlinlang.org/docs/coroutines-overview.html)
- [JSONPlaceholder](https://jsonplaceholder.typicode.com/)
