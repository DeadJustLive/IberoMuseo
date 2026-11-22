<!-- @pca:start
@id(docs.evaluacion_consejo)
@kind(doc)
@limit(lines: 200)
@desc(Evaluación integral del consejo de 4 especialistas: Arquitectura, UX/Producto, Seguridad/Resiliencia y QA/DevOps)
@pca:end -->
# Evaluación Integral del Proyecto `IberoMuseo` (Consejo de 4 Especialistas)

**Fecha:** 2026-11-22  
**Alcance evaluado:** App Android (`IberoMuseos/`), Microservicios Spring Boot (`backend/`), Gobernanza (`tools/`, `fida-kit/`) y Documentación (`docs/`).

---

## 1. Tablero Global de Puntajes

| Perspectiva | Promedio | Diagnóstico Resumido |
| :--- | :---: | :--- |
| **1. Arquitectura de Software** | **6.8 / 10** | MVVM/UDF bien estructurado por features; deuda en `@limit` (17 archivos), singletons `object` sin DI y entidades JPA expuestas en REST. |
| **2. UX, Producto & Flujo E2E** | **7.4 / 10** | Recorrido completo (Compra → Flow WebView → Biblioteca/Aula) y gran accesibilidad TalkBack; penalizado por jerga QA/académica visible en Release. |
| **3. Seguridad, Resiliencia & Datos** | **2.8 / 10** | **Riesgo crítico para producción:** bypass/backdoors en `IdentityController`, JWT secret por defecto, mutación por `GET` en Flow, secretos en `.env` y `SharedPreferences` sin cifrar. |
| **4. QA, DevOps & Mantenibilidad** | **6.8 / 10** | Documentación y `pca_annotator` sobresalientes (16/16 selftest, 0 FK rotas); faltan tests en 4/5 microservicios, `androidTest`, Actuator y CI/CD. |
| **Promedio Consolidado** | **5.95 / 10** | **Muy sólido como prototipo académico/demo funcional; requiere cierre P0 de seguridad y limpieza de QA antes de producción real.** |

---

## 2. Criterios y Puntajes por Especialidad

### A. Arquitectura de Software (`6.8 / 10`)
1. **Separación MVVM / UDF (`7.5/10`):** `*Route`/`*Screen`/`*UiState` limpios y `ShippingCalculatorService` puro; pero `CheckoutViewModel` recibe `Context` (L110, L230), `BarcodeScannerDialog.kt` (417 líneas) mezcla cámara/permisos/lógica y `MuseoShell.kt:93` llama a `MuseoDatabase` directo.
2. **Modularidad y `@limit` (`6.5/10`):** 5 microservicios bien separados, pero **17 archivos Kotlin sobre `@limit`** (`CheckoutViewModel` 287/175, `MuseoShell` 283/200, `CatalogViewModel` 222/130) y `IdentityController.java` de 384 líneas sin capa `*Service`.
3. **Desacoplamiento y DI (`6.0/10`):** Fuerte acoplamiento a `object` singletons (`UserSessionStore`, `CartSessionStore`, `CatalogSampleData`, `OrdersSampleData`) sin contenedor DI (`AppContainer`/Hilt).
4. **Contratos DTO y Errores (`6.5/10`):** Pagos Flow bien tipados con `@Valid`, pero `CatalogController`, `MuseumAndShippingController` y `OrderController` exponen entidades JPA directamente y `IdentityController` usa `Map<String, ...>`.
5. **Gobernanza PCA/FIDA (`7.5/10`):** Android/Docs con 211 nodos y 0 FK rotas; `backend/` tiene 22 archivos pendientes de `bootstrap` y `NetworkClient.kt`/`BackendDtos.kt`/`IberoMuseosApiService.kt` no están en `pca.config.json`.

### B. UX, Producto & Flujo End-to-End (`7.4 / 10`)
1. **Fluidez E2E (`7.5/10`):** Flujo completo hasta `MyLibraryScreen` + `CourseClassroomDialog`; fricciones en `saveState = false` al cambiar tabs (`MuseoShell.kt:295`), ícono de carrito duplicado en TopBar y `ShippingScreen` desconectado del flujo de compra.
2. **Feedback Visual y Prevención (`8.5/10`):** 4 estados (`Loading`/`Empty`/`Error`/`Success`), Lottie, validaciones inline y deshacer en carrito; `SnackbarHost` duplicado (arriba en Shell, abajo en Cart) y `PodcastScreen` con progreso simulado.
3. **Estética M3 Dark-Only, i18n y Accesibilidad (`8.5/10`):** Paleta coherente WCAG AA y excelente soporte `TalkBack`; i18n incompleto (textos nuevos hardcodeados en español).
4. **Offline-First (`8.5/10`):** `ConnectivityObserver` + Room + auto-sincronización muy bien logrados; el modal `OfflineAlertDialog` automático puede interrumpir al usuario en formularios y `MuseoDatabase` usa `.fallbackToDestructiveMigration()`.
5. **Madurez de Textos / Release (`4.0/10`):** Textos técnicos y controles QA aún visibles en Release (`Idempotency-Key (EC-04)`, `UUID:`, switch 504, `FlowTestCardsBottomSheet`, `AuthLabSimulationBar`, `Modo Laboratorio`, `Regla Capa 8`, `DSY1105`, `Herramientas Docentes`).

