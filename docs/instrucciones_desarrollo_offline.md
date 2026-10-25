<!-- @pca:start
@id(docs.instrucciones_desarrollo_offline)
@kind(doc)
@relates(docs.convenciones)
@relates(docs.reglas_backend)
@relates(docs.backend_local_offline)
@relates(docs.estado_proyecto)
@desc(Instrucciones tecnicas y paso a paso para completar el desarrollo funcional de la app en modo offline)
@pca:end -->
# Instrucciones de Desarrollo: Finalización de Funcionalidades en Modo Offline

> **Guía Técnica de Ejecución (Fase F3 → F4)**  
> **Proyecto:** Museo de los Museos (`cl.duoc.iberomuseos`)  
> **Objetivo:** Dejar la aplicación 100% operativa en un smartphone Android en **Modo Avión** (sin conexión Wi-Fi ni datos móviles), cumpliendo todos los criterios de evaluación del caso Duoc UC y el reparto de trabajo de Anais y Matías.

---

## 1. Criterio de Éxito para la Demo Offline (Modo Avión)

La aplicación debe instalarse mediante APK (`app-debug.apk`) en un celular físico o emulador. Al activar el **Modo Avión**, el evaluador debe ser capaz de:

1. **Arranque Inmediato:** Abrir la app desde el Splash y entrar al Inicio sin pantallas blancas ni caídas por falta de internet.
2. **Navegación de Catálogo:** Filtrar y buscar cursos, libros y materiales cargados desde la base de datos local SQLite (Room).
3. **Persistencia de Favoritos:** Marcar ítems con corazón y comprobar que sobreviven al reinicio de la app.
4. **Carrito Mixto Reactivo:** Agregar cursos y productos físicos, modificar cantidades con el stepper y verificar que los cursos no computen peso de flete ($0.0\text{ kg}$).
5. **Cotizador Algorítmico Determinista:** Seleccionar couriers (Starken, Chilexpress, DHL) con tarifas calculadas localmente por `ShippingCalculator` en milisegundos.
6. **Confirmación y Creación de Pedido:** Completar el checkout generando un número de orden (`#SOL-XXXXX`) en Room, vaciando el carrito y emitiendo una notificación local push simulada con `NotificationManager`.
7. **Trazabilidad en "Mis Pedidos":** Ver la orden confirmada en la pestaña Pedidos con su desglose y estado inicial `Pendiente`.
8. **Exploración Cartográfica:** Ver el mapa `osmdroid` con marcadores georreferenciados de museos iberoamericanos y abrir sus fichas técnicas.
9. **Escáner EAN-13 Simulado:** Simular la lectura de un código de barras y abrir automáticamente la ficha de producto resuelta en Room.
10. **Pruebas Unitarias en Verde:** Ejecutar `./gradlew testDebugUnitTest` y comprobar que todos los tests de reglas algorítmicas pasan al 100%.

---

## 2. Diagnóstico del Estado Actual del Código

### Componentes ya Construidos y Operativos
- **Sistema de Diseño y Tema:** Paleta oficial dark-only (`Color.kt`, `Theme.kt`, `Type.kt`, `Spacing.kt`).
- **Navegación Base:** `MuseoShell.kt` y `MuseoShellNavHost.kt` con las 5 pestañas de la barra inferior.
- **Base de Datos Local Room:** `MuseoDatabase.kt`, `Entities.kt`, `MuseoDaos.kt` (`CatalogLocalDao`, `CartLocalDao`, `OrderLocalDao`, `FavoriteLocalDao`), y `OfflineFirstSyncManager.kt`.
- **Lógica Algorítmica de Envíos:** `ShippingCalculatorService.kt` y modelos de dominio en Kotlin puro.
- **Datos Sintéticos Semilla:** Archivos JSON empaquetados en `assets/data/` (`catalog.json`, `virtual_museums.json`).

