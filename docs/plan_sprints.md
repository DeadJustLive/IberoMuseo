<!-- @pca:start
@id(docs.plan_sprints)
@kind(doc)
@relates(docs.estado_proyecto)
@relates(docs.backlog_requisitos)
@relates(docs.convenciones)
@relates(docs.reglas_backend)
@relates(docs.reglas_ui)
@desc(Plan maestro de sprints y tablero de tickets atómicos para el desarrollo del MVP)
@pca:end -->
# Plan Maestro de Sprints — Museo de los Museos

> **Documento de Fase F2 — Plan de Sprints (PCA)**  
> **Objetivo:** Dividir las 17 Historias de Usuario de [docs/backlog_requisitos.md](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/backlog_requisitos.md) en tickets atómicos y manejables, diseñados para ser ejecutados en micro-tareas por roles de IA especializados sin saturar la ventana de contexto y garantizando el control mental del alumno.

---

## 1. Visión General y Cronograma de Sprints (7 Días)

| Sprint | Nombre | Objetivo Central | Días | Responsable Principal |
| :--- | :--- | :--- | :--- | :--- |
| **Sprint 1** | Base & Shell Común | Arquitectura transversal, Tema M3, Shell de Navegación, Errores y Datos Sintéticos | Día 1 | Compartido (Anais & Matías) |
| **Sprint 2** | Exploración & Catálogo | Mapa osmdroid (Matías) y Catálogo con Búsqueda/Filtros y Favoritos (Anais) | Días 2-3 | Anais / Matías |
| **Sprint 3** | Motor Courier & Carrito | `ShippingCalculator` puro con JUnit (Matías) y Carrito Mixto en Room (Anais) | Días 3-4 | Anais / Matías |
| **Sprint 4** | Integración & Cierre | Integración Carrito-Courier, Solicitudes, Notificaciones, Panel Debug y APK | Días 5-7 | Compartido |

---

## 2. Definición de Tickets por Sprint

### 🚀 Sprint 1: Base, Shell Transversal y Datos Sintéticos

#### `T01` — Configuración del Proyecto Base y Módulos de Paquetes
- **Rol de IA:** Arquitecto de Plataforma Android
- **Responsable:** Compartido
- **Rama:** `feature/T01-project-base-setup`
- **Alcance:**
  - Configurar dependencias en Gradle: Jetpack Compose (BOM), Material 3, Navigation Compose, Room, Retrofit, Gson/Moshi, osmdroid, JUnit.
  - Inicializar y estructurar el árbol de paquetes en el directorio `IberoMuseos/` bajo el paquete `cl.duoc.iberomuseos` (`core/`, `features/`, `data/`).
- **Convenciones:** [`CONV-EST-01`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/convenciones.md), [`CONV-EST-02`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/convenciones.md).
- **Definition of Done:** Proyecto compila en `IberoMuseos/` con el nombre de app `IberoMuseos`; estructura de paquetes verificada.

#### `T02` — Sistema de Diseño, Tema Material 3 (Dark-Only) y Accesibilidad
- **Rol de IA:** Diseñador UI / Especialista en Compose
- **Responsable:** Compartido
- **Rama:** `feature/T02-theme-material3`
- **Alcance:**
  - Definir la paleta institucional **real** de `mockups/design.md` en `core/theme/Color.kt`: New Cork `#B89C6B` (primary/CTA), Folkstone Grey `#5F677A` (secondary/onSurfaceVariant), Haunted Dreams `#323754` (surface), Nightwalker `#161A37` (background), River Styx `#141625` (`onPrimary` para accesibilidad). Exponer un `darkColorScheme`.
  - Configurar `core/theme/Type.kt` con tipografías **offline** (`res/font/`): Playfair Display (títulos) e Inter (cuerpo/UI).
  - Implementar `core/theme/Spacing.kt` (grid 4dp) expuesto vía `CompositionLocal` (`LocalSpacing`) y `core/theme/Theme.kt` que orquesta color + typography + shapes + spacing.
  - Corregir el tema XML base a uno **oscuro** (`windowBackground` = Nightwalker) para evitar destello blanco, coherente con dark-only.
  - Agregar `debugImplementation(ui-tooling)` para que los `@Preview` rendericen.
  - **Tema dark-only para toda la app:** la paleta de marca no contempla modo claro. Los colores de `mockups/_tokens.css` son **placeholder** de estructura; la identidad real es `design.md`.
