# IberoMuseos — Museo de los Museos (`DSY1105`)

> Aplicación móvil nativa Android de la organización **Museo de los Museos**. Centraliza en una sola plataforma la oferta académica y comercial, el mapa interactivo de museos virtuales de Iberoamérica, el escáner óptico híbrido (EAN-13 / QR Patrimonial) y el cotizador algorítmico de envíos, resolviendo la fragmentación operativa de la institución.

![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Room](https://img.shields.io/badge/Room-SQLite%202.8.3-003B57?logo=sqlite&logoColor=white)
![Retrofit](https://img.shields.io/badge/Retrofit-REST%202.11.0-009688)
![osmdroid](https://img.shields.io/badge/osmdroid-OpenStreetMap%206.1.20-7EBC6F?logo=openstreetmap&logoColor=white)
![Estado](https://img.shields.io/badge/Fase-F4%20Validaci%C3%B3n%20100%25-brightgreen)

---

## Índice

1. [Integrantes del Equipo](#1-integrantes-del-equipo)
2. [Descripción del Proyecto](#2-descripción-del-proyecto)
3. [Funcionalidades Implementadas](#3-funcionalidades-implementadas)
4. [Cumplimiento de Indicadores (Evaluación Parcial 4 y 5)](#4-cumplimiento-de-indicadores-evaluación-parcial-4-y-5)
5. [Recursos Nativos Integrados](#5-recursos-nativos-integrados)
6. [Arquitectura y Persistencia Local](#6-arquitectura-y-persistencia-local)
7. [Endpoints Utilizados (Microservicios Spring Boot y APIs Externas)](#7-endpoints-utilizados-microservicios-spring-boot-y-apis-externas)
8. [Pasos para Ejecutar el Proyecto](#8-pasos-para-ejecutar-el-proyecto)
9. [APK Firmado y Keystore (.jks)](#9-apk-firmado-y-keystore-jks)
10. [Estructura del Repositorio](#10-estructura-del-repositorio)
11. [Cumplimiento Normativo](#11-cumplimiento-normativo)

---

## 1. Integrantes del Equipo

- **Asignatura:** `DSY1105` — Desarrollo de Aplicaciones Móviles (Duoc UC)
- **Contexto / Aplicación:** **IberoMuseos — Museo de los Museos** (`cl.duoc.iberomuseos`)
- **Tablero Trello (Planificación distribuida):** [IberoMuseos · DSY1105 - Planificación](https://trello.com/b/1r6mB29H/iberomuseos-dsy1105-planificación)

![Evidencia de Trello — Planificación distribuida](docs/evidencias/trello_planificacion.jpg)

| Integrante | Correo Institucional / Git | Rol y Módulos Desarrollados |
| :--- | :--- | :--- |
| **Anaís Jorquera** | `anai.jorquera@duocuc.cl` (`ANNI505`) · RUT: `19.918.529-2` | Catálogo con búsqueda/filtros, Detalle de ítem y Favoritos (`FavoriteLocalDao`), Carrito Mixto en Room (`CartLocalDao`), Pasarela de Checkout, Mis Solicitudes (`OrderLocalDao`), Notificaciones Locales y Ajustes/Perfil. |
| **Matías Retamal Barrera** | `ma.retamalb@duocuc.cl` (`DeadJustLive`) · RUT: `21.389.346-7` | Hub Visual de Inicio y Podcast Patrimonial, Mapa Interactivo (`osmdroid` + BottomSheet), Motor Algorítmico `ShippingCalculator` y Suite JUnit, Pantalla Cotizador, Escáner Óptico Híbrido (Cámara + Auto-detección EAN-13/QR) y Monitor de Red. |
| **Trabajo Compartido** | Ambos integrantes | Shell de Navegación (BottomBar 5 destinos), Tema Material 3 Dark-Only (`New Cork` / `Nightwalker`), Autenticación con Roles y Descuentos Dinámicos, Integración Carrito ↔ Cotizador, QA y Documentación PCA. |

---

## 2. Descripción del Proyecto

**IberoMuseos** es una aplicación móvil desarrollada en **Android Studio con Kotlin y Jetpack Compose** diseñada para profesionales del sector cultural, estudiantes, investigadores e instituciones museales. Su propósito es eliminar la dispersión de servicios (cursos en portales aislados, tienda física desarticulada, cartografía oculta y cotizaciones manuales) integrando todo el ecosistema en una experiencia unificada **Offline-First**.

---

## 3. Funcionalidades Implementadas

| Módulo | Funcionalidades Completadas |
| :--- | :--- |
| **1. Autenticación y Roles Institucionales (`features/auth/`)** | Inicio de sesión y registro híbrido (rol base `GENERAL` + solicitud `PENDING` para roles con beneficio), validaciones reactivas por campo, `AuthPresentationAutofillCard` en `DEBUG` (relleno rápido sin bypass) y tokens JWT Access/Refresh. |
| **2. Hub de Inicio y Podcast (`features/home/`, `features/podcast/`)** | Portal visual con paneles de acceso directo al catálogo filtrado, tarjeta de solicitud activa, curso destacado, obras externas (Artic API + `ArtworkDetailDialog`), acceso a adquiridos y reproductor de Podcast Patrimonial. |
| **3. Catálogo Unificado y Favoritos (`features/catalog/`)** | Exploración de cursos, publicaciones, merchandising y materiales de conservación con búsqueda en tiempo real, pestañas por categoría, modal de filtros *full-screen*, vista de detalle (`ExchangeRate API` CLP → USD/EUR) y lista de deseos en **Room SQLite**. |
| **4. Mapa de Museos Virtuales (`features/map/`)** | Cartografía interactiva con **osmdroid** (OpenStreetMap), marcadores personalizados georreferenciados en Iberoamérica, filtro por país, `ModalBottomSheet` con directorio de museos, ficha de detalle y acción nativa de compartir. |
| **5. Cotizador Algorítmico de Envíos (`features/shipping/`)** | Motor puro en Kotlin (`ShippingCalculator`) que calcula costos y plazos entre **Starken**, **Chilexpress** y **DHL** según peso (kg) y destino nacional/internacional, omitiendo cobro de flete en carritos 100% digitales. Cubierto con **pruebas unitarias JUnit**. |
| **6. Carrito Mixto y Checkout (`features/cart/`, `features/checkout/`)** | Carrito persistente en **Room SQLite** (cursos máx. 1, físicos máx. 20), descuentos automáticos por rol, despacho, pasarela embebida `CheckoutGatewayWebView` (Flow.cl) con loader animado y `FlowTestCardsBottomSheet`. |
| **7. Mis Solicitudes y Mi Biblioteca (`features/orders/`, `features/library/`)** | Historial de pedidos reales generados tras el pago (`OrderLocalDao`), trazabilidad de estados, `MyLibraryScreen` para productos y cursos adquiridos, y `CourseClassroomDialog` con progreso por lecciones. |
| **8. Escáner Óptico Híbrido estilo Google Lens (`features/scanner/`)** | Visor de cámara ampliado (`Camera2` + ZXing) con **auto-detección continua cada 350 ms**, retroalimentación háptica y decodificación dual de **EAN-13** y **QR Patrimoniales JSON**, más modo de laboratorio para emuladores. |
| **9. Ajustes, Resiliencia y Diagnóstico (`features/settings/`)** | Perfil, dirección, Room Sync, monitor de conectividad (`ConnectivityObserver` cada 2.5s), `BackendDiagnosticsDialog` (`DEBUG`), panel de simulaciones y cierre de sesión seguro. |
| **10. Supervisión Admin Online-Only (`features/admin/`)** | Bandeja `AdminRequestsScreen` para aprobar/rechazar solicitudes de rol con auditoría (`RoleAuditLogEntity`), y `AdminCatalogScreen` para CRUD de catálogo + carga de imagen (URL/galería), protegidos por verificación de token y bloqueo offline. |

---

## 4. Cumplimiento de Indicadores (Evaluación Parcial 4 y 5)

- **Interfaz visual organizada y navegación clara (`IE 2.1.1`):** Sistema de diseño Material 3 Dark-Only (`Color.kt`, `Type.kt`, `Spacing.kt`) con barra de navegación inferior de 5 destinos (`MuseoShell.kt`) y rutas secundarias coherentes (incluyendo `admin_requests`, `admin_catalog` y `library`).
- **Formularios validados con íconos y mensajes visuales (`IE 2.1.2`):** Disponibles en Autenticación (`AuthScreen.kt`), Checkout (`CheckoutScreen.kt`), Cotizador (`ShippingScreen.kt`), Ajustes (`EditProfileDialog.kt`, `PersonalDataDialog.kt`) y CRUD Admin (`AdminCatalogFormDialog.kt`).
- **Validaciones manejadas desde la lógica (`IE 2.2.1`):** Desacoplamiento estricto mediante **MVVM + UDF**. Toda la validación de campos, reglas de negocio y cálculo de tarifas reside en los `ViewModel` y clases de dominio (`AuthViewModel`, `CheckoutViewModel`, `ShippingCalculator`), exponiendo estados inmutables `StateFlow<UiState>` hacia Composables *stateless*.
- **Animaciones funcionales (`IE 2.2.2`):** Transiciones de navegación combinadas (`fadeIn`, `fadeOut`, `slideInHorizontally` en `MuseoShellNavHost.kt` e `IberoMuseosApp.kt`), despliegue animado de formularios dinámicos por rol y controles de mapa (`AnimatedVisibility`, `slideInVertically`), y animación láser continua (`infiniteRepeatable` + `tween`) en el escáner óptico.

---

## 5. Recursos Nativos Integrados

El proyecto integra de forma segura y funcional **5 recursos nativos del dispositivo** (superando el mínimo de 2 exigido):

1. **Cámara del Dispositivo (`Camera2 API` + `Manifest.permission.CAMERA`):** Previsualización en tiempo real sobre `TextureView` en Compose (`CameraPreview.kt`) y análisis continuo de imagen para detección de códigos EAN-13 y QR (`BarcodeScannerDialog.kt`), con solicitud de permisos en tiempo de ejecución y degradación elegante a modo laboratorio.
2. **Notificaciones Locales del Sistema (`NotificationManager` + `POST_NOTIFICATIONS`):** Canal nativo de notificaciones en `LocalNotificationService.kt` que alerta al usuario al confirmar una compra o al avanzar el estado de una solicitud.
3. **Monitor de Conectividad y Red (`ConnectivityManager` + `NetworkCapabilities`):** Detección activa de caída y recuperación de conexión en `NetworkMonitor.kt`, activando el banner de **Modo Offline** y la reconexión automática.
4. **Motor Háptico / Vibración (`LocalHapticFeedback`):** Retroalimentación táctil (`HapticFeedbackType.LongPress`) al detectar exitosamente un código de barras o QR patrimonial en el visor óptico.
5. **Intents Nativos de Compartir y Portapapeles (`Intent.ACTION_SEND` / `ClipboardManager`):** Uso del *Share Sheet* nativo de Android para compartir fichas de museos virtuales y cotizaciones de courier, más copiado directo de datos de transferencia en Checkout.

---

## 6. Arquitectura y Persistencia Local

- **Patrón Arquitectónico:** **MVVM (Model-View-ViewModel)** organizado por módulos funcionales (*Package-by-Feature*: `admin`, `auth`, `catalog`, `cart`, `checkout`, `debug`, `home`, `library`, `map`, `orders`, `podcast`, `scanner`, `settings`, `shell`, `shipping`, `splash` y `core`).
- **Persistencia Local (`Room SQLite` + `UserSessionStore`):** Base de datos canónica `MuseoDatabase` (`core/database/MuseoDatabase.kt`) que actúa como *Single Source of Truth (SSOT)* para operación 100% en **Modo Avión**:
  - `CatalogLocalDao`: Caché local de cursos y productos museológicos.
  - `CartLocalDao`: Persistencia de carrito mixto con incremento atómico y control de stock/límites.
  - `OrderLocalDao`: Persistencia transaccional de solicitudes y compras confirmadas.
  - `FavoriteLocalDao`: Persistencia de ítems favoritos (*Wishlist*).
  - `UserSessionStore`: Almacenamiento local reactivo de sesión, rol activo y preferencias de usuario.

---

## 7. Endpoints Utilizados (Microservicios Spring Boot y APIs Externas)

### Microservicios Propios (`backend/` vía API Gateway `:8080`)
- **`service-identity` (`:8081`):**
  - `POST /api/v1/identity/auth/login` — Autenticación JWT (Access TTL 15m + Refresh) y retorno de rol/descuento.
  - `POST /api/v1/identity/auth/register` — Registro seguro con rol base `GENERAL` + solicitud `PENDING` para roles con beneficio.
  - `GET /api/v1/identity/auth/token/verify` · `POST /api/v1/identity/auth/token/refresh` — Verificación y renovación de tokens.
  - `GET /api/v1/identity/admin/role-requests` · `POST /api/v1/identity/admin/role-requests/{id}/decision` — Bandeja Admin con auditoría inmutable (`RoleAuditLogEntity`).
  - `GET /api/v1/identity/roles` · `GET/PUT/DELETE /api/v1/identity/users/{id}` — Consulta de roles y gestión de usuarios.
- **`service-catalog` (`:8082`):**
  - `GET /api/v1/catalog/version` — Smart-Sync de versión de catálogo.
  - `GET/POST/PUT/DELETE /api/v1/catalog/products` — CRUD de cursos, materiales y publicaciones.
  - `POST /api/v1/catalog/products/{id}/image` — Subida de archivo o descarga/optimización desde URL.
  - `GET/POST/PUT/DELETE /api/v1/museums` — Directorio georreferenciado de museos virtuales.
  - `GET /api/v1/shipping/rates` — Tarifas maestras de couriers (Starken, Chilexpress, DHL).
- **`service-order` (`:8083`):**
  - `GET /api/v1/orders`, `GET /api/v1/orders/email/{email}` — Consulta de solicitudes.
  - `POST /api/v1/orders` — Creación idempotente (`Idempotency-Key`) con código `SOL-`.
  - `PATCH/PUT /api/v1/orders/{id}/status`, `DELETE /api/v1/orders/{id}` — Actualización y eliminación.
- **`service-payment-flow` (`:8084`):**
  - `POST /api/v1/payments/flow/create`, `GET /api/v1/payments/flow/status/{token}`, `POST /api/v1/payments/flow/confirm`, `GET/POST /api/v1/payments/flow/return`, `POST /api/v1/payments/flow/refund`, `GET /api/v1/payments/flow/diagnostics`.

### APIs Externas Consumidas vía Retrofit (`core/network/external/ExternalApisService.kt`)
1. **ExchangeRate-API (`https://open.er-api.com/v6/latest/CLP`):** Conversión referencial en tiempo real de precios CLP a USD y EUR en el detalle del producto (`ItemDetailViewModel`).
2. **Art Institute of Chicago API (`https://api.artic.edu/api/v1/artworks`):** Despliegue de obras patrimoniales internacionales en la pantalla de Inicio (`HomeViewModel`).

---

## 8. Pasos para Ejecutar el Proyecto

### Requisitos Previos
- **Android Studio** Ladybug / Meerkat o superior.
- **JDK 17** (para backend Spring Boot y app Android).
- **Maven** (`mvn`) y **MySQL 8** (o perfil H2 incluido para pruebas rápidas).
- Dispositivo físico o emulador Android con **API 24+** (target SDK 36).

### 1. Levantar el Backend (`backend/`)
- **Opción recomendada (panel interactivo):** ejecutar `backend\start-backend.bat` y elegir `[1]` (Docker Compose con perfil H2), `[2]` (Docker con MySQL) o `[3]` (JVM local sin Docker). Para detener todo de forma segura, ejecutar `backend\stop-backend.bat`.
- **Manual con Maven:**
```bash
cd backend
mvn test
```

### 2. Ejecutar la App Android (`IberoMuseos/`)
1. Clonar el repositorio:
   ```bash
   git clone https://github.com/DeadJustLive/IberoMuseo.git
   cd IberoMuseo
   ```
2. Abrir **Android Studio** → **Open** → seleccionar **`IberoMuseos/`**.
3. Ejecutar en Emulador o teléfono USB (`NetworkClient.kt` auto-detecta automáticamente `10.0.2.2:8080` en Emulador o `127.0.0.1:8080` por USB con `adb reverse tcp:8080 tcp:8080`).

### 3. Tests Unitarios, Cobertura JaCoCo y APK Firmado
- **Ubicación de las pruebas unitarias:** `IberoMuseos/app/src/test/java/cl/duoc/iberomuseos/` (patrón **JUnit 4 + Kotest + MockK + `kotlinx-coroutines-test`**, ejecutables en JVM sin emulador).
- **Guía completa (ubicación por módulo y ejecución paso a paso en Android Studio):** [`docs/pruebas_unitarias.md`](docs/pruebas_unitarias.md).
- **Ejecución en Android Studio:** clic derecho sobre `app/src/test/java/cl/duoc/iberomuseos` → **Run 'Tests in ...'** (o clic en el ícono **▶** junto a cada clase `@Test`).

```bash
cd IberoMuseos

# Ejecutar suite completa de tests unitarios (JUnit 4 + Kotest + MockK + kotlinx-coroutines-test) y reporte JaCoCo
./gradlew testDebugUnitTest jacocoTestReport

# Generar APK Release firmado (requiere IberoMuseos/keystore.properties)
./gradlew assembleRelease
```

---

## 9. APK Firmado y Keystore (`.jks`)
- **Llave:** `IberoMuseos/app/release.jks` (alias `iberomuseos`, firma V1 + V2).
- **Configuración:** `IberoMuseos/app/build.gradle.kts` lee credenciales desde `IberoMuseos/keystore.properties` (plantilla en `IberoMuseos/keystore.properties.example`).
- **Artefacto generado:** `IberoMuseos/app/build/outputs/apk/release/app-release.apk`.

![Configuración de firma APK y release.jks](docs/evidencias/apk_firmado.png)

---

## 10. Estructura del Repositorio

```text
IberoMuseo/
├── AGENTS.md                 # Enrutador de contexto y reglas arquitectónicas PCA
├── README.md                 # Documentación principal del proyecto
├── backend/                  # Microservicios Spring Boot (Java 17): gateway, identity, catalog, order, payment-flow
├── IberoMuseos/              # Proyecto Android Studio (Kotlin + Jetpack Compose)
│   ├── app/src/main/java/cl/duoc/iberomuseos/
│   │   ├── app/              # Punto de entrada (MuseoApp, MainActivity, IberoMuseosApp)
│   │   ├── core/             # Room, Retrofit (NetworkClient), Monitor Offline, Notificaciones y Tema M3
│   │   └── features/         # Módulos MVVM (admin, auth, catalog, cart, checkout, debug, home, library, map, orders, podcast, scanner, settings, shell, shipping, splash)
│   └── app/src/test/         # Pruebas unitarias JUnit + MockK + JaCoCo
├── docs/                     # Documentación de arquitectura, backlog, sprints, rúbricas y convenciones
├── mockups/                  # Prototipos HTML/CSS interactivos y SPA de referencia visual
└── tools/                    # Herramienta CLI de análisis de impacto y grafo PCA (pca_annotator.py)
```

---

## 11. Cumplimiento Normativo

El proyecto opera en un **entorno de laboratorio con datos estrictamente sintéticos** provistos en activos JSON locales (`assets/data/`). No se capturan, procesan ni transmiten datos personales o bancarios reales, en cumplimiento de:
- **Ley N.º 21.719** — Protección y tratamiento de datos personales (Chile).
- **Ley N.º 19.628** — Sobre protección de la vida privada (Chile).
