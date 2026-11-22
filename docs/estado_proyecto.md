<!-- @pca:start
@id(docs.estado_proyecto)
@kind(doc)
@relates(docs.convenciones)
@desc(Tablero de control y memoria del proyecto Anti-Amnesia)
@pca:end -->
# Estado del Proyecto (Anti-Amnesia)

> **Instrucción para la IA:** Lee este archivo al iniciar **cada** sesión, antes de proponer cualquier cambio. Al cerrar la sesión, actualízalo. Este documento es la memoria del proyecto: si no está actualizado, el alumno pierde el contexto y aparece la **amnesia de contexto**.

**Última actualización:** 22 de noviembre de 2026

---

## 1. Fase actual del flujo

| Campo | Valor |
| :--- | :--- |
| **Fase actual** | F3 — Ejecución por tickets / F4 — Validación |
| **Siguiente fase** | F5 — Cierre / Extracción |
| **Estado** | Roles institucionales con validaciones dinámicas y descuentos automáticos (Carrito y Checkout), modal de bienvenida con beneficios, visor de escáner óptico ampliado con auto-detección y snackbar superior implementados y validados al 100% |

> Fases: F0 Setup → F1 Levantamiento → F2 Sprints → F3 Ejecución → F4 Validación → F5 Cierre. Ver `AGENTS.md`.

---

## 2. Stack Tecnológico

| Capa | Tecnología |
| :--- | :--- |
| Plataforma / Lenguaje | Android nativo (Kotlin) |
| Frontend / UI | Jetpack Compose (Material Design 3) |
| Arquitectura | MVVM (Model-View-ViewModel) por Features / Clean Architecture |
| Base de Datos Local | Room (SQLite) |
| Red / API | Retrofit + Gson/Moshi (API REST / JSON sintético) |
| Mapas | osmdroid (OpenStreetMap) |
| Notificaciones | NotificationManager (locales/simuladas) |
| Testing | JUnit (pruebas unitarias puras de lógica de negocio) |

---

## 3. Resumen del proyecto

**IberoMuseos** (aplicación oficial de la organización *Museo de los Museos*) es una solución integral diseñada para profesionales del sector cultural, estudiantes e instituciones museales. Su objetivo principal es resolver la fragmentación operativa centralizando en una única plataforma móvil la oferta académica (cursos y programas formativos) y comercial (merchandising, publicaciones y materiales de conservación). El código fuente del proyecto se construye en el directorio `IberoMuseos/` bajo el paquete canónico `cl.duoc.iberomuseos`.

Adicionalmente, incorpora un módulo de visualización interactiva para el **Mapa de Museos Virtuales de Iberoamérica** georreferenciado y un cotizador algorítmico independiente para estimar costos y plazos de envío (courier) antes de confirmar las solicitudes. Todo el sistema opera bajo un entorno de laboratorio con datos estrictamente sintéticos, en cumplimiento de las Leyes N.º 21.719 y N.º 19.628.

---

## 4. Sprints

| Sprint | Objetivo | Estado |
| :--- | :--- | :--- |
| Sprint 1 | Base, Shell Transversal, Errores y Datos Sintéticos | Hecho |
| Sprint 2 | Exploración Cartográfica (osmdroid) y Catálogo con Filtros y Favoritos | Hecho |
| Sprint 3 | Motor Algorítmico Courier (ShippingCalculator + JUnit) y Carrito Room | Hecho |
| Sprint 4 | Integración Carrito-Courier, Solicitudes, Notificaciones, Debug y Cierre | Hecho |

---

## 5. Tablero de Tickets

