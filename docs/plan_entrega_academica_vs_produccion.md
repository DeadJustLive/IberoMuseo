<!-- @pca:start
@id(docs.plan_entrega_vs_produccion)
@kind(doc)
@limit(lines: 200)
@desc(Clasificación en 3 bloques: Calidad Arquitectura/Código, Esencial Entrega Académica y Pendientes Pre-Producción)
@pca:end -->
# Planificación: Calidad de Código, Entrega Académica y Paso a Producción

**Fecha:** 2026-11-22  
**Principio rector:** Mejorar la calidad técnica y asegurar una entrega académica impecable **sin** introducir restricciones de seguridad que bloqueen las pruebas locales, el perfil `h2`, el simulador Flow o la evaluación docente. Todo lo bloqueante para producción queda formalmente documentado en la Sección 3.

---

## 1. Calidad de Arquitectura y Calidad de Código (Seguro aplicar ahora)

1. **Desacoplar `Context` de `CheckoutViewModel.kt`:** Reemplazar `confirmPayment(context)` / `onGatewayPaymentCompleted(context)` por un evento de un solo uso (`SharedFlow`/`Channel`) consumido desde `CheckoutRoute.kt` para disparar `MuseoNotificationHelper`.
2. **Reducir archivos sobre `@limit` (17 archivos en `IberoMuseos/`):**
   - Extraer mapeadores/constructores de DTO fuera de `CatalogViewModel.kt` (`222/130`) y `CheckoutViewModel.kt` (`287/175`).
   - Extraer la lógica de cámara/decodificación de `BarcodeScannerDialog.kt` (`417` líneas) a un `ScannerViewModel`.
   - Separar `CartSessionStore` y `OfflineFirstSyncManager` en archivos independientes.
3. **Capas y DTOs en Backend (`backend/`):**
   - Extraer `IdentityService` desde `IdentityController.java` (`384` líneas) y `OrderService` desde `OrderController.java`.
   - Reemplazar exposición directa de entidades JPA (`ProductEntity`, `MuseumEntity`, `OrderEntity`) y `Map<String, ...>` por DTOs tipados (`@Valid`), y en `IberoMuseosApiService.kt` eliminar `Map<String, Any>`.
   - Reemplazar `count() + 1` en `OrderController.java:80` para `trackingCode` por secuencia o sufijo único.
4. **Higiene de Gobernanza PCA / FIDA:**
   - Registrar `NetworkClient.kt`, `BackendDtos.kt` e `IberoMuseosApiService.kt` en `tools/pca.config.json`.
   - Completar `fida_opl.py bootstrap` en los 22 archivos pendientes de `backend/`.
5. **Calidad de Navegación y UI:**
   - Habilitar `saveState = true` / `restoreState = true` en pestañas top-level de `MuseoShell.kt:295`.
   - Unificar un solo `SnackbarHost` en `MuseoShell.kt` (evitando duplicado en `CartScreen.kt`).
   - Corregir líneas sueltas 72–73 en `docs/cicatrices_guerra.md` y fila duplicada `T09-04` en `docs/estado_proyecto.md`.

---

## 2. Esencial para la Entrega Académica (Sin romper pruebas locales/docentes)

1. **Integridad funcional del flujo principal:**
   - Garantizar que **Login/Registro → Inicio → Catálogo (imágenes + filtros) → Carrito (descuentos por rol) → Checkout WebView (tarjetas prueba Chile) → Mis Cursos/Compras → Mis Pedidos** funcione 100% tanto con backend Docker/H2 como en fallback offline.
2. **Validación mínima de credenciales sin romper el demo:**
   - Corregir el bug de `IdentityController.java:93` que permite login con `password` vacío `""` o `null` (manteniendo `Ibero2026!` para las cuentas semilla mientras dure la demo académica).
   - Configurar timeouts explícitos (5s/10s) en `RestTemplate` de `FlowClientService.java:32` para evitar cuelgues si `sandbox.flow.cl` no responde.