- **Convenciones:** [`CONV-UI-04`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/convenciones.md), `CMP-THM-01`.
- **Definition of Done:** Composables de prueba muestran tipografía y colores oficiales mediante `MaterialTheme`; sin HEX hardcodeados fuera de `Color.kt`; `LocalSpacing` accesible desde cualquier Composable.

#### `T03` — Shell de Navegación y Bottom Navigation Bar
- **Rol de IA:** Arquitecto de Navegación
- **Responsable:** Compartido
- **Rama:** `feature/T03-navigation-shell`
- **Alcance:**
  - Crear el composable del Shell (p. ej. `features/shell/ui/MuseoShell.kt`) con `Scaffold` central y `BottomNavigationBar` — **no** confundir con `MuseoApp.kt`, que es la clase `Application` creada en `T01`.
  - Definir los 5 destinos principales con íconos accesibles: Inicio, Catálogo, Mapa, Envíos y Solicitudes (Inicio como `startDestination`).
  - Configurar `NavHost` conectando pantallas base vacías (placeholders).
  - Incluir una ruta secundaria a Ajustes (`SettingsScreen`), accesible por **ícono de engranaje en el `TopAppBar`** (no ocupa tab).
- **Historias de Usuario:** `US-16`.
- **Definition of Done:** Navegación fluida entre las 5 pestañas; backstack gestionado correctamente.

#### `T-SPLASH-01` — Pantalla de Bienvenida (Splash)
- **Rol de IA:** Desarrollador UI Jetpack Compose
- **Responsable:** Compartido
- **Rama:** `feature/T-SPLASH-01-splash`
- **Alcance:**
  - Traducir `mockups/splash/splash_screen.html` a `features/splash/ui/SplashScreen.kt` (Route + Screen stateless) y `SplashUiState.kt` (`Loading` / `Ready`).
  - Estado `Loading`: spinner + barra de progreso + mensaje dinámico de inicialización.
  - Estado `Ready`: botón "Ingresar a la aplicación" que navega al Shell (más transición automática a los 4 s como fallback; ver *Comportamiento*).
  - Consumir `res/font` y el tema dark-only de `T02`. Imagen de fondo (`Fondo.jpg`) y logo (`Logo.png`) de `mockups/splash/`.
- **Historias de Usuario:** (nueva; sin US previa).
- **Convenciones:** [`CONV-UI-02`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/convenciones.md), `CMP-MOD-01`, `CMP-NAM-01`.
- **Comportamiento (✅ definido):** botón "Ingresar a la aplicación" + **auto-avance temporizado** como fallback si el usuario no interactúa.
- **Definition of Done:** Splash renderiza ambos estados, aplica el tema y navega al Shell sin bloquear la app.

#### `T-SETTINGS-01` — Pantalla de Configuración y Perfil
- **Rol de IA:** Desarrollador UI Jetpack Compose
- **Responsable:** Anais
- **Rama:** `feature/T-SETTINGS-01-settings`
- **Alcance:**
  - Traducir `mockups/settings/settings_screen.html` a `features/settings/ui/SettingsScreen.kt` (Route + Screen stateless) y `SettingsUiState.kt`.
  - Secciones: Perfil, Gestión de Cuenta, Preferencias (switches), Herramientas de Evaluación / Panel Debug (US-17), Información legal y "Restablecer datos locales".
  - Todos los datos son **sintéticos** (Leyes 21.719 / 19.628).