| ID | Título | Resp. | Sprint | Estado | Convenciones |
| :--- | :--- | :--- | :--- | :--- | :--- |
| T00 | Definición de Stack, Arquitectura y Reglas de Código Limpio | Ambos | F0 | Hecho | `CONV-EST-01`, `CONV-EST-02` |
| T01 | Configuración Base del Proyecto, Gradle y Paquetes | Ambos | Sprint 1 | Hecho | `CONV-EST-01`, `CONV-EST-02` |
| T02 | Sistema de Diseño, Tema Material 3 (dark-only) y Accesibilidad | Ambos | Sprint 1 | Hecho | `CONV-UI-04`, `CMP-THM-01` |
| T03 | Shell de Navegación y Bottom Navigation Bar (`US-16`) | Ambos | Sprint 1 | Hecho | `CONV-UI-01`, `CMP-MOD-01` |
| T-SPLASH-01 | Pantalla de Bienvenida (Splash) | Compartido | Sprint 1 | Hecho | `CONV-UI-02`, `CMP-MOD-01` |
| T-SETTINGS-01 | Pantalla de Configuración y Perfil (`US-17`) | Anais | Sprint 1 | Hecho | `CONV-UI-02`, `CMP-MOD-01` |
| T-SETTINGS-02 | Suite de Modales Funcionales en Ajustes: Perfil, Despacho, Sincronización Room, Medidas, Privacidad y Acerca de | Anais | Sprint 4 | Hecho | `CMP-MOD-01`, `CONV-UI-01`, `CONV-UI-02` |
| T-UI-01 | Pantalla de Inicio (Hub Visual de Paneles) (`US-18`) | Matías | Sprint 1 | Hecho | `CONV-UI-02`, `CMP-MOD-01` |
| T04 | Módulo de Resiliencia, Errores Globales y de Red (`KOT-ERR-02`) | Ambos | Sprint 1 | Hecho | `CONV-ERR-01`, `KOT-ERR-01` |
| T05 | Archivos de Datos Sintéticos JSON (Catálogo, Museos, Couriers) | Ambos | Sprint 1 | Hecho | `CONV-SEG-01`, `RNF-03` |
| T06 | Mapa de Museos Virtuales con osmdroid (`US-09`) | Matías | Sprint 2 | Hecho | `CONV-EST-01`, `CONV-ERR-02` |
| T06-01 | Mapa: Base de feature osmdroid (Route, UiState, ViewModel + SampleData) | Matías | Sprint 2 | Hecho | `CONV-UI-01/02/04`, `CONV-EST-01/02`, `CONV-TIP-01/03/04`, `KOT-MOD-01`, `KOT-DOM-01`, `CONV-DOC-01` |
| T06-02 | Mapa: Inicialización segura de osmdroid y marcadores offline en Modo Avión | Matías | Sprint 2 | Hecho | `CONV-ERR-02`, `CMP-MOD-01`, `CONV-EST-01` |
| T07 | Ficha de Detalle de Museo y Acción Compartir (`US-10`) | Matías | Sprint 2 | Hecho | `CONV-UI-01`, `CMP-NAM-02` |
| T08 | Catálogo: Repositorio, Retrofit y Persistencia Room (`US-01`) | Anais | Sprint 2 | Hecho | `KOT-DAT-01`, `CONV-ERR-01` |
| T09-01 | Catálogo: Base de feature (Route, UiState, ViewModel + SampleData) | Anais | Sprint 2 | Hecho | `CONV-GEN-01/03/04`, `CONV-NAM-01/02/06`, `CONV-EST-01/02`, `CONV-TIP-01/03/04`, `CONV-UI-01/02/04`, `CONV-DOC-01/05`, `KOT-MOD-01` |
| T09-02 | Catálogo UI: Búsqueda, Pestañas y Modal Filtro (`US-01`, `US-02`) | Anais | Sprint 2 | Hecho | `CMP-PAT-01`, `CONV-UI-02` |
| T09-03 | Catálogo: Cards + LazyColumn (`CatalogItemCard`) | Anais | Sprint 2 | Hecho | `CMP-MOD-01`, `CONV-UI-04`, `CONV-TIP-04` |
| T09-04 | Catálogo: Modal de Filtro Full-Screen con Footer Fijo (`FilterFullScreenDialog`) | Anais | Sprint 2 | Hecho | `CMP-PAT-01`, `CMP-MOD-01`, `CMP-NAM-02`, `CMP-ACC-01`, `CONV-UI-01`, `CONV-UI-04`, `CONV-TIP-04`, `CONV-DOC-01` |
| T09-05 | Catálogo: Integración de `CatalogRoute` en el Shell | Anais | Sprint 2 | Hecho | `CONV-EST-02`, `CONV-UI-01` |
| T10 | Detalle de Ítem y Gestión de Favoritos / Wishlist (`US-03`, `US-04`) | Anais | Sprint 2 | Hecho | `KOT-MOD-01`, `CONV-UI-02` |
| T10-01 | Catálogo: Detalle de Ítem (`UiState`, `ViewModel`, `Route`, `Screen` + Previews) | Anais | Sprint 2 | Hecho | `CONV-UI-01/02/04`, `CONV-EST-01/02`, `CONV-TIP-04`, `CMP-MOD-01`, `CMP-NAM-02`, `CMP-ACC-01`, `CMP-EVT-01`, `KOT-MOD-01`, `CONV-DOC-01` |
| T10-02 | Catálogo: Favoritos / Wishlist con Room SQLite persistente (`FavoriteLocalDao`) | Anais | Sprint 2 | Hecho | `KOT-DAT-01`, `KOT-SEC-03`, `CONV-UI-02` |
| T11 | ShippingCalculator: Motor Algorítmico Puro en Kotlin (`US-11`, `US-12`) | Matías | Sprint 3 | Hecho | `KOT-DOM-01`, `CONV-TIP-03` |
| T12 | Suite de Pruebas Unitarias JUnit para ShippingCalculator | Matías | Sprint 3 | Hecho | `RNF-02`, `CONV-GEN-04` |
| T12-01 | Suite JUnit ShippingCalculator (EC-SHIP-01..07) sin dependencias de Android | Matías | Sprint 3 | Hecho | `RNF-02`, `CONV-GEN-04`, `KOT-DOM-01` |
| T13 | Pantalla Cotizador Independiente y Compartir (`US-11`, `US-13`) | Matías | Sprint 3 | Hecho | `CONV-UI-02`, `CMP-MOD-01` |
| T14 | Carrito de Compras Mixto con Persistencia Room (`US-05`) | Anais | Sprint 3 | Hecho | `KOT-DAT-01`, `KOT-MOD-01` |
| T14-02 | Carrito: Room SQLite SSOT, límites de cantidad (cursos 1, físicos 20) y orden estable | Anais | Sprint 3 | Hecho | `KOT-DAT-01`, `KOT-SEC-03`, `CMP-EVT-01` |
| T15 | UI Carrito, Aviso Capa 8 y Componentes Defensivos (`US-05`) | Anais | Sprint 3 | Hecho | `CONV-UI-02`, `CONV-ERR-04` |
| T16 | Punto de Integración Carrito ↔ Cotizador y Confirmación (`US-06`) | Ambos | Sprint 4 | Hecho | `CONV-TIP-02`, `KOT-DAT-01` |
| T16-FIX-01 | Checkout: Fix de tipos, cálculo de peso físico y redirección segura con carrito vacío | Matías | Sprint 4 | Hecho | `CONV-TIP-03`, `CONV-ERR-01`, `KOT-DOM-01` |
| T16-FIX-02 | Checkout & Catálogo: Couriers en pila vertical responsiva y preservación de estado/pestaña al volver de detalle | Ambos | Sprint 4 | Hecho | `CMP-MOD-01`, `CONV-UI-01`, `CMP-ACC-01` |
| T16-02 | Checkout: Persistencia Room de Órdenes, vaciado atómico de carrito y notificación push local | Anais | Sprint 4 | Hecho | `CONV-ERR-01`, `KOT-SEC-03`, `KOT-DAT-01` |
| T17 | Pantalla "Mis Solicitudes" con Trazabilidad (`US-07`) | Anais | Sprint 4 | Hecho | `CONV-UI-02`, `CMP-NAM-01` |
| T17-02 | Pedidos Reales tras Pago: Mapeo de ítems del carrito, persistencia Room SQLite y badge TU COMPRA | Ambos | Sprint 4 | Hecho | `KOT-DAT-01`, `CMP-MOD-01`, `CONV-UI-02` |
| T04-02 | Reconexión Automática: Detección activa de caída de red, bucle de sondeo cada 4s y feedback | Ambos | Sprint 4 | Hecho | `CONV-ERR-01`, `KOT-ERR-02`, `CMP-MOD-01` |
| T-HOME-02 | Paneles de Inicio con Filtro Automático en Catálogo y Módulo de Podcast Patrimonial | Ambos | Sprint 4 | Hecho | `CMP-MOD-01`, `CONV-UI-01`, `CONV-UI-02` |
| T18 | Servicio de Notificaciones Locales NotificationManager (`US-08`) | Anais | Sprint 4 | Hecho | `CONV-ERR-01`, `KOT-ERR-02` |
| T19 | Panel Flotante de Depuración / Simulaciones DEBUG (`US-17`) | Matías | Sprint 4 | Hecho | `CONV-UI-01`, `CONV-GEN-02` |
| T20 | Escáner Simulado (`US-14`) y Banner de Modo Offline (`US-15`) | Matías | Sprint 4 | Hecho | `CONV-UI-02`, `KOT-ERR-02` |
| T20-01 | Escáner EAN-13: Selección de códigos de laboratorio, validación y navegación a ficha | Matías | Sprint 4 | Hecho | `CONV-UI-02`, `KOT-ERR-02`, `CMP-MOD-01` |
| T20-02 | Escáner con Cámara Real: Camera2 TextureView en Compose, permisos en runtime y retícula óptica | Matías | Sprint 4 | Hecho | `CONV-UI-01`, `CMP-MOD-01`, `KOT-ERR-02` |
| T21 | Auditoría de Calidad, Generación de APK y Cierre de Entrega | Ambos | Sprint 4 | Hecho | `CONV-GEN-01`, `RNF-03` |
| T21-01 | APK final debug compilado (`app-debug.apk`) y checklist de 10 puntos en Modo Avión | Ambos | Sprint 4 | Hecho | `CONV-GEN-01`, `RNF-03` |
| T-TOOL-01 | Resiliencia de la Herramienta de Anotaciones (`selftest`, deriva y `check` automático) | Ambos | Sprint 4 | Hecho | `CONV-TIP-03`, `CONV-TIP-04`, `CONV-DOC-05` |
| T-ARCH-01 | Diccionario Canónico de Variables, Funciones y Blueprint de Portabilidad TS (React Native/Angular para iOS) | Ambos | Sprint 4 | Hecho | `CONV-DOC-01`, `CONV-DOC-05`, `CONV-TIP-03` |
| T-ARCH-02 | Inventario Detallado de Tecnologías, Frameworks y Bibliotecas por Archivo (Room, Compose, M3, Scanner, osmdroid, Coil) | Ambos | Sprint 4 | Hecho | `CONV-DOC-01`, `CONV-DOC-05`, `CONV-TIP-03` |
| T-AUTH-02 | Validaciones Defensivas con Feedback en Rojo en Login y Registro | Ambos | Sprint 4 | Hecho | `CONV-UI-01`, `CONV-UI-02`, `CONV-ERR-01` |
| T-SETTINGS-03 | Acción y Diálogo de Cierre de Sesión en Ajustes con Redirección a Auth | Ambos | Sprint 4 | Hecho | `CONV-UI-01`, `CONV-UI-02`, `CMP-MOD-01` |
| T-SCANNER-02 | Escáner Híbrido: Pestaña QR Patrimonial (JSON) y Coexistencia EAN-13 | Ambos | Sprint 4 | Hecho | `CONV-UI-01`, `CONV-TIP-01`, `CMP-MOD-01` |
| T-MAP-03 | Modal BottomSheet de Lista de Museos en el Mapa con Filtros y Navegación | Ambos | Sprint 4 | Hecho | `CONV-UI-01`, `CMP-MOD-01`, `CMP-ACC-01` |
| T-PCA-01 | Calidad Arquitectónica, Gobernanza PCA y Límites Justificados | Ambos | F4 | Hecho | `CONV-DOC-01`, `CONV-EST-01` |
| T-PCA-02 | Esencial para Entrega Académica (sin bloquear pruebas locales) | Ambos | F4 | Hecho | `CONV-ERR-01`, `RNF-02` |
| T-ADMIN-01 | Ecosistema Híbrido de Roles, Panel Admin, Auditoría y Tokens | Ambos | Post-Entrega | Hecho | `CONV-UI-01`, `CONV-SEG-01`, `KOT-SEC-03` |
| T-ADMIN-02 | CRUD de Catálogo en Android para Administrador (Online-Only) | Ambos | Post-Entrega | Hecho | `CONV-UI-01`, `CONV-SEG-01`, `KOT-SEC-03` |
| T-POLISH-01 | Pulido UX, Refresh Token Real y Cobertura de Tests | Ambos | F4 | Hecho | `CONV-UI-02`, `RNF-02` |
| T-PROD-01 | Hardening y Limpieza Pre-Producción (Post-Entrega Académica) | Ambos | Post-F5 | Pendiente | `CONV-SEG-01`, `KOT-SEC-03`, `RNF-03` |