### Brechas y Puntos Críticos a Resolver
1. **Error de Compilación en Checkout:** `CheckoutRoute.kt` presenta referencias desactualizadas a propiedades de ítems (`subtotal` en vez de `unitPrice * quantity`) y sobrecarga de tipos en `sumOf`.
2. **Conexión UI $\leftrightarrow$ Room en Carrito:** Asegurar que `CartRoute` observe directamente `CartSessionStore.itemsFlow` conectado a `MuseoDatabase.getInstance().cartDao()`.
3. **Persistencia Transaccional de Pedidos:** Al pulsar "Pagar" en `CheckoutScreen`, se debe insertar la entidad `OrderEntity` en `cached_orders` de Room, vaciar la tabla `cart_items` y gatillar `MuseoNotificationHelper`.
4. **Inicialización Segura de osmdroid Offline:** En `MuseoApp.kt`, asegurar que el User-Agent y caché de tiles de OpenStreetMap se inicialicen sin depender de red para evitar crashes al abrir el mapa.

---

## 3. Plan de Trabajo Paso a Paso (Micro-Tareas Guiadas)

### Paso 1: Corrección de Compilación en el Módulo de Checkout
- **Archivo afectado:** `features/checkout/ui/CheckoutRoute.kt`
- **Acción:**
  1. Corregir el cálculo de subtotal en la línea 46:
     ```kotlin
     // ANTES (erróneo): cartItems.sumOf { it.subtotal }
     // DESPUÉS:
     val liveSubtotal = remember(cartItems, itemsSubtotalClp) {
         if (cartItems.isNotEmpty()) cartItems.sumOf { (it.unitPrice * it.quantity).toInt() } else itemsSubtotalClp
     }
     ```
  2. Corregir el peso físico acumulado:
     ```kotlin
     val physicalWeightKg = remember(cartItems) {
         cartItems.filter { !it.isVirtual }.sumOf { it.weightKg * it.quantity.toDouble() }
     }
     ```
  3. Vincular `ShippingCalculatorService.quoteCouriers`:
     Asegurar que reciba `physicalWeightKg` y actualice `viewModel.setShippingQuote(...)`.
- **Verificación:** Ejecutar `./gradlew :app:compileDebugKotlin` en `IberoMuseos/` y comprobar que compile con cero errores.

---

### Paso 2: Integración Completa del Carrito con Persistencia Room
- **Archivos afectados:**
  - `features/cart/ui/CartRoute.kt`
  - `data/local/OfflineFirstSyncManager.kt` (`CartSessionStore`)
- **Acción:**
  1. Asegurar que al iniciar la aplicación (`MuseoApp.kt`), se ejecute:
     ```kotlin
     OfflineFirstSyncManager.init(applicationContext)
     ```
     Esto vincula `CartSessionStore` con `MuseoDatabase.getInstance(this).cartDao()`.
  2. En `CartRoute.kt`, conectar los eventos del usuario directamente al `CartSessionStore`:
     - Modificar cantidad: `CartSessionStore.setQuantity(itemId, newQty)`.
     - Eliminar línea: `CartSessionStore.remove(itemId)`.
     - Vaciar carrito: `CartSessionStore.clear()`.
  3. Verificar el banner Capa 8: Si `physicalWeightKg == 0.0` y hay cursos, mostrar el banner informativo de despacho exento.
- **Verificación:** Agregar 2 productos, forzar detención de la app en Android Studio, volver a abrirla y verificar que el carrito conserve exactamente los 2 productos.

---

### Paso 3: Persistencia de Favoritos en Room (Wishlist Offline)
- **Archivos afectados:**
  - `features/catalog/data/local/FavoriteDao.kt`
  - `features/catalog/viewmodel/ItemDetailViewModel.kt`
  - `features/catalog/ui/CatalogRoute.kt`
- **Acción:**
  1. Conectar `FavoriteDao` a la base de datos `MuseoDatabase`.
  2. En `ItemDetailViewModel`, inyectar o acceder a `FavoriteDao`:
     ```kotlin
     fun onToggleFavorite(itemId: String) {
         viewModelScope.launch {
             if (isFavorite.value) {
                 favoriteDao.delete(itemId)
             } else {
                 favoriteDao.insert(FavoriteEntity(itemId = itemId, addedAtEpochMs = System.currentTimeMillis()))
             }
         }
     }
     ```
  3. En `CatalogRoute`, reflejar el estado del corazón reactivamente desde `favoriteDao.observeFavoriteIds()`.
