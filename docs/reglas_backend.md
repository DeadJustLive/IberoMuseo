<!-- @pca:start
@id(docs.reglas_backend)
@kind(doc)
@relates(docs.convenciones)
@desc(Reglas y convenciones de backend, lógica de negocio y arquitectura de datos en Kotlin)
@pca:end -->
# Reglas de Lógica de Negocio y Datos — Kotlin & MVVM

> **Instrucción para la IA:** Aplica estas directrices para la lógica de negocio, repositorios, persistencia en Room, servicios Retrofit y cálculo algorítmico.

---

## 1. Arquitectura de Tres Capas (Clean MVVM)

```text
┌────────────────────────────────────────────────────────┐
│               Capa de Presentación                     │
│  - ViewModel (Transforma datos a UiState)              │
└──────────────────────────┬─────────────────────────────┘
                           │ Llama a operaciones de negocio
┌──────────────────────────▼─────────────────────────────┐
│                 Capa de Dominio                        │
│  - Modelos puros (Product, Museum, Order, Quote)       │
│  - Reglas algorítmicas puras (ShippingCalculator)      │
│  - [REGLA DURA]: Prohibido importar android.* aquí     │
└──────────────────────────┬─────────────────────────────┘
                           │ Solicita persistencia o red
┌──────────────────────────▼─────────────────────────────┐
│                 Capa de Datos                          │
│  - Repositorios (CatalogRepository, OrderRepository)   │
│  - Fuentes locales: Room (DAO, Entities)               │
│  - Fuentes remotas: Retrofit (ApiService, DTOs)        │
└────────────────────────────────────────────────────────┘
```

---

## 2. Regla de Oro del Dominio Puro (`KOT-DOM-01`)

- Las clases que contengan reglas de cálculo matemático o negocio central (como `ShippingCalculator`) deben ser **Kotlin puro**.
- **Prohibido:** Cualquier importación de librerías del framework de Android (`import android.*`) dentro de la lógica del cotizador.
- **Beneficio:** Permite que las pruebas unitarias con JUnit se ejecuten en la máquina virtual local (JVM) en milisegundos, sin necesidad de emulador ni instrumentación.

Ejemplo del contrato acordado:
```kotlin
object ShippingCalculator {
    fun calcular(
        pesoKg: Double,
        destino: Destino,
        courier: Courier
    ): Cotizacion {
        require(pesoKg > 0) { "El peso debe ser mayor a 0 kg" }
        // Lógica de cálculo matemático algorítmico
        return Cotizacion(
            courier = courier,
            costoFinal = total,
            plazoDiasHabiles = plazo
        )
    }
}
```

---

## 3. Inmutabilidad y Modelado Seguro (`KOT-MOD-01`)

- **Inmutabilidad por defecto:** Usar siempre `val` en lugar de `var`.
- **Colecciones inmutables:** Exponer `List<T>`, jamás `ArrayList` o `MutableList` fuera de la función interna.
- **Modelos como Data Classes:**
  ```kotlin
  data class Product(
      val id: String,
      val name: String,
      val description: String,
      val price: Double,
      val weightKg: Double,
      val imageUrl: String
  )
  ```
- **Estados finitos mediante `sealed class` o `sealed interface`:**
  ```kotlin
  enum class OrderStatus {
      PENDING,
      IN_PROCESS,
      COMPLETED
  }
  ```

---

## 4. Patrón Repositorio y Fuente Única de Verdad (`KOT-DAT-01`)

- Los repositorios son la única puerta de entrada a los datos para el ViewModel.
- **Consultas reactivas:** Las lecturas a Room devuelven `Flow<List<T>>` para que la UI se actualice automáticamente ante cualquier inserción o cambio.
- **Operaciones puntuales:** Las escrituras a Room y las consultas a Retrofit son funciones suspendidas (`suspend fun`).