Estados: `Pendiente` · `En curso` · `En revisión` · `Hecho`.

---

## 6. Próximo paso

**Fase F3/F4 — Roles Dinámicos, Descuentos Automáticos, Escáner Ampliado y Notificación Superior COMPLETADOS:**
- ✅ `T-SNACKBAR-TOP-POSITION`: Notificación snackbar ("Añadido al carrito", deshacer) reubicada desde la parte inferior hacia la parte superior de la pantalla (`MuseoShell.kt`) con `Alignment.TopCenter`, `statusBarsPadding()` y separación prudente bajo la TopBar, despejando la barra de navegación inferior.
- ✅ `T-ROLES-VALIDATION`: Registro y autenticación con roles diferenciados (`AuthModels.kt`, `AuthScreen.kt`, `AuthViewModel.kt`, `AuthUiState.kt`):
  - `STUDENT`: validación de Universidad/Instituto y Carrera/Matrícula (descuento 20% formativo).
  - `RESEARCHER`: validación de Centro/Museo de Adscripción y ORCID / ID ICOM (descuento 15% conservación).
  - `INSTITUTION`: validación de Razón Social y RUT Institucional (descuento 25% volumen).
  - `GENERAL`: flujo simplificado sin campos adicionales.
- ✅ `T-ROLE-BENEFITS-MODAL`: Modal emergente de bienvenida (`RoleBenefitsWelcomeDialog.kt`) activado al iniciar sesión o continuar con cuentas que gozan de descuento, detallando los beneficios y el porcentaje asignado.
- ✅ `T-ROLE-DISCOUNT-ENGINE`:
  - `UserSessionStore.kt`: Almacén reactivo de sesión de usuario (`sessionFlow`) en capa local.
  - Carrito de compras (`CartItem.kt`, `CartViewModel.kt`, `CartSummaryCard.kt`): Aplica y detalla el descuento por rol sobre el subtotal, con fila explícita e impacto en el monto final.
  - Pasarela de Checkout (`CheckoutUiState.kt`, `CheckoutViewModel.kt`, `CheckoutRoute.kt`, `CheckoutScreen.kt`): Resumen financiero con desglose del descuento por rol aplicado antes del despacho y cobro seguro.
  - Perfil de Ajustes (`SettingsViewModel.kt`, `SettingsRoute.kt`): Sincronización en vivo del perfil con nombre, correo, rol e institución del usuario activo.
