<!-- @pca:start
@id(docs.inventario_tecnologias)
@kind(doc)
@relates(docs.index)
@relates(docs.backend_local_offline)
@relates(docs.diccionario_portabilidad_ts)
@desc(Inventario detallado de herramientas frameworks y bibliotecas con mapa de archivos de implementacion)
@pca:end -->
# Inventario de Tecnologías, Bibliotecas y Frameworks por Archivo

> **Documento de Auditoría y Mapa de Dependencias**  
> **Proyecto:** IberoMuseos (`cl.duoc.iberomuseos`)  
> **Objetivo:** Identificar con precisión quirúrgica en qué archivos del proyecto se implementa cada herramienta tecnológica (Room SQLite, Escáner de Cámara, Jetpack Compose, Material Design 3, osmdroid, Coil y NotificationManager) para facilitar la evaluación académica, trazabilidad y posterior migración.

---

## 1. Resumen Ejecutivo del Stack

| Tecnología / Biblioteca | Propósito Principal | Estado en el Proyecto | Archivos Principales |
| :--- | :--- | :---: | :--- |
| **Room (SQLite)** | Persistencia local offline, SSOT de carrito, catálogo y pedidos | **Activo** | `data/local/` (`Entities.kt`, `MuseoDaos.kt`, `MuseoDatabase.kt`, etc.) |
| **Escáner Óptico / Cámara** | Lectura de códigos de barra EAN-13 / ISBN y modo laboratorio | **Activo** | `features/scanner/ui/BarcodeScannerDialog.kt`, `AndroidManifest.xml` |
| **Jetpack Compose** | Framework declarativo de UI moderno (100% Compose, 0 XML layouts) | **Activo** | Toda la capa de presentación (`features/**/ui/`, `core/theme/`, `shell/`) |
| **Material Design 3 (M3)** | Sistema de diseño, componentes accesibles y tema Dark-Only | **Activo** | `core/theme/`, todos los `Screen.kt`, `Dialog.kt`, `Card.kt` |
| **osmdroid (OpenStreetMap)** | Cartografía georreferenciada offline sin API keys pagas | **Activo** | `features/map/ui/MapScreen.kt`, `MapViewModel.kt`, `MuseoApp.kt` |
| **Coil 3** | Carga asíncrona y caché de imágenes locales y remotas | **Activo** | `MuseoApp.kt`, `CatalogItemCard.kt`, `HomePanels`, `PodcastScreen.kt` |
| **NotificationManager** | Alertas de estado de pedidos y aviso de paso a modo offline | **Activo** | `core/notification/MuseoNotificationHelper.kt`, `MuseoShell.kt` |
| **JUnit 4** | Pruebas unitarias de lógica pura y algoritmos en JVM sin emulador | **Activo** | `app/src/test/java/cl/duoc/iberomuseos/` (5 suites de pruebas) |

---

## 2. Room (Persistencia Local SQLite Offline-First)

Room opera como la **Fuente Única de Verdad (Single Source of Truth - SSOT)** de la aplicación, permitiendo que el catálogo, los favoritos, el carrito de compras y el historial de pedidos funcionen de forma completamente autónoma sin conexión a Internet.

### Archivos de Implementación:
1. **Entidades Relacionales (`@Entity`):**
   * [`IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/data/local/Entities.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/data/local/Entities.kt)
     * `CatalogItemEntity`: Caché de productos patrimoniales, precios, pesos y modalidad.
     * `CartItemEntity`: Líneas del carrito con índice único compuesto `(catalogItemId, modality)`.
     * `OrderEntity`: Pedidos guardados con serialización de ítems adquiridos (`itemsSummary`).
     * `FavoriteEntity`: Ítems guardados en la wishlist local.
     * `SyncMetadataEntity`: Llaves y hashes de versión para sincronización selectiva.
2. **Interfaces de Acceso a Datos (`@Dao`):**
   * [`IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/data/local/MuseoDaos.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/data/local/MuseoDaos.kt)
     * `CatalogLocalDao`: Métodos reactivos `observeAll(): Flow<List<CatalogItemEntity>>`, `count()`, `upsertAll()`.
     * `CartLocalDao`: Operaciones `observeCart()`, `insertIfAbsent()`, `updateQuantity()`, `clearAll()`.
     * `OrderLocalDao`: `observeOrders(): Flow<List<OrderEntity>>` y `upsertAll()`.
     * `FavoriteLocalDao`: `observeFavoriteIds(): Flow<List<String>>`, `insert()`, `delete()`.