Ejemplo de contrato de repositorio:
```kotlin
interface CatalogRepository {
    fun getProducts(): Flow<List<Product>>
    fun getCourses(): Flow<List<Course>>
    suspend fun refreshCatalog(): Result<Unit>
}
```

---

## 5. Manejo Funcional de Errores (`KOT-ERR-01`)

- **Prohibido tragar excepciones (`CONV-ERR-01`):** No usar bloques `try/catch` vacíos.
- Emplear `Result<T>` estándar de Kotlin o una jerarquía sellada `Resource<T>` para operaciones asíncronas:
  ```kotlin
  sealed interface Resource<out T> {
      data class Success<out T>(val data: T) : Resource<T>
      data class Error(val error: AppError) : Resource<Nothing>
      data object Loading : Resource<Nothing>
  }
  ```
- Validar precondiciones al inicio con `require()` o `check()` (`CONV-ERR-03`).

---

## 6. Persistencia, Sincronización y Seguridad de Datos (`KOT-SEC-01`)

- En cumplimiento de las Leyes N.º 21.719 y N.º 19.628, los datos almacenados en Room corresponden estrictamente a identificadores y nombres simulados.
- Las tablas en SQLite/Room usan nomenclatura en plural y `snake_case` (`CONV-NAM-05`): `cart_items`, `orders`, `catalog_products`, `catalog_courses`.

### A. Estrategia Cache-First y Sincronización Inteligente (`KOT-DAT-02`)
- **Room como Fuente Única de Verdad (SSOT):** La UI solo observa `Flow<List<T>>` desde Room. Nunca espera una petición de red para mostrar contenido.
- **Evitar peticiones innecesarias:** El repositorio consulta un endpoint ligero de versión/timestamp (`version` o cabecera `If-Modified-Since`). Solo si la versión remota es mayor a la almacenada localmente, se descarga el catálogo y se actualiza Room. Si no hay cambios, se omite la descarga de datos pesados.

### B. Integridad de Precios y Anti-Tampering (`KOT-SEC-02`)
- **Regla de Oro de Seguridad en Pagos:** Jamás confiar en los precios almacenados o manipulables en el cliente móvil.
- Al procesar el checkout o confirmar una solicitud, la app envía únicamente los identificadores (`productId`/`courseId`) y las cantidades (`quantity`).
- La capa de datos / backend valida y recalcula los precios unitarios y subtotales directamente contra el catálogo oficial autenticado antes de generar la orden, impidiendo cualquier alteración local maliciosa de precios o subtotales.

### C. Idempotencia y Prevención de Duplicación (`KOT-SEC-03`)
- **Clave de Idempotencia en Checkout:** Toda confirmación de solicitud genera una clave única `idempotencyKey = UUID.randomUUID().toString()`. Si ocurre un fallo de red o timeout y el usuario reintenta, la petición viaja con la misma clave. El sistema verifica si dicha clave ya fue procesada; de ser así, devuelve la orden existente sin crear una solicitud duplicada ni procesar doble cargo.
- **Deduplicación en Carrito (Room):** La entidad `CartEntity` define una restricción de unicidad compuesta sobre `(item_id, item_type)`. Agregar un ítem que ya reside en el carrito no inserta una nueva fila: ejecuta un incremento atómico de cantidad (`quantity += 1`).
- **Deduplicación en Favoritos:** La tabla `favorites` define `item_id` como clave única; marcar o desmarcar un ítem es una operación estrictamente idempotente.



---

## 7. Arquitectura de Manejo de Errores y Excepciones Globales (`KOT-ERR-02`)

Para garantizar que **la aplicación jamás se caiga** ante fallos de red, base de datos o lógica, se implementa una estrategia de defensa en capas con separación clara de paquetes:

