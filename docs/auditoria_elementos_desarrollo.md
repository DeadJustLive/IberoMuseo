<!-- @pca:start
@id(docs.auditoria_desarrollo)
@kind(doc)
@limit(lines: 250)
@desc(Inventario de elementos de desarrollo, laboratorio, UUIDs y credenciales de prueba antes de salida a producción)
@pca:end -->
# Auditoría de Elementos de Desarrollo y Laboratorio (Pre-Producción)

**Fecha:** 2026-11-22  
**Alcance:** App Android (`IberoMuseos/`) y Microservicios (`backend/`) — *Solo identificación y documentación, sin modificaciones de código.*

---

## 1. Resumen Ejecutivo

- **Elementos ya protegidos con `BuildConfig.DEBUG`:**
  - Tarjeta `SettingsDebugCard` y acceso a `DebugSimulationDialog` (`SettingsScreen.kt:149-158`, `MuseoShell.kt:256-263`).
  - Toggle y barra de escenarios mockup en **Mis Pedidos** (`OrdersRoute.kt:41`, `OrdersScreen.kt:78-103`).
- **Elementos actualmente VISIBLES en Release** (prioritarios para ocultar/limpiar antes de producción):
  - **UUIDs, códigos internos y toggles QA en Checkout:** `Idempotency-Key (EC-04): ...`, `UUID: ...`, switch `"Simular fallo/timeout de pasarela (HTTP 504)"`, botón flotante y modal de tarjetas de prueba Flow (`FlowTestCardsBottomSheet`).
  - **Herramientas de laboratorio en Auth y Escáner:** `AuthLabSimulationBar`, `"Continuar como invitado (Modo Laboratorio)"`, correo prellenado `f.campos@museos.cl`, `ScannerLabModePanel` y visor `"Ver JSON estructurado"`.
  - **Textos internos / académicos en UI:** `"DSY1105"`, `"Regla Capa 8"`, `"Herramientas Docentes"`, `"Rúbrica US-11..13"`, `"Caché Room"`, `"Room SQLite"`, `"Entorno de laboratorio · Datos sintéticos"`, `"Google Lens"`.
  - **Diagnóstico técnico y simulador en Backend:** `/api/v1/payments/flow/diagnostics`, `/pago/flow-gateway`, contraseñas maestras fallback `"Admin2026!"` / `"Ibero2026!"` en `IdentityController.java`, secreto JWT por defecto y `strict-real-mode: false`.

---

## 2. Inventario en App Android (`IberoMuseos/`)

### A. Checkout y Carrito (`features/checkout/`, `features/cart/`)
| Archivo | Línea(s) | Elemento / Texto | Visibilidad |
| :--- | :--- | :--- | :--- |
| `CheckoutScreen.kt` | 183–186 | `Idempotency-Key (EC-04): ${state.transactionUuid}` | Visible en Release |
| `CheckoutScreen.kt` | 190–198 | Switch `"Simular fallo/timeout de pasarela (HTTP 504)"` / `"Laboratorio QA · Prueba de reintento seguro EC-04"` | Visible en Release |
| `CheckoutStateViews.kt` | 57, 116 | `UUID: ${state.transactionUuid}` y `Código: ${state.errorCode}` | Visible en Release |
| `CheckoutGatewayWebView.kt` | 169–194 | Botón flotante `"Ver credenciales de prueba Flow Chile"` → `FlowTestCardsBottomSheet` | Visible en Release |
| `FlowTestCredentials.kt` | 16–29 | Tarjeta `4051885600446623`, RUT `11111111-1`, clave `123` | Visible en Release |
| `CartSummaryCard.kt` | 42–65 | `CartCapa8Banner` (nombre interno `capa8`) | Visible en Release |

### B. Auth, Splash y Escáner (`features/auth/`, `features/splash/`, `features/scanner/`)
| Archivo | Línea(s) | Elemento / Texto | Visibilidad |
| :--- | :--- | :--- | :--- |
| `AuthScreen.kt` | 108, 260, 262 | `"Nombre completo (Sintético)"`, `"Continuar como invitado (Modo Laboratorio)"`, `AuthLabSimulationBar` | Visible en Release |
| `AuthFormComponents.kt` | 100, 144–156 | Consentimiento sintético y botones `"Estado Normal"`, `"Demora API"`, `"Error 504"` | Visible en Release |
| `AuthModels.kt` | 55, 61 | `email = "f.campos@museos.cl"`, `acceptedSyntheticLaw = true` | Visible en Release |
| `AuthViewModel.kt` | 185–200, 233–270 | Códigos `HTTP ... · AUTH_ERROR`, `resolveOfflineRoleByEmail`, `onSimulatedDelay/Error` | Visible en Release |
| `SplashSampleData.kt` / `strings.xml` | 19 / L45 | `"Sincronizando catálogo sintético..."`, `"Entorno de laboratorio · Datos sintéticos Ley 21.719"` | Visible en Release |
| `BarcodeScannerDialog.kt` | 82, 223, 244–249, 312, 350–367 | `"Modo Laboratorio"`, `"Google Lens: Auto-detección activa"`, `ScannerLabModePanel` | Visible en Release |
| `HeritageQrResultDialog.kt` | 116–134 | Botón `"Ver JSON estructurado"` y visor `rawJson` | Visible en Release |