3. **Pruebas y verificación reproducibles:**
   - Asegurar que toda la suite unitaria Android (`.\gradlew.bat testDebugUnitTest`) y `service-payment-flow` (`mvn test`) pasen al 100%.
   - Mantener activos para la evaluación de rúbrica: perfil `h2`, `start-backend.bat`, simulador Flow (`/pago/flow-gateway`), tarjetas de prueba, `SettingsDebugCard`, `ShippingLabScenario` (`US-11..13`), `AuthLabSimulationBar` y `ScannerLabModePanel`.
4. **i18n y consistencia visual:**
   - Verificar que `AppTranslations` / `strings.xml` no muestren errores visuales ni textos cortados en las pantallas evaluadas.

---

## 3. Pendientes Documentados para Paso a Producción (NO aplicar en etapa académica)

> **Importante:** Estos ítems se dejan fuera de la entrega académica intencionalmente para no impedir las pruebas en laboratorio (`h2`, `10.0.2.2`, `adb reverse`, simulador Flow y evaluación docente), pero son **bloqueantes antes de publicar en Play Store o servidor productivo**:

1. **Autenticación y Secretos (`backend/service-identity` & `api-gateway`):**
   - Eliminar el backdoor de contraseñas maestras (`"Admin2026!"` / `"Ibero2026!"` en `IdentityController.java:88-90`).
   - Eliminar el secreto JWT hardcodeado en `JwtService.java:36` y exigir `JWT_SECRET` (mín. 256 bits) por variable de entorno.
   - Activar validación JWT + `@PreAuthorize` / RBAC en `/users/**`, `/profile`, `/orders/**` y `/payments/**` (eliminando el fallback `"maria.gonzalez@email.com"` y enviando `Authorization: Bearer` desde `NetworkClient.kt`).
   - En `/auth/register`, asignar siempre `GENERAL` (0% dcto) y requerir aprobación administrativa para roles con descuento (`STUDENT`, `RESEARCHER`, `INSTITUTION`).
   - Restringir CORS en `api-gateway/application.yml` a orígenes permitidos y agregar rate limiting.
2. **Pasarela de Pagos Real (`backend/service-payment-flow` & `Checkout`):**
   - Establecer `FLOW_STRICT_REAL_MODE=true`, desactivar `LOCAL_SIMULATOR` y retirar `FlowSimulatorPageController` (`/pago/**`) y `GET /diagnostics`.
   - Prohibir que `GET /status/{token}` mute estado a `completed` (`FlowPaymentService.java:281-285`).
   - Validar firma HMAC con `MessageDigest.isEqual` en `FlowWebhookController`, validar `amount` contra `service-order` y confirmar estado real en backend antes de emitir `Confirmed` en `CheckoutGatewayWebView.kt`.
   - Rotar `FLOW_API_KEY` y `FLOW_SECRET_KEY` reales de `backend/.env` y retirar `matiasretamalbarrera.45@gmail.com` como fallback.
3. **Seguridad en Dispositivo Android (`IberoMuseos/`):**
   - Migrar `UserSessionStore.kt` a `EncryptedSharedPreferences` y establecer `android:allowBackup="false"` en `AndroidManifest.xml`.
   - Eliminar tráfico cleartext (`http://`) de `network_security_config.xml` en builds `release` (solo HTTPS).
   - Reemplazar `.fallbackToDestructiveMigration()` en `MuseoDatabase.kt` por `Migration` explícitas.
   - Limpiar defaults de PII (`Dra. Fernanda Campos`, `f.campos@museos.cl`) y evitar que `clearSession(asGuest = true)` marque `isAuthenticated = true`.
4. **Limpieza de UI QA y DevOps Productivo:**
   - Ocultar bajo `BuildConfig.DEBUG` (o retirar) `AuthLabSimulationBar`, switch 504 en Checkout, `Idempotency-Key`/`UUID:` en pantalla, `FlowTestCardsBottomSheet`, `ShippingLabScenario`, `ScannerLabModePanel`, `"Herramientas Docentes"`, `"Estado de Backend y Base de Datos"` y textos `"DSY1105"` / `"Capa 8"` / `"Sintético"`.
   - Desactivar Swagger UI público, eliminar perfil `h2` de runtime productivo, usar `Dockerfile` multi-stage JDK 17 con `spring-boot-starter-actuator` y configurar CI/CD (`.github/workflows/`).