- **Verificación:** Marcar un curso como favorito, apagar la pantalla / reiniciar la app y constatar que el ícono permanece activo en rojo/dorado.

---

### Paso 4: Confirmación de Pedidos, Persistencia y Notificaciones
- **Archivos afectados:**
  - `features/checkout/viewmodel/CheckoutViewModel.kt`
  - `features/orders/viewmodel/OrdersViewModel.kt`
  - `core/notification/MuseoNotificationHelper.kt`
- **Acción:**
  1. En `CheckoutViewModel.confirmPayment()`:
     - Generar código de solicitud: `val code = "SOL-${Random.nextInt(10000, 99999)}"`.
     - Crear la entidad para Room:
       ```kotlin
       val newOrder = OrderEntity(
           id = UUID.randomUUID().toString(),
           code = code,
           dateLabel = "Hoy (${SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date())})",
           statusName = "PENDIENTE",
           courierLabel = currentCourierName,
           subtotalClp = subtotal,
           shippingClp = shippingCost,
           totalClp = total
       )
       ```
     - Guardar en Room: `orderLocalDao.upsertAll(listOf(newOrder))`.
     - Vaciar el carrito en Room: `CartSessionStore.clear()`.
     - Emitir la notificación local:
       ```kotlin
       MuseoNotificationHelper.showNotification(
           context = context,
           title = "¡Solicitud Confirmada!",
           message = "Tu pedido $code ha sido ingresado correctamente."
       )
       ```
  2. En `OrdersViewModel`:
     - Observar reactivamente `orderLocalDao.observeOrders()` mediante `Flow` para que la pantalla "Mis Pedidos" se actualice automáticamente en cuanto el checkout finalice.
- **Verificación:** Completar el checkout y comprobar que:
  a) El carrito quede en 0.
  b) Aparezca la notificación local en la barra de Android.
  c) La nueva orden figure en la pestaña "Pedidos".

---

### Paso 5: Inicialización Segura del Mapa osmdroid Offline
- **Archivos afectados:**
  - `features/map/ui/MapScreen.kt`
  - `features/map/viewmodel/MapViewModel.kt`
  - `MuseoApp.kt`
- **Acción:**
  1. En `MuseoApp.onCreate()`:
     ```kotlin
     Configuration.getInstance().userAgentValue = packageName
     Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this))
     ```
  2. En `MapViewModel`:
     - Asegurar que la lista de museos provenga de `MapSampleData.museums` o de `assets/data/virtual_museums.json`.
     - Nunca bloquear la corrutina esperando llamadas de red remotas.
  3. En `MapScreen`:
     - Configurar `mapView.setMultiTouchControls(true)`.
     - Agregar marcadores `Marker(mapView)` con título, país y listener que actualice el estado `selectedMuseum` para desplegar la ficha inferior.
- **Verificación:** Navegar a la pestaña "Mapa" con el celular en Modo Avión. El mapa debe cargar sus marcadores sin fallar y permitir tocar un museo para abrir su detalle.

---

### Paso 6: Escáner EAN-13 Simulado y Resolución Local
- **Archivos afectados:**
  - `features/scanner/ui/BarcodeScannerDialog.kt`
  - `features/shell/ui/MuseoShellNavHost.kt`
- **Acción:**
  1. En el diálogo del escáner, definir botones de prueba con códigos reales del catálogo sintético:
     - `7800000002012` $\rightarrow$ Caja de Conservación pH Neutro (`mat-01`).
     - `7800000001015` $\rightarrow$ Diplomado en Conservación (`crs-01`).
  2. Al presionar "Simular lectura":
     - Buscar el ítem en `CatalogSampleData.findProductByEan(code)` o consulta DAO `catalogDao.findByEan(code)`.
     - Si existe, cerrar el modal y navegar a: `item_detail/{itemId}`.
     - Si no existe, mostrar un aviso: *"Código no reconocido en el catálogo local"*.