- **Historias de Usuario:** `US-17` (acceso al panel de simulaciones).
- **Convenciones:** [`CONV-UI-02`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/convenciones.md), `CMP-MOD-01`.
- **Acceso (✅ definido):** ícono de engranaje en el `TopAppBar` del Shell (ruta secundaria, no ocupa tab).
- **Comportamiento (✅ definido):** `SettingsUiState` es una `data class` única (excepción justificada a `CONV-UI-02`); el switch de notificaciones funciona en memoria (sin persistencia hasta T18/T14); "Mis Solicitudes" y "Mis Favoritos" navegan a sus pestañas; "Restablecer datos locales" pide confirmación; la sección de debug solo se renderiza con `BuildConfig.DEBUG = true` y su botón delega en T19.
- **Definition of Done:** La UI renderiza todas las secciones; las acciones de debug/reset invocan sus callbacks.

#### `T-UI-01` — Pantalla de Inicio (Hub Visual de Paneles)
- **Rol de IA:** Desarrollador UI Jetpack Compose
- **Responsable:** Matías
- **Rama:** `feature/T-UI-01-home-hub`
- **Alcance:**
  - Traducir `mockups/home/home_screen.html` (aprobado) a `features/home/ui/HomeScreen.kt` (Route + Screen stateless) y `HomeUiState.kt` (Loading/Success/Empty/Error).
  - Extraer sub-composables reutilizables: `ArtPanel`, `ActiveOrderCard`, `FeaturedCourseCard`.
  - Consumir el tema global `IberoMuseosTheme` (dark-only, `T02`); **no** definir un esquema local (toda la app comparte la misma identidad).
  - Cargar las imágenes de obra con Coil (placeholder + error fallback + caché en disco para degradación offline). Requiere añadir `coil-network-okhttp` (Coil 3) para resolver URLs remotas.
- **Historias de Usuario:** `US-18`.
- **Convenciones:** [`CONV-UI-02`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/convenciones.md), `CMP-MOD-01`, `CMP-ACC-01`, `CMP-NAM-01`.
- **Definition of Done:** El Home renderiza los 4 paneles y navega a cada destino; sin solicitud activa muestra la card de destacado; sin conexión no crashea y usa el color de fallback de imagen.

#### `T04` — Módulo de Resiliencia, Errores y Excepciones Globales
- **Rol de IA:** Ingeniero de Resiliencia y Seguridad
- **Responsable:** Compartido
- **Rama:** `feature/T04-error-handling-core`
- **Alcance:**
  - Implementar `core/error/AppError.kt` con la jerarquía sellada (Database, Domain, Unknown).
  - Implementar `core/network/error/NetworkError.kt` y la función `safeApiCall.kt`.
  - Implementar `BaseViewModel.kt` con `CoroutineExceptionHandler` para captura global de fallos en corrutinas.
  - Instalar `GlobalCrashHandler.kt` en la clase Application.
- **Convenciones:** [`CONV-ERR-01`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/convenciones.md), [`CONV-ERR-02`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/convenciones.md), `KOT-ERR-02`.
- **Definition of Done:** Simular una excepción controlada demostrando que la app no crashea y transiciona a estado `Error`.

#### `T05` — Archivos de Datos Sintéticos y Cumplimiento Normativo
- **Rol de IA:** Ingeniero de Datos
- **Responsable:** Compartido
- **Rama:** `feature/T05-synthetic-data-assets`
- **Alcance:**
  - Crear `assets/data/catalog_data.json` (cursos y productos de conservación/merchandising con precios y pesos en kg).
  - Crear `assets/data/virtual_museums.json` (matriz de coordenadas, nombres y países de museos iberoamericanos).
  - Crear `assets/data/courier_rules.json` (tarifas base, costos por kg y límites de Starken, Chilexpress y DHL).
- **Convenciones:** [`CONV-SEG-01`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/convenciones.md), RNF-03 (Leyes 21.719 y 19.628).
- **Definition of Done:** Archivos JSON validados sintácticamente y accesibles desde el contexto de la aplicación.

---

### 🗺️ Sprint 2: Exploración Cartográfica & Catálogo Unificado