### C. Seguridad, Resiliencia & Datos (`2.8 / 10` — Bloqueante para Producción)
1. **Secretos, Criptografía y JWT (`2/10`):** Secreto JWT hardcodeado en `JwtService.java:36`, claves sandbox reales en `backend/.env`, `MessageDigest.isEqual` ausente en `FlowSignatureService.java:59`.
2. **Autenticación y RBAC (`1/10`):** Login sin password si llega vacío (`IdentityController.java:93`), contraseñas maestras `"Admin2026!"`/`"Ibero2026!"` (L88–90), auto-asignación de roles con descuento en `/register`, `/users/**` y `/profile` sin JWT/RBAC (IDOR), Gateway sin filtro JWT y Android sin `Authorization: Bearer`.
3. **Pasarela Flow e Idempotencia (`3/10`):** `GET /status/{token}` muta estado a `completed` para tokens `flow_sand_*` (`FlowPaymentService.java:281-285`), webhook sin validar firma HMAC ni monto, `/refund` y `/diagnostics` públicos, `CheckoutGatewayWebView` confía en `u.contains("/pago/exito")` sin confirmar con backend.
4. **Resiliencia Red/BD (`5/10`):** `RestTemplate` sin timeouts en `FlowClientService.java:32`, `.fallbackToDestructiveMigration()` en Room, `GlobalCrashHandler` captura en Main Thread sin reiniciar/recuperar UI.
5. **Privacidad y Almacenamiento (`3/10`):** JWT y PII en `SharedPreferences` plano (`UserSessionStore.kt`), `android:allowBackup="true"`, PII por defecto precargada y fugas de errores JDBC/MySQL en `IdentityController.java:69-73`.

### D. QA, DevOps & Mantenibilidad (`6.8 / 10`)
1. **Cobertura de Pruebas (`6/10`):** 20 suites JVM en Android (`ShippingCalculatorTest` sobresaliente) y 2 en `service-payment-flow`; **0 tests** en 4/5 microservicios, **0 `androidTest`**, y `jacocoTestReport` excluye clases críticas.
2. **Reproducibilidad (`7/10`):** `start-backend.ps1` muy completo con instaladores portables; `Dockerfile`s no son multi-stage (requieren `mvn package` previo) y mezclan compilación JDK 17 con runtime JRE 21.
3. **Observabilidad (`5/10`):** Sin `spring-boot-starter-actuator` en `pom.xml`, sin `healthcheck` de contenedores en `docker-compose.yml` y sin `X-Request-Id` / rotación de logs.
4. **CI/CD y Gobernanza (`7/10`):** `pca_annotator` al 100% (`16/16` selftest, 0 FK rotas), pero sin `.github/workflows/`, hook `pre-commit` desactivado localmente y sin `detekt`/`ktlint`.
5. **Documentación (`9/10`):** `docs/README.md`, 23 tickets y `cicatrices_guerra.md` ejemplares.

---

## 3. Hoja de Ruta Priorizada

1. **Prioridad P0 (Seguridad — Obligatorio antes de Producción):**
   - Eliminar login sin password y claves maestras en `IdentityController.java`; exigir `JWT_SECRET` por entorno; proteger `/users/**`, `/profile`, `/orders/**` y `/payments/**` con JWT + RBAC en Gateway/servicios y enviar `Bearer` desde `NetworkClient.kt`.
   - Prohibir que `GET /status/{token}` mute pagos; validar firma HMAC (`MessageDigest.isEqual`) y monto en webhooks Flow; confirmar estado real en backend antes de mostrar `Confirmed` en `CheckoutGatewayWebView`.
   - Migrar `UserSessionStore` a `EncryptedSharedPreferences`, poner `android:allowBackup="false"`, limpiar defaults de PII y rotar secretos de `.env`.
2. **Prioridad P1 (Limpieza Release & UX):**
   - Envolver bajo `BuildConfig.DEBUG` todos los elementos QA/UUID/Tarjetas Prueba/Lab identificados en `docs/auditoria_elementos_desarrollo.md` y limpiar copy interno (`Capa 8`, `DSY1105`, `Room SQLite`).
   - Habilitar `saveState/restoreState` en tabs, unificar `SnackbarHost`, centralizar i18n y agregar `Migration` explícitas en Room.
3. **Prioridad P2 (Arquitectura, QA & DevOps):**
   - Añadir `spring-boot-starter-actuator` + healthchecks en `docker-compose.yml`, `Dockerfile` multi-stage JDK 17, tests en `service-identity`/`catalog`/`order`, GitHub Actions CI y refactorizar los ViewModels que exceden `@limit`.