- **Verificación:** Abrir el escáner desde la TopBar, presionar el botón de prueba y comprobar que se abre la ficha del producto correspondiente.

---

### Paso 7: Suite de Pruebas Unitarias JUnit (Reglas de Negocio)
- **Archivos afectados:**
  - `features/shipping/data/ShippingCalculatorTest.kt` (o `app/src/test/java/...`)
- **Acción:**
  1. Crear la batería de pruebas en JUnit puro (sin emulador):
     - `debeCalcularFleteStarkenCorrectamente()` ($3.500 + peso \times 200$).
     - `debeRechazarStarkenSiSupera30Kg()` (retorna `PesoExcedido`).
     - `debeEximirDeFleteSiCarritoSoloTieneCursos()` (peso 0 kg $\rightarrow$ costo $0).
     - `debeRechazarDestinoInternacionalParaChilexpress()` (retorna `SinCobertura`).
     - `debeLanzarExcepcionSiPesoEsMenorOIgualACero()`.
- **Verificación:** Ejecutar en terminal:
  ```bash
  cd IberoMuseos && ./gradlew testDebugUnitTest
  ```
  El resultado debe ser `BUILD SUCCESSFUL` con 100% de tests aprobados.

---

### Paso 8: Generación y Validación del APK Final
- **Acción:**
  1. Ejecutar el ensamblado de la variante de depuración:
     ```bash
     cd IberoMuseos && ./gradlew assembleDebug
     ```
  2. Localizar el artefacto generado en:
     `IberoMuseos/app/build/outputs/apk/debug/app-debug.apk`
  3. Instalar en dispositivo real:
     ```bash
     adb install -r IberoMuseos/app/build/outputs/apk/debug/app-debug.apk
     ```
  4. Poner el dispositivo en **Modo Avión** y realizar la prueba de humo completa de los 5 casos de uso principales.

---

## 4. Reparto de Responsabilidades para la Entrega

| Integrante | Tareas a Cargo | Entregable Técnico |
| :--- | :--- | :--- |
| **Anais** | - Catálogo con Room y filtros.<br>- Carrito persistente con steppers.<br>- Creación de solicitud en SQLite.<br>- Notificaciones locales de cambio de estado. | - `CatalogLocalDao` y `CartSessionStore`.<br>- Pantallas `CartScreen` y `OrdersScreen`.<br>- `MuseoNotificationHelper`. |
| **Matías** | - Mapa interactivo con `osmdroid` y marcadores.<br>- Motor algorítmico puro `ShippingCalculator`.<br>- Batería de pruebas JUnit (7 casos borde).<br>- Escáner EAN-13 simulado y panel DEBUG. | - `ShippingCalculatorService` + tests JUnit.<br>- `MapScreen` con ficha de detalle.<br>- `BarcodeScannerDialog`. |
| **Ambos** | - Shell de navegación y tema Material 3.<br>- Punto de integración Carrito $\leftrightarrow$ Cotizador.<br>- Ensayos de defensa y generación del APK final. | - `app-debug.apk` funcional en Modo Avión.<br>- Documentación técnica y repositorio limpio. |

---

## 5. Checklist de Verificación Final (Definition of Done)

- [ ] La app compila sin advertencias críticas (`compileDebugKotlin`).
- [ ] Todas las pruebas unitarias pasan en la JVM local (`testDebugUnitTest`).
- [ ] En Modo Avión, el catálogo muestra productos desde Room SQLite.
- [ ] Los cursos digitales están exentos de costo de envío ($0 CLP).
- [ ] Los pedidos confirmados se guardan localmente y aparecen en "Mis Pedidos".
- [ ] Se emite notificación local al registrar una orden.
- [ ] El mapa `osmdroid` muestra marcadores de museos sin conexión.
- [ ] El escáner simulado resuelve códigos EAN-13 hacia la ficha técnica.
- [ ] No existen claves sensibles ni credenciales quemadas en el código fuente.
- [ ] Todos los datos mostrados son estrictamente sintéticos (Leyes 21.719 y 19.628).