#### `T06` — Mapa de Museos Virtuales con osmdroid
- **Rol de IA:** Especialista en Georreferenciación & Mapas Móviles
- **Responsable:** Matías
- **Rama:** `feature/T06-osmdroid-map-view`
- **Alcance:**
  - Integrar vista de mapa con `osmdroid` en `features/map/ui/MapScreen.kt`.
  - Crear repositorio `MuseumRepository` para parsear `virtual_museums.json`.
  - Dibujar marcadores personalizados en las coordenadas de cada museo iberoamericano.
  - Centrar cámara y gestionar permisos de ciclo de vida del mapa (pause/resume).
- **Historias de Usuario:** `US-09`.
- **Definition of Done:** El mapa carga fluidamente y renderiza todos los marcadores georreferenciados.

#### `T07` — Ficha de Museo y Acción de Compartir
- **Rol de IA:** Desarrollador UI Android
- **Responsable:** Matías
- **Rama:** `feature/T07-museum-detail-share`
- **Alcance:**
  - Implementar modal/bottom sheet con la ficha del museo al tocar un marcador (nombre, país, tipología, enlace web del proyecto).
  - Añadir botón de acción "Compartir museo" mediante `Intent.ACTION_SEND` nativo de Android.
- **Historias de Usuario:** `US-10`.
- **Definition of Done:** Al tocar un marcador se despliega la ficha con sus datos y el botón de compartir abre el selector del sistema.

#### `T08` — Catálogo: Repositorio, Retrofit y Persistencia en Room
- **Rol de IA:** Desarrollador Backend Local & Red
- **Responsable:** Anais
- **Rama:** `feature/T08-catalog-data-layer`
- **Alcance:**
  - Crear modelos `Product`, `Course` y entidades Room correspondientes.
  - Implementar `CatalogApiService` (Retrofit) y `CatalogRepository` aplicando el patrón Offline-First (Room como SSOT con fallback ante desconexión).
  - Implementar sincronización inteligente (`KOT-DAT-02`): consultar versión/timestamp y actualizar Room únicamente si hay cambios, evitando descargas redundantes de red.
- **Historias de Usuario:** `US-01`.
- **Definition of Done:** Repositorio expone `Flow` con los ítems y soporta carga desde red y lectura offline desde Room con sincronización eficiente.

#### `T09` — Catálogo UI: Búsqueda, Pestañas y Modal de Filtro Ergonómico
- **Rol de IA:** Desarrollador UI Jetpack Compose
- **Responsable:** Anais
- **Rama:** `feature/T09-catalog-ui-search-filters`
- **Alcance:**
  - Implementar `CatalogScreen.kt` con barra de búsqueda reactiva por texto.
  - Pestañas de categoría (Cursos, Productos, Publicaciones).
  - Modal a pantalla completa `FilterFullScreenDialog` (`CMP-PAT-01`) con opciones scrolleables y footer fijo con botones [Limpiar todos] y [Aplicar filtros].
  - Manejo de los 4 estados: Loading, Success, Empty y Error (`CONV-UI-02`).
- **Historias de Usuario:** `US-01`, `US-02`.
- **Definition of Done:** Filtros y búsqueda filtran en tiempo real; el modal de filtro tiene footer persistente y reseteo funcional.

#### `T10` — Ficha de Detalle y Gestión de Favoritos (Wishlist)
- **Rol de IA:** Desarrollador Android Fullstack
- **Responsable:** Anais
- **Rama:** `feature/T10-detail-and-favorites`
- **Alcance:**
  - Implementar `DetailScreen.kt` con información completa del ítem (precio, peso, temario/ficha técnica) y botón de "Agregar al Carrito".
  - Crear entidad `FavoriteEntity` y DAO en Room.
  - Añadir ícono de corazón para marcar/desmarcar favoritos en catálogo y detalle.
  - Implementar pantalla dedicada "Mis Favoritos" para gestionar ítems guardados.
- **Historias de Usuario:** `US-03`, `US-04`.
- **Definition of Done:** Los favoritos persisten localmente en Room y pueden consultarse y eliminarse desde "Mis Favoritos" sin conexión.

---