- ✅ `T-SCANNER-FULLSCREEN-AUTODETECT`:
  - Visor de escáner óptico expansivo (`96%` ancho, `88%` alto en `BarcodeScannerDialog.kt`), eliminando chips manuales y ejecutando decodificación automática entre códigos de barra EAN-13 y códigos QR patrimoniales con esquema JSON (`HeritageQrResultDialog.kt`).
  - **Modo Google Lens (Auto-detección continua):** Implementación de bucle continuo de análisis de fotogramas (`LaunchedEffect` + `withContext(Dispatchers.Default)`) cada 350 ms. Al reconocer un código en el encuadre, activa retroalimentación háptica suave (`HapticFeedbackType.LongPress`), indicador visual verde y ejecuta la acción (apertura de producto o modal técnico QR) sin requerir pulsar ningún botón.
  - Extracción de `CameraPreview.kt` y `ScannerLabModePanel.kt` a `features/scanner/ui/components/` para mantener límites `@limit(lines: X)` y modularidad Clean.

**Verificación de calidad:**
- `pca_annotator check --strict`: 199 nodos, 587 relaciones, 0 FK huérfanas, 0 duplicados, 0 archivos no anotados.
- Suite JUnit (52 tests unitarios): 100% aprobadas.
- Artefacto `app-debug.apk`: Ensamblado exitosamente vía Gradle `assembleDebug`.