### C. Catálogo, Inicio, Podcast, Envío, Pedidos y Ajustes
| Archivo | Línea(s) | Elemento / Texto | Visibilidad |
| :--- | :--- | :--- | :--- |
| `CatalogSampleData.kt` | 110 | `"Publicaciones DSY1105"` | Visible en Release |
| `FilterFullScreenDialog.kt` | 102 | `"Modalidad y Flete (Regla Capa 8)"` | Visible en Release |
| `ItemDetailSpecsAndBanner.kt` | 57, 59 | `"Formato Digital (Capa 8)"`, `"Despacho a calcular (Capa 8)"` | Visible en Release |
| `HomeSampleData.kt` | 79–111 | `activeOrder` mock (`#2026-04`) y 3 vistos recientes iniciales | Visible en Release |
| `PodcastModels.kt` / `PodcastScreen.kt` | 21–58 / 196, 210 | Episodios estáticos y barra de progreso simulada (`0.42f` / `"13:24"`) | Visible en Release |
| `ShippingScreen.kt` | 49–56, 96, 158 | Chips `ShippingLabScenario` (`EC-SHIP-01`, `EC-SHIP-05`, `"Demora API"`, `"Error API"`) | Visible en Release |
| `OrdersRoute.kt` / `OrdersScreen.kt` | 41 / 78–103, 231 | Toggle mockup (`BuildConfig.DEBUG` ✅), texto `"(Caché Room)"` (Visible ❌) | Mixto |
| `SettingsScreen.kt` | 129–158, 167–175 | `"Herramientas Docentes"`, `"Rúbrica US-11..13"`, `"Estado de Backend y Base de Datos"`, `"Restablecer Datos Locales de Prueba"`, `SettingsDebugCard` (`BuildConfig.DEBUG` ✅) | Mixto |
| `AboutAppDialog.kt` / `PrivacyPolicyDialog.kt` / `SyncCacheDialog.kt` | Varios | `"DSY1105-CITT"`, `"Room SQLite"`, `"datos 100% sintéticos"` | Visible en Release |
| `DebugSimulationDialog.kt` | 39–152 | Panel QA `SIM_01..03` (disparado solo desde `SettingsDebugCard`) | `BuildConfig.DEBUG` ✅ |

### D. Core y Persistencia (`core/`, `data/`)
- `GlobalCrashHandler.kt:23-39`: captura crashes globales y guarda `lastHandledError`.
- `UserSessionStore.kt:18-44`: defaults de `Dra. Fernanda Campos` (`f.campos@museos.cl`) y dirección de prueba.
- `MuseoDatabase.kt:44`: `.fallbackToDestructiveMigration()` (recrea BD local ante cambios de esquema).
- `NetworkError.kt:31-39`: expone `(Error $code)` en mensajes de usuario.

---

## 3. Inventario en Backend (`backend/`)

- **`IdentityController.java`:**
  - L88–90: contraseñas maestras fallback `"Admin2026!"` y `"Ibero2026!"` en `login`.
  - L144, L283: contraseña por defecto `"Ibero2026!"` si llega vacía.
  - L224–226: fallback `"maria.gonzalez@email.com"` en `getProfile`.
  - L69–73, L121–125: mensajes HTTP con detalle técnico (`dbEx.getMessage()`, `MySQL iberomuseos_db en localhost:3306`).
- **`JwtService.java:36`:** secreto JWT por defecto hardcodeado (`CremeCo_Pasteleria_JWT_Secret_Key_2026_HS256_Secure!`).
- **`FlowPaymentController.java:79-83`:** endpoint público `GET /diagnostics` sin autenticación.
- **`FlowSimulatorPageController.java:17-67`:** rutas HTML de simulador `/pago/flow-gateway`, `/pago/exito`, `/pago/error`.
- **`FlowClientService.java` / `FlowPaymentService.java`:** `strict-real-mode: false` por defecto, `LOCAL_SIMULATOR`, tokens `flow_sand_*`, `resolveSafeFlowEmail` (`matiasretamalbarrera.45@gmail.com`) y `diagnosticReason` en `PaymentCreateResponse`.
- **`api-gateway/application.yml:16-27, 47`:** CORS abierto `*`, ruta `/pago/**`.
- **Seeders y perfiles:** `IdentityDataSeeder`, `CatalogDataSeeder`, `OrderDataSeeder`, perfil `h2` en memoria y Swagger UI (`/swagger-ui.html`) habilitado en los 4 servicios.