### 📦 Sprint 3: Motor Algorítmico Courier & Carrito de Compras

#### `T11` — `ShippingCalculator`: Motor Algorítmico Puro en Kotlin
- **Rol de IA:** Ingeniero de Lógica de Negocio / Dominio
- **Responsable:** Matías
- **Rama:** `feature/T11-shipping-calculator-engine`
- **Alcance:**
  - Crear clase pura `ShippingCalculator.kt` en `features/shipping/domain/` (**sin dependencias de `android.*`**).
  - Implementar lógica de tarifas oficiales:
    - **Starken:** Base $3.500 + $200/kg · Máx. 30 kg · Solo Chile.
    - **Chilexpress:** Base $4.200 + $350/kg · Máx. 15 kg · Solo Chile.
    - **DHL Express:** Base $12.000 + $800/kg · Máx. 50 kg · Iberoamérica.
  - Implementar la jerarquía sellada `ResultadoCotizacion`: `Exito`, `SinCobertura`, `PesoExcedido`, `ErrorCalculo`.
- **Convenciones:** `KOT-DOM-01`, `CONV-TIP-03`.
- **Definition of Done:** Interfaz `ShippingCalculator.calcular(pesoKg, destino, courier)` implementada y tipada estrictamente.

#### `T12` — Suite de Pruebas Unitarias JUnit para `ShippingCalculator`
- **Rol de IA:** Ingeniero de QA y Testing Unitario
- **Responsable:** Matías
- **Rama:** `feature/T12-shipping-calculator-tests`
- **Alcance:**
  - Crear `ShippingCalculatorTest.kt` en `app/src/test/`.
  - Cubrir todos los edge cases validados:
    - `EC-SHIP-01`: Cálculo exacto en rangos válidos.
    - `EC-SHIP-02`: Límite superior inclusivo de peso.
    - `EC-SHIP-03`: `PesoExcedido` con peso solicitado y peso máximo.
    - `EC-SHIP-04`: `SinCobertura` para destinos fuera del alcance del courier.
    - `EC-SHIP-05`: Peso cero o negativo rechaza con `IllegalArgumentException` o `ErrorCalculo`.
- **Historias de Usuario:** `US-11`, `US-12`, RNF-02.
- **Definition of Done:** 100% de los tests unitarios pasan en verde ejecutándose en la JVM en menos de 2 segundos.

#### `T13` — Pantalla del Cotizador Independiente y Compartir
- **Rol de IA:** Desarrollador UI Jetpack Compose
- **Responsable:** Matías
- **Rama:** `feature/T13-shipping-ui-screen`
- **Alcance:**
  - Implementar `ShippingScreen.kt` con selector de destino y campo numérico de peso en kg.
  - Renderizar lista comparativa con los 3 couriers:
    - Opciones válidas: tarjeta habilitada con desglose y plazo.
    - Opciones inválidas: tarjeta deshabilitada en gris con ícono ⚠️ y motivo explícito (`SinCobertura` o `PesoExcedido`).
  - Botón de acción "Compartir cotización" con `Intent.ACTION_SEND`.
- **Historias de Usuario:** `US-11`, `US-12`, `US-13`.
- **Definition of Done:** Cotización reactiva al cambiar peso o destino; couriers inviables se muestran deshabilitados con su motivo.

#### `T14` — Carrito de Compras Mixto con Room y Deduplicación
- **Rol de IA:** Desarrollador de Datos y Lógica de Negocio
- **Responsable:** Anais
- **Rama:** `feature/T14-cart-room-persistence`
- **Alcance:**
  - Crear `CartEntity` y `CartDao` con operaciones CRUD y retorno `Flow<List<CartEntity>>`.
  - Configurar restricción de unicidad compuesta sobre `(item_id, item_type)` en `CartEntity`: agregar un ítem existente ejecuta un incremento atómico de cantidad (`quantity += 1`) evitando duplicación de registros.
  - Implementar cálculo de subtotal de precios y acumulación de peso considerando **únicamente productos físicos** (los cursos computan `0.0 kg`).