### A. Estructura de Carpetas de Errores
```text
cl/duoc/museodelosmuseos/
├── core/
│   ├── error/                             # Manejo de errores transversal e interno
│   │   ├── AppError.kt                    # Jerarquía sellada (Dominio, DB, Inesperados)
│   │   ├── ErrorMapper.kt                 # Mapeo de Throwable -> AppError
│   │   └── GlobalCrashHandler.kt          # Red de seguridad global (Thread.UncaughtExceptionHandler)
│   │
│   └── network/                           # Módulo aislado de API
│       ├── error/                         # Errores específicos de la API y red
│       │   ├── NetworkError.kt            # HTTP (4xx, 5xx), Timeout, NoConnection, JsonParse
│       │   └── SafeApiCall.kt             # Función de orden superior segura para llamadas Retrofit
│       └── NetworkConnectivityObserver.kt # Detección de conectividad (fallback a Room)
```

### B. Módulo de Red Aislado (`core/network/error/`)

Las llamadas a la API se encapsulan mediante una función de orden superior `safeApiCall` que captura excepciones de red y las transforma en errores tipados:

```kotlin
sealed interface NetworkError : AppError {
    data object NoInternet : NetworkError { override val userMessage = "Sin conexión a internet. Mostrando contenido local." }
    data object Timeout : NetworkError { override val userMessage = "El servidor tardó demasiado en responder. Inténtalo más tarde." }
    data class ServerError(val code: Int) : NetworkError { override val userMessage = "Servicio no disponible temporalmente (Error $code)." }
    data object SerializationError : NetworkError { override val userMessage = "Error al procesar la respuesta del servidor." }
    data class Unknown(val cause: Throwable) : NetworkError { override val userMessage = "Ocurrió un error inesperado al conectar con el servidor." }
}

suspend fun <T> safeApiCall(apiCall: suspend () -> T): Result<T> {
    return try {
        Result.success(apiCall())
    } catch (e: UnknownHostException) {
        Result.failure(NetworkError.NoInternet)
    } catch (e: SocketTimeoutException) {
        Result.failure(NetworkError.Timeout)
    } catch (e: HttpException) {
        Result.failure(NetworkError.ServerError(e.code()))
    } catch (e: JsonSyntaxException) {
        Result.failure(NetworkError.SerializationError)
    } catch (e: Throwable) {
        Result.failure(NetworkError.Unknown(e))
    }
}
```

### C. Errores Internos y de Dominio (`core/error/AppError.kt`)

```kotlin
sealed interface AppError : Throwable {
    val userMessage: String

    // Errores de Base de Datos Local
    sealed interface Database : AppError {
        data class ReadError(val cause: Throwable) : Database { override val userMessage = "Error al cargar la información local." }
        data class WriteError(val cause: Throwable) : Database { override val userMessage = "No se pudieron guardar los cambios localmente." }
    }

    // Errores de Dominio / Validación de Negocio
    sealed interface Domain : AppError {
        data class InvalidWeight(val weight: Double) : Domain { override val userMessage = "El peso del despacho debe ser mayor a 0 kg." }
        data object EmptyCart : Domain { override val userMessage = "El carrito está vacío. Agrega ítems antes de continuar." }
        data class UnsupportedZone(val courier: String) : Domain { override val userMessage = "El courier seleccionado no despacha a esta zona." }
    }
}
```

### D. Red de Seguridad en ViewModels (`CoroutineExceptionHandler`)

Para que ninguna corrutina no capturada termine el proceso de la app, todo `ViewModel` utiliza un handler seguro que mapea la excepción al estado `Error` de la UI:

```kotlin
abstract class BaseViewModel<State, Event> : ViewModel() {
    protected val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        val appError = ErrorMapper.map(throwable)
        handleErrorState(appError)
    }

    protected abstract fun handleErrorState(error: AppError)
}
```

### E. Red de Seguridad Global de la Aplicación (`GlobalCrashHandler.kt`)

En el `onCreate()` de la clase Application (`MuseoApp.kt`), se registra un `UncaughtExceptionHandler` por defecto para registrar cualquier excepción crítica de hilos en segundo plano sin cerrar abruptamente la app sin feedback visual.