3. **Instancia de Base de Datos (`@Database`):**
   * [`IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/data/local/MuseoDatabase.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/data/local/MuseoDatabase.kt)
     * Singleton thread-safe con `Room.databaseBuilder(...)`, versión de esquema 3 y migración segura.
4. **Repositorios y Consumidores de Room en Dominio:**
   * [`IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/data/local/CartSessionStore.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/data/local/CartSessionStore.kt): Conecta el DAO del carrito con `MutableStateFlow` para reactividad instantánea.
   * [`IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/data/local/OfflineFirstSyncManager.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/data/local/OfflineFirstSyncManager.kt): Orquestador de sincronización de catálogo en SQLite.
   * [`IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/orders/data/OrdersSampleData.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/orders/data/OrdersSampleData.kt): Enlaza `OrderLocalDao` para persistir pedidos confirmados.
   * [`IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/settings/ui/components/SyncCacheDialog.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/settings/ui/components/SyncCacheDialog.kt): Ejecuta `catalogDao.count()` para diagnóstico visual de la base de datos.

---

## 3. Escáner Óptico de Código de Barras y Cámara en Vivo

Se utiliza hardware de cámara real mediante la API nativa de Android `Camera2` incrustada directamente en Jetpack Compose, combinada con un fallback de emulación para laboratorio.

### Archivos de Implementación:
1. **Permisos y Manifiesto de Android:**
   * [`IberoMuseos/app/src/main/AndroidManifest.xml`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/AndroidManifest.xml)
     * `<uses-permission android:name="android.permission.CAMERA" />`
     * `<uses-feature android:name="android.hardware.camera" android:required="false" />`
2. **Interfaz de Usuario y Control de Cámara:**
   * [`IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/scanner/ui/BarcodeScannerDialog.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/scanner/ui/BarcodeScannerDialog.kt)
     * **Gestión de Permisos en Runtime:** `rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission())`.
     * **Visor de Cámara Real:** Implementado con `Camera2` (`CameraManager`, `CameraDevice`, `CameraCaptureSession`, `CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE`) proyectado en un `TextureView` mediante `AndroidView`.
     * **Ciclo de Vida:** Liberación garantizada de hardware con `DisposableEffect` y `onSurfaceTextureDestroyed`.
     * **Retícula Óptica de Escaneo:** Marco con esquinas resaltadas, láser central y selector de códigos de prueba de laboratorio (`LabBarcodeOption`) para evaluación docente en emuladores.

---

## 4. Jetpack Compose (100% de la UI Declarativa)

Toda la aplicación prescinde de archivos XML de layout tradicionales, construyéndose íntegramente sobre el stack reactivo de Jetpack Compose.

### Archivos de Implementación:
1. **Punto de Entrada y Navegación:**
   * [`IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/MainActivity.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/MainActivity.kt): `ComponentActivity.setContent { IberoMuseosApp() }`.
   * [`IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/shell/ui/MuseoShellNavHost.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/shell/ui/MuseoShellNavHost.kt): `NavHost`, animaciones de transición `fadeIn`/`fadeOut` y declaración de rutas composables.
2. **Gestión de Ciclo de Vida y Estado:**
   * Uso sistemático de `remember`, `rememberSaveable`, `mutableStateOf`, `mutableIntStateOf` en todos los `Route.kt`.
   * Consumo reactivo de flows con `collectAsStateWithLifecycle()` de `androidx.lifecycle.compose`.