- **Historias de Usuario:** `US-05`.
- **Definition of Done:** Los ítems agregados se guardan en SQLite; la deduplicación atómica incrementa cantidad sin duplicar filas y el cálculo de peso ignora cursos y suma solo ítems físicos.

#### `T15` — UI del Carrito, Mensaje Capa 8 y Componentes Defensivos
- **Rol de IA:** Desarrollador UI & Ergonomía
- **Responsable:** Anais
- **Rama:** `feature/T15-cart-ui-defensive-components`
- **Alcance:**
  - Implementar `CartScreen.kt` con lista de ítems, controles de cantidad y resumen de compra.
  - Incorporar banner explicativo anti-error (Capa 8): *"El cálculo de envío aplica únicamente a productos físicos. Los cursos son virtuales."*
  - Diálogo de confirmación antes de vaciar el carrito.
  - Snackbar con temporizador de deshacer (3 segundos) al eliminar un ítem.
- **Historias de Usuario:** `US-05`.
- **Definition of Done:** La interfaz es intuitiva y protege al usuario contra eliminaciones accidentales; aviso de Capa 8 visible.

---

### 🔗 Sprint 4: Integración del Flujo, Notificaciones, Debug y Cierre

#### `T16` — Punto de Integración Carrito ↔ Cotizador y Confirmación Idempotente
- **Rol de IA:** Integrador de Software
- **Responsable:** Compartido (Anais & Matías)
- **Rama:** `feature/T16-cart-shipping-integration`
- **Alcance:**
  - Conectar el checkout del carrito con `ShippingCalculator.calcular`: si hay productos físicos, exigir selección de courier antes de confirmar. Si solo hay cursos, omitir el paso.
  - Implementar validación de precios anti-tampering (`KOT-SEC-02`): recalcular y validar los subtotales unitarios contra el catálogo oficial autenticado.
  - Implementar clave de idempotencia UUID (`KOT-SEC-03`) en la confirmación de solicitudes para que reintentos de red o toques repetidos no generen órdenes duplicadas.
  - Proteger UI con debouncing y bloqueo ante primer toque (`CMP-EVT-01`).
  - Guardar la solicitud confirmada en Room (`OrderEntity`, `OrderDao`) con identificador único, fecha y estado inicial `PENDIENTE`.
- **Historias de Usuario:** `US-06`.
- **Definition of Done:** El carrito invoca al cotizador, valida precios unitarios con clave de idempotencia y genera una solicitud persistida en Room con su flete integrado.

#### `T17` — Pantalla "Mis Solicitudes" con Trazabilidad de Estados
- **Rol de IA:** Desarrollador UI Android
- **Responsable:** Anais
- **Rama:** `feature/T17-my-orders-screen`
- **Alcance:**
  - Implementar `OrdersScreen.kt` que lista las solicitudes del usuario.
  - Indicadores visuales de estado con badges de color: `Pendiente` (amarillo), `En proceso` (azul), `Completada` (verde).
  - Vista de detalle de solicitud con desglose de ítems, flete y fecha.
- **Historias de Usuario:** `US-07`.
- **Definition of Done:** Las solicitudes generadas aparecen inmediatamente con su estado y desglose correspondiente.

#### `T18` — Servicio de Notificaciones Locales (`NotificationManager`)
- **Rol de IA:** Especialista en Servicios del Sistema Android
- **Responsable:** Anais
- **Rama:** `feature/T18-local-notifications`
- **Alcance:**
  - Crear `NotificationHelper.kt` en `core/notification/`.
  - Crear canal de notificaciones para Android 8.0+ (`NotificationChannel`).
  - Emitir notificación en la barra de estado cuando una solicitud cambia de estado (`En proceso` o `Completada`).
  - Solicitar permiso `POST_NOTIFICATIONS` en Android 13+.
- **Historias de Usuario:** `US-08`.
- **Definition of Done:** Las transiciones de estado disparan notificaciones audibles y visibles en el sistema operativo.

