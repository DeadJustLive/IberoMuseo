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
4. [Cumplimiento de Indicadores (Evaluación Parcial 2)](#4-cumplimiento-de-indicadores-evaluación-parcial-2)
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

| Integrante | Correo Institucional / Git | Rol y Módulos Desarrollados |
| :--- | :--- | :--- |
| **Anaís Jorquera** | `anai.jorquera@duocuc.cl` | Catálogo con búsqueda/filtros, Detalle de ítem y Favoritos (`FavoriteLocalDao`), Carrito Mixto en Room (`CartLocalDao`), Pasarela de Checkout, Mis Solicitudes (`OrderLocalDao`), Notificaciones Locales y Ajustes/Perfil. |
| **Matías Retamal Barrera** | `ma.retamalb@duocuc.cl` | Hub Visual de Inicio y Podcast Patrimonial, Mapa Interactivo (`osmdroid` + BottomSheet), Motor Algorítmico `ShippingCalculator` y Suite JUnit, Pantalla Cotizador, Escáner Óptico Híbrido (Cámara + Auto-detección EAN-13/QR) y Monitor de Red. |
| **Trabajo Compartido** | Ambos integrantes | Shell de Navegación (BottomBar 5 destinos), Tema Material 3 Dark-Only (`New Cork` / `Nightwalker`), Autenticación con Roles y Descuentos Dinámicos, Integración Carrito ↔ Cotizador, QA y Documentación PCA. |

---

## 2. Descripción del Proyecto

**IberoMuseos** es una aplicación móvil desarrollada en **Android Studio con Kotlin y Jetpack Compose** diseñada para profesionales del sector cultural, estudiantes, investigadores e instituciones museales. Su propósito es eliminar la dispersión de servicios (cursos en portales aislados, tienda física desarticulada, cartografía oculta y cotizaciones manuales) integrando todo el ecosistema en una experiencia unificada **Offline-First**.

---

## 3. Funcionalidades Implementadas

| Módulo | Funcionalidades Completadas |
| :--- | :--- |
| **1. Autenticación y Roles Institucionales (`features/auth/`)** | Inicio de sesión y registro con validaciones reactivas por campo, mensajes de error en rojo e íconos de estado. Soporta 4 perfiles con beneficios automáticos: **Estudiante (-20%)**, **Investigador/Conservador (-15%)**, **Institución Museal (-25%)** y **Público General**, incluyendo modal de bienvenida con desglose de beneficios. |
| **2. Hub de Inicio y Podcast (`features/home/`, `features/podcast/`)** | Portal visual con paneles de acceso directo al catálogo filtrado, tarjeta de trazabilidad de solicitud activa, curso destacado y reproductor de episodios del Podcast Patrimonial. |
| **3. Catálogo Unificado y Favoritos (`features/catalog/`)** | Exploración de cursos, publicaciones, merchandising y materiales de conservación con búsqueda en tiempo real, pestañas por categoría, modal de filtros *full-screen*, vista de detalle y lista de deseos persistida en **Room SQLite**. |
| **4. Mapa de Museos Virtuales (`features/map/`)** | Cartografía interactiva con **osmdroid** (OpenStreetMap), marcadores personalizados georreferenciados en Iberoamérica, filtro por país, `ModalBottomSheet` con directorio de museos, ficha de detalle y acción nativa de compartir. |
| **5. Cotizador Algorítmico de Envíos (`features/shipping/`)** | Motor puro en Kotlin (`ShippingCalculator`) que calcula costos y plazos entre **Starken**, **Chilexpress** y **DHL** según peso (kg) y destino nacional/internacional, omitiendo cobro de flete en carritos 100% digitales. Cubierto con **52 pruebas unitarias JUnit**. |
| **6. Carrito Mixto y Checkout (`features/cart/`)** | Carrito persistente en **Room SQLite** que combina cursos (límite 1) y productos físicos (límite 20), calcula peso físico total, aplica descuentos automáticos según el rol activo y valida el formulario de despacho y pago en el Checkout. |
| **7. Mis Solicitudes y Trazabilidad (`features/orders/`)** | Historial de pedidos reales generados tras el pago y solicitudes de laboratorio con trazabilidad de estados (`Pendiente`, `En proceso`, `Completada`), modal de detalle financiero y disparo de notificaciones push locales. |
| **8. Escáner Óptico Híbrido estilo Google Lens (`features/scanner/`)** | Visor de cámara ampliado (`Camera2` + ZXing) con **auto-detección continua de fotogramas cada 350 ms** (sin necesidad de presionar botones), retroalimentación háptica y decodificación dual de **códigos EAN-13** (abre ficha de catálogo) y **QR Patrimoniales JSON** (abre ficha técnica de conservación). Incluye modo de laboratorio para emuladores sin cámara. |
| **9. Ajustes, Resiliencia Offline y Debug (`features/settings/`)** | Sincronización de perfil en vivo, modales de dirección de despacho, preferencias de medidas, monitor automático de caída/reconexión de red (`ConnectivityManager` con banner offline), panel flotante de simulaciones (`DEBUG`) y cierre de sesión seguro. |

---

## 4. Cumplimiento de Indicadores (Evaluación Parcial 2)

- **Interfaz visual organizada y navegación clara (`IE 2.1.1`):** Sistema de diseño Material 3 Dark-Only (`Color.kt`, `Type.kt`, `Spacing.kt`) con barra de navegación inferior de 5 destinos (`MuseoShell.kt`) y rutas secundarias coherentes.
- **Formularios validados con íconos y mensajes visuales (`IE 2.1.2`):** Disponibles en Autenticación/Registro por Rol (`AuthScreen.kt`), Checkout de Despacho (`CheckoutScreen.kt`), Cotizador de Envíos (`ShippingQuoteScreen.kt`) y Ajustes de Perfil/Dirección (`SettingsModals.kt`), mostrando bordes de error, íconos de advertencia y textos de ayuda por campo.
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

- **Patrón Arquitectónico:** **MVVM (Model-View-ViewModel)** organizado por módulos funcionales (*Package-by-Feature*: `auth`, `catalog`, `cart`, `orders`, `map`, `shipping`, `scanner`, `podcast`, `settings`, `shell` y `core`).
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
  - `POST /api/v1/identity/auth/login` — Autenticación JWT y retorno de rol/descuento.
  - `POST /api/v1/identity/auth/register` — Registro con rol institucional (`STUDENT`, `RESEARCHER`, `INSTITUTION`, `GENERAL`).
  - `GET/PUT/DELETE /api/v1/identity/users/{id}` — Gestión CRUD de usuarios.
- **`service-catalog` (`:8082`):**
  - `GET /api/v1/catalog/version` — Smart-Sync de versión de catálogo.
  - `GET/POST/PUT/DELETE /api/v1/catalog/products` — CRUD de cursos, materiales y publicaciones.
  - `GET/POST/DELETE /api/v1/museums` — Directorio georreferenciado de museos virtuales.
  - `GET /api/v1/shipping/rates` — Tarifas maestras de couriers (Starken, Chilexpress, DHL).
- **`service-order` (`:8083`):**
  - `GET /api/v1/orders`, `GET /api/v1/orders/email/{email}` — Consulta de solicitudes.
  - `POST /api/v1/orders` — Creación idempotente (`Idempotency-Key`) con código `SOL-`.
  - `PATCH/PUT /api/v1/orders/{id}/status`, `DELETE /api/v1/orders/{id}` — Actualización y eliminación.
- **`service-payment-flow` (`:8084`):**
  - `POST /api/v1/payments/flow/create`, `GET /api/v1/payments/flow/status/{token}`, `POST /api/v1/payments/flow/refund`, `GET /api/v1/payments/flow/diagnostics`.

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
```bash
cd backend
# Compilar y ejecutar tests del backend
mvn test

# Levantar cada servicio (con MySQL en localhost:3306/iberomuseos_db, o agregando -Dspring-boot.run.profiles=h2):
mvn -pl api-gateway spring-boot:run
mvn -pl service-identity spring-boot:run
mvn -pl service-catalog spring-boot:run
mvn -pl service-order spring-boot:run
mvn -pl service-payment-flow spring-boot:run
```

### 2. Ejecutar la App Android (`IberoMuseos/`)
1. Clonar el repositorio:
   ```bash
   git clone https://github.com/DeadJustLive/IberoMuseo.git
   cd IberoMuseo
   ```
2. Abrir **Android Studio** → **Open** → seleccionar **`IberoMuseos/`**.
3. Ejecutar en emulador (`http://10.0.2.2:8080/` apunta automáticamente al API Gateway local).

### 3. Tests Unitarios, Cobertura JaCoCo y APK Firmado
```bash
cd IberoMuseos

# Ejecutar los 76 tests unitarios (JUnit 4 + MockK + kotlinx-coroutines-test) y reporte JaCoCo
./gradlew testDebugUnitTest jacocoTestReport

# Generar APK Release firmado (requiere IberoMuseos/keystore.properties)
./gradlew assembleRelease
```

---

## 9. APK Firmado y Keystore (`.jks`)
- **Llave:** `IberoMuseos/app/release.jks` (alias `iberomuseos`, firma V1 + V2).
- **Configuración:** `IberoMuseos/app/build.gradle.kts` lee credenciales desde `IberoMuseos/keystore.properties` (plantilla en `IberoMuseos/keystore.properties.example`).
- **Artefacto generado:** `IberoMuseos/app/build/outputs/apk/release/app-release.apk`.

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
│   │   └── features/         # Módulos MVVM (auth, catalog, cart, home, map, orders, podcast, scanner, settings, shell, shipping, splash)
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