3. **Todas las Pantallas Principales:**
   * [`HomeScreen.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/home/ui/HomeScreen.kt) (Hub de paneles de acceso).
   * [`CatalogScreen.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/catalog/ui/CatalogScreen.kt) (Buscador, tabs y lista de cards).
   * [`CartScreen.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/cart/ui/CartScreen.kt) (Carrito con cotizador integrado).
   * [`CheckoutScreen.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/checkout/ui/CheckoutScreen.kt) (Pasarela con couriers apilados).
   * [`OrdersScreen.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/orders/ui/OrdersScreen.kt) (Trazabilidad y fichas de detalle).
   * [`SettingsScreen.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/settings/ui/SettingsScreen.kt) (Configuración y modales interactivos).
   * [`PodcastScreen.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/podcast/ui/PodcastScreen.kt) (Reproductor de audio y episodios).
   * [`MapScreen.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/map/ui/MapScreen.kt) (Integración de osmdroid en `AndroidView`).

---

## 5. Material Design 3 (Material 3 / M3)

> **Confirmación:** **SÍ fue utilizado** en su totalidad. Es la biblioteca base de tokens visuales, temas, paleta de colores y componentes interactivos de la aplicación bajo el estándar Material 3 (modo oscuro forzado según requerimiento visual).

### Archivos de Configuración del Tema M3:
* [`core/theme/Color.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/core/theme/Color.kt): Definición de tokens tonales `darkColorScheme` (Primary `#D0BCFF`, Surface `#141318`, Error `#F2B8B5`, etc.).
* [`core/theme/Theme.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/core/theme/Theme.kt): Composable `IberoMuseosTheme` que inyecta `MaterialTheme(colorScheme, typography, content)`.
* [`core/theme/Type.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/core/theme/Type.kt): Escala tipográfica oficial M3 (`headlineSmall`, `titleMedium`, `bodyMedium`, etc.).
* [`core/theme/Spacing.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/core/theme/Spacing.kt): Tokens de espaciado estándar (`xxs` a `xxl`).

### Componentes M3 Consumidos en el Código:
* **Estructura y Navegación:** `Scaffold`, `TopAppBar`, `NavigationBar`, `NavigationBarItem`, `HorizontalDivider`.
* **Superficies y Contenedores:** `Card`, `CardDefaults`, `Surface`, `ElevatedCard`.
* **Botones e Interacción:** `Button`, `OutlinedButton`, `TextButton`, `IconButton`, `FilledIconButton`, `FilledTonalIconButton`.
* **Selectores y Filtros:** `RadioButton`, `Switch`, `FilterChip`, `AssistChip`.
* **Diálogos Modales:** `AlertDialog`, `Dialog`.
* **Feedback y Badges:** `BadgedBox`, `Badge`, `CircularProgressIndicator`, `SnackbarHost`, `SnackbarHostState`.

---

## 6. Otras Bibliotecas Clave en el Proyecto

### 6.1. osmdroid (Mapas OpenStreetMap sin API Key)
* **Propósito:** Visualización de museos virtuales georreferenciados sin depender de Google Play Services ni tarjetas de crédito.
* **Archivos:**
  * [`MuseoApp.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/MuseoApp.kt): `Configuration.getInstance().userAgentValue = packageName`.
  * [`features/map/ui/MapScreen.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/map/ui/MapScreen.kt): Incrustación de `MapView`, `GeoPoint`, `Marker` y manejo de ciclo de vida (`onResume`, `onPause`).
  * [`features/map/viewmodel/MapViewModel.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/map/viewmodel/MapViewModel.kt): Carga de museos sintéticos y coordenadas.

### 6.2. Coil 3 (Carga Asíncrona de Imágenes)
* **Propósito:** Renderizado eficiente de fotografías con caché en memoria y disco.
* **Archivos:**
  * [`MuseoApp.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/MuseoApp.kt): `SingletonImageLoader.Factory` con transición `crossfade`.
  * [`AsyncImage`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/catalog/ui/components/CatalogItemCard.kt): Renderizado de imágenes de catálogo, paneles de Home y Podcast.

### 6.3. NotificationManager (Notificaciones Locales)
* **Propósito:** Simulación de notificaciones push para estados de pedidos y alerta de modo offline.
* **Archivos:**
  * [`core/notification/MuseoNotificationHelper.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/core/notification/MuseoNotificationHelper.kt): Creación de canales `orders_channel` y `offline_channel` y emisión con `NotificationCompat.Builder`.
  * [`features/shell/ui/MuseoShell.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/shell/ui/MuseoShell.kt): Disparo de notificaciones al perder la conexión o avanzar pedidos.

### 6.4. JUnit 4 (Testing Unitario Puro sin Emulador)
* **Propósito:** Validación algorítmica y de contratos en JVM (tiempo de ejecución < 3 segundos).
* **Suites de Pruebas:**
  * [`ShippingCalculatorTest.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/test/java/cl/duoc/iberomuseos/features/shipping/ShippingCalculatorTest.kt): Casos de prueba de flete `EC-SHIP-01` a `EC-SHIP-07`.
  * [`OrdersAndCheckoutTest.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/test/java/cl/duoc/iberomuseos/features/orders/OrdersAndCheckoutTest.kt): Mapeo de carrito a pedidos y auto-reconexión.
  * [`SettingsViewModelTest.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/test/java/cl/duoc/iberomuseos/features/settings/SettingsViewModelTest.kt): Edición de perfil, despacho y sistema de medidas.
  * [`PodcastLogicTest.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/test/java/cl/duoc/iberomuseos/features/podcast/PodcastLogicTest.kt): Integridad de episodios y paneles de Inicio.
  * [`CartSessionStoreTest.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/test/java/cl/duoc/iberomuseos/data/local/CartSessionStoreTest.kt): Deduplicación y topes de cantidad.

---

## 7. Hoja de Ruta de Evolución: Adopción Prevista de Hilt (Dependency Injection)

### 7.1. Diagnóstico Actual
Actualmente, el proyecto utiliza **Inyección Manual / Service Locator** orquestado centralmente en [`MuseoApp.kt`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/MuseoApp.kt) y en fábricas específicas. Esta arquitectura es deliberadamente simple, reduce tiempos de compilación y no introduce dependencias de frameworks externos en la lógica de dominio.

### 7.2. Plan de Migración Prevista hacia Hilt
Para escalar la aplicación a un nivel corporativo con decenas de módulos en paralelo, se prevé la adopción de **Hilt (Dagger)** bajo las siguientes condiciones arquitectónicas:

1. **Aislamiento Estricto en Capa Exterior:** Las anotaciones `@HiltAndroidApp`, `@AndroidEntryPoint`, `@HiltViewModel` y `@Module` se restringirán **exclusivamente** a la capa de presentación y configuración (`shell/`, `ui/`, `di/`).
2. **Cero Hilt en Capa de Dominio y Datos Puros:** Las clases de lógica de negocio ([`ShippingCalculator`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/features/shipping/domain/ShippingCalculator.kt), validadores, modelos de dominio e interfaces de repositorios) deben permanecer **100% libres de anotaciones de Hilt** mediante inyección por constructor estándar (`constructor(repo: CatalogRepository)`).

> [!IMPORTANT]
> **Preservación de Legibilidad y Portabilidad hacia iOS:**  
> Si las anotaciones propietarias de Hilt (`@Inject`, `@ApplicationContext`, `@SingletonComponent`) se filtraran en los contratos de datos o algoritmos, se destruiría la legibilidad y se entorpecería gravemente la traducción a Swift (iOS) o TypeScript (Angular / React Native).  
> Al mantener la inyección por constructor limpia en el dominio, el patrón se traduce de forma idéntica y natural a los servicios `@Injectable()` de Angular o a la inyección por protocolos en Swift.