#### `T19` — Panel Flotante de Depuración (Debug Mode para Demostraciones)
- **Rol de IA:** Desarrollador de Herramientas de Desarrollo / QA
- **Responsable:** Matías
- **Rama:** `feature/T19-debug-mode-panel`
- **Alcance:**
  - Crear botón flotante `[🐛 Debug]` condicionado a `BuildConfig.DEBUG = true`.
  - Desplegar modal con lista de simulaciones (`SIM-01`: Pendiente → En proceso, `SIM-02`: En proceso → Completada, `SIM-03`: Ciclo completo).
  - Al pulsar "Ejecutar seleccionadas", navegar automáticamente a `HomeScreen` y ejecutar las simulaciones en cola FIFO con retardo visible disparando las notificaciones locales.
  - Exponer además el acceso al mismo modal desde la pantalla de Ajustes (`T-SETTINGS-01`), reutilizando una única ruta/componente.
- **Historias de Usuario:** `US-17`.
- **Definition of Done:** El panel permite a evaluadores demostrar en vivo y sin intervención manual el cambio de estados y notificaciones.

#### `T20` — Simulación de Escáner de Códigos de Barra e Indicador Offline
- **Rol de IA:** Desarrollador Android
- **Responsable:** Matías
- **Rama:** `feature/T20-scanner-and-offline-banner`
- **Alcance:**
  - Implementar botón de escáner simulado en catálogo/home que abre un diálogo y simula la lectura de un código de barra cargando el producto correspondiente.
  - Implementar `NetworkConnectivityObserver.kt` que muestra un banner persistente pero no intrusivo en el tope de la pantalla cuando el dispositivo no tiene internet ("Modo sin conexión — datos locales").
- **Historias de Usuario:** `US-14`, `US-15`.
- **Definition of Done:** Escáner simulado funcional y banner offline visible inmediatamente al desactivar la conexión Wi-Fi/móvil.

#### `T21` — Auditoría de Calidad, Generación de APK y Cierre de Entrega
- **Rol de IA:** Ingeniero de Release y Auditor de Normativa
- **Responsable:** Compartido (Anais & Matías)
- **Rama:** `feature/T21-release-qa-audit`
- **Alcance:**
  - Ejecutar todas las pruebas unitarias y verificar 100% de éxito.
  - Limpieza de código muerto, logs y cumplimiento y ajuste de `@limit` (holgura razonable, ≤ ~20 % sobre el tamaño real; ver KB-003).
  - Pulido de íconos de la barra inferior (Catálogo/Mapa/Envíos/Solicitudes): reemplazar las aproximaciones de `material-icons-core` por vectores fieles al mockup.
  - Generación de APK firmado para pruebas de laboratorio.
  - Verificación de ausencia de datos reales (Leyes 21.719 y 19.628).
  - Preparación del archivo ZIP final y documentación de defensa académica.
- **Definition of Done:** APK instalado y probado en dispositivo Android físico; documentación actualizada y proyecto listo para evaluación.

#### `T-TOOL-01` — Resiliencia de la Herramienta de Anotaciones (`selftest`, deriva y `check` automático)
- **Rol de IA:** Ingeniero de Herramientas (owner de `tools/`)
- **Responsable:** Compartido (Anais & Matías)
- **Rama:** `feature/T-TOOL-01-anotador-resiliencia`
- **Tipo:** refactor + test + chore · **Prioridad:** media
- **Contexto:** la auditoría `docs/auditoria_rendimiento.md` expuso que `pca_annotator.py` se
  valida con el mismo parser que puede fallar: el bug KB-004 perdió 100 de 167 aristas del grafo
  en silencio durante semanas. Fuente: §2 de `docs/auditoria_rendimiento.md` y opinión de la IA
  sobre `tools/`.
- **Convenciones aplicables:** `CONV-GEN-01`, `CONV-GEN-03`, `CONV-GEN-05`, `CONV-TIP-03`,
  `CONV-TIP-04`, `CONV-ERR-01`, `CONV-DOC-01`, `CONV-DOC-05`.