Siguiente paso inmediato:
Aprobación del alumno para consolidar el commit propuesto y cierre de sesión.

**Actualización (26-10-2026):**
- **Inventario Tecnológico y Blueprint de Migración:** Se formalizaron [`docs/inventario_tecnologias_y_librerias.md`](docs/inventario_tecnologias_y_librerias.md) (inventario exhaustivo por archivo de Room, Escáner de Cámara, Jetpack Compose, Material Design 3, osmdroid, Coil y NotificationManager) y [`docs/diccionario_arquitectura_y_portabilidad_crossplatform_ts.md`](docs/diccionario_arquitectura_y_portabilidad_crossplatform_ts.md) (diccionario canónico de variables, funciones y blueprint TypeScript para portabilidad a React Native y Angular en iOS).
- **Integración de Assets Locales Rescatados:** Se migraron las imágenes locales de publicaciones y merchandising (`assets/images/libros/` y `assets/images/mercancia/`) junto con el `catalog_data.json` referenciando URLs de activos locales (`file:///android_asset/...`) y el archivo de configuración `keystore.properties.example`, fortaleciendo el despliegue 100% offline.
- **Grafo PCA:** 189 nodos y 592 relaciones (`check --strict` con 0 errores, 0 FKs huérfanas y 0 duplicados). Suite de pruebas JUnit pasando al 100% y `assembleDebug` exitoso.


---

## 7. Notas y decisiones

- **Arquitectura MVVM por Features:** Se adopta MVVM + Package-by-Feature (`catalog/`, `cart/`, `orders/`, `map/`, `shipping/`, `scanner/`, `core/`) para asegurar bajo acoplamiento y permitir el trabajo en paralelo de Anais y Matías sin conflictos en Git.
- **Punto de Integración:** El carrito de compras (Anais) llamará al cotizador (Matías) mediante la interfaz pura `ShippingCalculator.calcular(pesoKg: Double, destino: Destino, courier: Courier): Cotizacion`. Si el pedido solo contiene cursos (digitales), el cálculo de envío se omite.
- **Lógica Pura sin Android:** La clase `ShippingCalculator` se mantendrá sin dependencias del SDK de Android para habilitar pruebas unitarias veloces y deterministas con JUnit.
- **Normativa de Datos:** Solo se utilizarán datos sintéticos provistos en archivos JSON locales/simulados; no se capturarán datos personales reales.
- **Reglas de Código Limpio Creadas:** Se generaron [docs/reglas_ui.md](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/reglas_ui.md) (UDF, Stateful/Stateless, Material 3, Modifiers) y [docs/reglas_backend.md](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/reglas_backend.md) (Dominio puro, Flow en Room, Result pattern, inmutabilidad).
- **Estrategia Global de Manejo de Errores (Anti-Crash):** Separación modular de errores de red en `core/network/error/` (`NetworkError`, `safeApiCall`) y errores internos en `core/error/` (`AppError`, `GlobalCrashHandler`), con `CoroutineExceptionHandler` en los ViewModels para asegurar degradación elegante hacia estados de error visuales sin caídas de la app.
- **Backlog Oficial Aprobado (F1 ✅):** Documentado en [docs/backlog_requisitos.md](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/backlog_requisitos.md) con 17 historias de usuario y las siguientes decisiones cerradas:
  - ✅ **Tarifas courier aprobadas:** Starken ($3.500 base + $200/kg, 30 kg, Chile), Chilexpress ($4.200 + $350/kg, 15 kg, Chile express), DHL ($12.000 + $800/kg, 50 kg, Iberoamérica).
  - ✅ **Panel de Debug (US-17):** Botón flotante `DEBUG`-only → modal con checkboxes de simulaciones → navega a Home → ejecuta en orden FIFO con notificaciones.
  - ✅ **Edge cases ShippingCalculator (EC-SHIP-01 a 07):** Formalizados como criterios de aceptación JUnit en US-11 y US-12 (peso límite inclusivo, todos inviables, carrito solo cursos, destino vacío, etc.).