- **Alcance:**
  - **SÍ:** (1) comando `selftest` con fixtures dorados que cubran el parser, la inyección, el
    grafo y `impact` (regresión KB-004 incluida); (2) detección de deriva `annotate --check-drift`
    (config ↔ archivo, sin escribir); (3) `check --strict` con código de salida + hook de git
    versionado en `tools/hooks/`; (4) arreglos menores: `@limit` medido **sin** contar el bloque de
    anotación, preservación de fin de línea CRLF, mensaje claro de `impact` sin dependientes;
    (5) división del archivo por `@limit` (`pca_core.py` + `pca_annotator.py` + `pca_selftest.py`).
  - **NO:** cambiar la semántica de `match_any`, añadir subcomando inverso de `impact`, tocar
    código Kotlin de features, ni relajar `@limit` de terceros (`MapPreviews.kt` sigue siendo de T06).
- **Criterios de aceptación:**
  - [ ] `python tools/pca_annotator.py selftest` sale con código 0 y reporta los casos PASS.
  - [ ] El selftest cubre la regresión KB-004 (varias líneas `@relates` se acumulan).
  - [ ] `annotate --check-drift` detecta un bloque desactualizado sin modificar el archivo y sale con 1.
  - [ ] `check --strict` sale con 1 ante FK huérfana / ID duplicado / archivo sin anotar; el sobre-límite sigue siendo solo advertencia.
  - [ ] Hook `tools/hooks/pre-commit` versionado + instalación documentada en `tools/README.md`.
  - [ ] Ningún archivo de `tools/` supera su `@limit` y `check` queda limpio de FK huérfanas.
- **Archivos afectados (previstos):**
  | Archivo | @kind | @limit |
  | :--- | :--- | :--- |
  | `tools/pca_core.py` | service | ~360 |
  | `tools/pca_annotator.py` | service | ~300 |
  | `tools/pca_selftest.py` | test | ~320 |
  | `tools/hooks/pre-commit` | service | ~40 |
  | `tools/README.md`, `docs/sistema_anotaciones.md` | doc | — |
- **Casos límite:** sin `python3` en el hook (no debe bloquear el commit); archivo con bloque
  corrupto (marcadores desbalanceados); archivo sin bloque (deriva "faltante"); CRLF vs LF.
- **Definition of Done:** criterios cumplidos; `annotate && graph && check` limpios; README y
  diccionario actualizados (`CONV-DOC-05`); `docs/estado_proyecto.md` actualizado; cicatriz KB-004
  verificada por el selftest; commit propuesto (no ejecutado).

---

## 3. Matriz de Dependencias e Impacto

```mermaid
graph TD
    T01[T01: Setup Gradle & Carpetas] --> T02[T02: Tema M3]
    T01 --> T04[T04: Errores Transversales]
    T01 --> T05[T05: Assets JSON]
    T02 --> T03[T03: Shell Navegación]
    T03 --> TUI01[T-UI-01: Home Hub de Paneles]
    T02 --> TUI01
    T05 --> TUI01
    
    T05 --> T06[T06: Mapa osmdroid]
    T06 --> T07[T07: Ficha Museo & Compartir]
    
    T04 --> T08[T08: Catálogo Data & Room]
    T05 --> T08
    T08 --> T09[T09: Catálogo UI & Filtros]
    T09 --> T10[T10: Detalle & Favoritos]
    
    T05 --> T11[T11: ShippingCalculator Puro]
    T11 --> T12[T12: Tests JUnit Shipping]
    T11 --> T13[T13: Cotizador UI]
    
    T10 --> T14[T14: Carrito Room]
    T14 --> T15[T15: Carrito UI & Capa 8]
    
    T11 --> T16[T16: Integración Carrito-Courier]
    T15 --> T16
    T16 --> T17[T17: Mis Solicitudes UI]
    T17 --> T18[T18: Notificaciones Locales]
    
    T18 --> T19[T19: Panel Debug Simulaciones]
    T09 --> T20[T20: Escáner & Banner Offline]
    
    T19 --> T21[T21: QA, APK & Cierre]
    T20 --> T21
```