- **Identidad visual y fuente de verdad cromática (✅ cerrado):** `mockups/design.md` (paleta dorada/oscura: New Cork `#B89C6B`, Folkstone Grey `#5F677A`, Haunted Dreams `#323754`, Nightwalker `#161A37`, River Styx `#141625`; tipografías Playfair Display + Inter) es la **identidad real**. Los colores de `mockups/_tokens.css` (azul/plano) son **placeholder** de estructura. Tema **dark-only global** (la marca no contempla modo claro). Tipografías **offline** en `res/font/`. Espaciados vía `LocalSpacing` (`CompositionLocal`). Los mockups no se modifican: se usan solo como referencia estructural.
- **`T01` ejecutado (✅):** Proyecto Android en `IberoMuseos/` (paquete `cl.duoc.iberomuseos`) con Gradle 9.2.0 + AGP 9.0.1 + Kotlin 2.2.10 + Compose BOM 2026.03.01 + Room 2.8.3 + Retrofit 2.11.0 + osmdroid 6.1.20 + Coil 3.3.0. Compila (`compileDebugKotlin` + `assembleDebug`) y genera `app-debug.apk`. Anotados `app.entry` (MuseoApp) y `app.main` (MainActivity); `pca_annotator check` limpio. Commit pendiente de aprobación del alumno.
- **Decisiones de navegación/ui (✅ cerradas):** Ajustes es **ruta secundaria** accesible por engranaje en el `TopAppBar` (no ocupa tab). Splash: botón "Ingresar" + **auto-avance** de fallback. Panel Debug (US-17): **FAB DEBUG-only + acceso desde Ajustes** (componente compartido). El Shell NO será `MuseoApp.kt` (ese es la clase `Application`); será un composable propio.
- **`T02` ejecutado (✅):** `core/theme/{Color,Type,Spacing,Shape,Theme}.kt` con `darkColorScheme` de la paleta de `design.md`, tipografías offline (Playfair/Inter vía `R.font`), `LocalSpacing` (`CompositionLocal`), formas de marca y `IberoMuseosTheme`; `themes.xml` oscuro con `windowBackground` = Nightwalker; `ui-tooling` en debug. Anotados `core.theme*` (`app.main` → `core.theme`). `check` limpio (16 nodos, 18 relaciones). Sin HEX fuera de `Color.kt`. **Accesibilidad (✅ resuelta):** `onSurfaceVariant` se resuelve con un tono aclarado `#A7AEBF` (`FolkstoneLight`, ≈5.2:1 sobre Haunted Dreams → WCAG AA) para texto secundario; `FolkstoneGrey` queda reservado para bordes, íconos y estados deshabilitados.
- **`T03` ejecutado (✅):** `features/shell/` con `Destination.kt` (5 pestañas + ruta secundaria `settings`), `MuseoShell.kt` (`Scaffold` + `TopAppBar` con engranaje + `NavigationBar` + `NavHost` de placeholders) y `PlaceholderScreen.kt`; `MainActivity` arranca en `IberoMuseosTheme { MuseoShell() }`. **Decisión:** se añadió `material-icons-core` (versión vía BOM) porque `material3:1.4.0` ya **no** expone `Icons.*`; se descartó `material-icons-extended` por peso. El `NavHost` apunta a un placeholder; las pantallas reales llegan en `T-UI-01`/`T09-01`/`T09-02`/`T13`/`T17`/`T-SETTINGS-01`.
- **`T-UI-01` ejecutado (✅):** `features/home/` con `HomeRoute`/`HomeScreen` (stateless) + `HomeUiState` (Loading/Success/Empty/Error) y `HomeViewModel` sembrado con `HomeSampleData`; sub-composables `ArtPanel` (con fila CTA visible del mockup), `ActiveOrderCard` (con línea de detalle) y `FeaturedCourseCard`; encabezado `BrandTopBar` (logo + nombre + carrito con badge + engranaje) y ruta secundaria `cart`. Se añadió `coil-network-okhttp` (Coil 3) y se copió `logo_museo.png` (reducido a 768px/408 KB). **Previews de Android Studio** en `HomePreviews.kt`/`MuseoShellPreviews.kt` (`@kind(preview)` registrado en el diccionario). **Pendiente de decisión visual del alumno:** `FeaturedCourseCard` con imagen (actual) vs solo texto (fiel al mockup). **Diferido a `T21`:** íconos propios de la barra inferior (Catálogo/Envíos/Solicitudes).
- **`T-SPLASH-01` ejecutado (✅):** navegación raíz nueva en `app/IberoMuseosApp.kt` (NavHost de primer nivel con rutas `splash` → `shell` y fundido de 400 ms; el Splash sale del backstack al ingresar y el Shell conserva `HOME` como `startDestination`). `features/splash/` con `SplashRoute` (stateful; auto-avance de 4 s con guard anti-doble-navegación), `SplashScreen` (stateless: fondo `fondo_splash.jpg` con overlay 0,75 → 0,88, marca institucional, spinner + mensaje + barra de progreso, y botón "Ingresar a la aplicación" en `CircleShape`), `SplashUiState` (`Loading(message, progress)` / `Ready`), `SplashViewModel` (3 mensajes sintéticos cada 800 ms ≈ 2,4 s) y `SplashPreviews`. `MainActivity` monta `IberoMuseosApp()`. **Decisiones:** se **reutiliza** `logo_museo.png` (no se copia el `Logo.png` de 1,1 MB del mockup, que es un arte distinto); `Fondo.jpg` (564×846) se usa tal cual con `ContentScale.Crop` — se verá blanda en pantallas grandes; el auto-avance es una decisión de UI (`SplashRoute`), no del ViewModel.
- **`T-SETTINGS-01` ejecutado (✅):** `features/settings/` con `SettingsRoute` (stateful; el estado efímero del diálogo de reset vive aquí), `SettingsScreen` (stateless; `LazyColumn` + `SettingsActions`, que agrupa los 8 callbacks), `SettingsUiState` (**data class única**, excepción documentada a `CONV-UI-02`: los datos son locales y síncronos, un spinner solo aportaría parpadeo), `SettingsViewModel` (switch de notificaciones en memoria) y `SettingsSampleData`; componentes por sección en `ui/components/` (perfil, cuenta, preferencias, debug, legal, reset, más la fila y el grupo reutilizables). **Decisiones:** se activó `buildConfig = true` para leer `BuildConfig.DEBUG` / `VERSION_NAME` (la sección de simulación solo aparece en `DEBUG`, como exige `US-17`); la tarjeta de debug traduce el amarillo del mockup (ajeno a la paleta de marca) a `secondaryContainer` / `onSecondaryContainer` + borde `outline`; "Mis Solicitudes" → pestaña Solicitudes y "Mis Favoritos" → Catálogo navegan de verdad, y el resto son filas informativas sin chevron (para no prometer acciones que aún no existen); "Restablecer datos locales" pide confirmación en un `AlertDialog`. **Shell:** en rutas secundarias el `TopAppBar` muestra flecha atrás en lugar del engranaje, y Ajustes titula "Configuración y Perfil" (nuevo `titleRes` en `Destination`, desacoplado del label de pestaña). **Diferido a `T19`:** el panel compartido de simulaciones (`onOpenDebugPanel` hoy es no-op). **Diferido a `T21`:** íconos propios de Ajustes.
- **`T06-01` ejecutado (✅):** base UDF de `features/map/` por subcarpetas: `model/VirtualMuseum.kt` (dominio puro), `data/MapSampleData.kt` (**nuevo**: muestra sintética de 6 museos iberoamericanos con coordenadas válidas, alineada con `assets/data/virtual_museums.json`), `ui/MapUiState.kt` (4 estados), `viewmodel/MapViewModel.kt` (`StateFlow` inmutable, **carga en `init()` con `delay(200 ms)`** desde `AssetVirtualMuseumSource` y usa `MapSampleData` como respaldo si el asset viene vacío) y `ui/MapRoute.kt` (stateful; pasa a `collectAsStateWithLifecycle()`, ya no dispara `LaunchedEffect`). `check`: 0 FK huérfanas, 0 sin anotación, 0 duplicados; `compileDebugKotlin` en verde. **Nota/edge case:** con la muestra de respaldo, `MapUiState.Empty` solo es alcanzable si el asset **y** la muestra vienen vacíos (el render de `Empty` se conserva y se ve en `MapPreviews`); pendiente de confirmación del alumno si prefiere que un asset vacío muestre `Empty` en lugar del respaldo sintético. **Divergencia menor:** `MapViewModel` conserva `@limit(140)` (el código ya evolucionó a 117 líneas de lógica con acciones de T07) en lugar de los 90 que pedía el enunciado original del ticket.
- **`T10-01` ejecutado (✅):** detalle de ítem del Catálogo en `features/catalog/ui/detail/` (`ItemDetailUiState` con `Loading`/`Success`/`Error`; la `Success` ya trae `priceLabel` formateado, `isFavorite` e `isProcessing`), `features/catalog/viewmodel/ItemDetailViewModel.kt` (carga `CatalogSampleData.courses.first()` en `init()` con `delay(200 ms)`, `onToggleFavorite()` alterna **solo en memoria**, `retry()` y `formatPrice` propio porque el de `CatalogRoute` es privado) y `ItemDetailRoute` (stateful, `collectAsStateWithLifecycle`; `onAddToCart(id, type)` se dispara solo en `Success`). `ItemDetailScreen` es stateless (`TopAppBar` con flecha atrás + `IconButton` favorito con estados visuales `Favorite`/`FavoriteBorder`, render de los 3 estados) y el cuerpo visual (imagen Coil 260 dp, título, precio, descripción) + la barra fija "Añadir al carrito" (`enabled = !isProcessing`) se separaron en `ui/detail/components/ItemDetailBody.kt` para respetar `@limit`. Espaciado 100% con `LocalSpacing` (`md`/`sm`/`xs`), Material 3, dark-only y `contentDescription` en todos los íconos. **Decisiones:** el ViewModel vive en `viewmodel/` (no dentro de `ui/detail/`) para seguir la convención de `catalog/`, `map/`, `home/` y `settings/`; no se integra en el `NavHost` todavía (T10-02). **Diferido (fuera de alcance):** persistencia Room/Wishlist, selector de cantidad y banner de flete del mockup `catalog_product_detail.html`. `compileDebugKotlin` en verde y `check` con 0 FK huérfanas / 0 sin anotación.
- **Especificación de Backend Local Offline y Servidor (✅ creada):** Se formalizaron en Markdown los documentos [docs/backend_local_offline.md](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/backend_local_offline.md) (arquitectura Offline-First, modelo de datos Room SQLite, SSOT, reglas de flete/carrito mixto, ShippingCalculator autónomo, ciclo de vida de órdenes, escáner EAN-13 y sync engine) y [docs/requerimientos_backend_servidor.md](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/requerimientos_backend_servidor.md) (contratos REST, DTOs, smart-sync con If-None-Match, anti-tampering en servidor, idempotencia con UUID y cumplimiento estricto Leyes N.º 21.719 y N.º 19.628).
- **Desacoplamiento de Room y Pasarela Flow (✅ documentado):** Formalizado en [docs/arquitectura_desacoplamiento_room_y_pagos_flow.md](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/arquitectura_desacoplamiento_room_y_pagos_flow.md) el patrón Puertos y Adaptadores para aislar Room tras interfaces puras de Kotlin (KMP-Ready para Room 2.7+ o SQLDelight) y la estrategia de integración con el módulo `BibliotecaDeComponentes/ModuloPasarelaDePagosFLow` mediante Chrome Custom Tabs / Deep Link para procesar pagos en Flow Sandbox sin capturar ni almacenar datos bancarios en la app.
- **Idempotencia y Prevención de Duplicados:** Implementación de clave única UUID por checkout (`KOT-SEC-03`), restricción de unicidad compuesta en Room para ítems del carrito (`quantity += 1` atómico) y protección de UI con debouncing y bloqueo ante primer toque (`CMP-EVT-01`).
- **Sincronización Total de Mockups, Hub y SPA Interactiva (✅ completada):** Se creó la Single Page Application [mockups/spa.html](file:///home/nodead/Escritorio/MuseoDeLosMuseos/mockups/spa.html), un simulador móvil 100% interactivo en HTML/CSS/JS con enrutador SPA, navegación por tabs en la barra inferior (Inicio, Catálogo, Mapa, Envíos, Pedidos), carrito reactivo en memoria con steppers y cálculo de flete físico, simulación de pasarela Flow Sandbox, ficha de transferencia con copia al portapapeles, modales emergentes (filtros, escáner EAN-13, confirmación de cancelación) y toasts de feedback. Quedó integrado bidireccionalmente con el centro de diseño [mockups/index.html](file:///home/nodead/Escritorio/MuseoDeLosMuseos/mockups/index.html). Todos los mockups heredan la paleta oficial **Dark-Only** (`New Cork #B89C6B`, `Nightwalker #161A37`, `Haunted Dreams #323754`, `Folkstone Light #A7AEBF`) y las tipografías de marca (`Playfair Display` + `Inter`).
- **Instrucciones para Finalización Funcional Offline (✅ creadas):** Se formalizó en [docs/instrucciones_desarrollo_offline.md](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/instrucciones_desarrollo_offline.md) el plan paso a paso (8 micro-tareas técnicas) para cerrar el desarrollo offline real en Kotlin (`IberoMuseos`): resolución de errores en `CheckoutRoute`, persistencia completa de carrito y favoritos en Room SQLite, confirmación transaccional de órdenes con emisión de notificaciones locales (`NotificationManager`), inicialización de `osmdroid` sin caídas de red, resolución offline del escáner EAN-13 y ejecución de la suite JUnit de `ShippingCalculator`.
- **Página de Inicio - Hub de Paneles (US-18):** Se adopta una pantalla de inicio como portal unificador (en lugar de abrir directo en el Catálogo). Mockup aprobado en `mockups/home/home_screen.html`: 4 paneles con imagen de obra (Mapa, Cursos, Materiales, Publicaciones), sin saludos de relleno, Home 100% oscuro (la app es **dark-only global**, paleta de `mockups/design.md`) y widget de trazabilidad (o card de destacado si no hay solicitud). La barra inferior pasa de 4 a **5 destinos** (`Inicio · Catálogo · Mapa · Envíos · Solicitudes`), por lo que se actualizó `US-16` y `T03`. Las imágenes son obras de **dominio público** (Wikimedia Commons) cargadas por URL; en Compose se usarán con Coil + fallback de color (ver nota de riesgo offline).
- **Gobernanza Dual PCA (App Android) + FIDA-Kit (Backend) (22-11-2026):** Se decidió mantener `tools/pca_annotator.py` para `IberoMuseos/` y `docs/` (201 nodos, 0 errores) sin migrar los 14 features Kotlin a subcarpetas FIDA, y aplicar `fida-kit` exclusivamente en `backend/` (`backend/fida.config.json`, `backend/.fidaignore`). Ver ADR en [`backend/docs/decisions.md`](../backend/docs/decisions.md).
- **Orquestación Local y Conectividad Móvil del Backend (22-11-2026):** Se implementó `backend/start-backend.bat` + `start-backend.ps1` + `stop-backend.bat` con menú interactivo, instaladores portables en `backend/.tools/` (JDK 17, Maven 3.9.9, ADB), fallback automático a perfil `h2` en memoria cuando MySQL no responde, `adb reverse tcp:8080 tcp:8080` y parametrización de `BuildConfig.GATEWAY_BASE_URL` en `IberoMuseos/app/build.gradle.kts` + `NetworkClient.kt` (`-PbackendUrl=...` o `backend.url` en `local.properties`).
- **Resiliencia de Pasarela Flow (22-11-2026):** `FlowClientService` normaliza correos ficticios/demo hacia `matiasretamalbarrera.45@gmail.com` (`FLOW_SANDBOX_FALLBACK_EMAIL`) para evitar rechazos en Flow Sandbox, y se agregaron las rutas `/pago/flow-gateway`, `/pago/exito` y `/pago/error` en `FlowSimulatorPageController` + `api-gateway` para evitar `404` en modo simulador local.
- **Catálogo Local-First y Diagnóstico Debug en Ajustes (22-11-2026):** `CatalogViewModel` muestra datos locales al instante sin spinner y sincroniza en segundo plano solo si detecta cambios respecto al backend. En Ajustes (builds `DEBUG`) se añadió `BackendDiagnosticsDialog` (`SettingsViewModel.checkBackendConnectivity()`) para probar en vivo la latencia y acceso a `Identity`, `Catalog`, `Orders` y `Payments Flow` a través del Gateway.



