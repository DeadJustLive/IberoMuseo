<!-- @pca:start
@id(backend.docs.decisions)
@kind(doc)
@limit(lines: 200)
@desc(Registro de decisiones arquitectónicas ADR del backend Spring Boot y su integración móvil)
@pca:end -->
# Decisiones Arquitectónicas — Backend IberoMuseos

**Fecha:** 2026-11-22

---

## ADR-01: Gobernanza Dual (PCA en App Android + FIDA-Kit en Backend)
- **Contexto:** La app Android (`IberoMuseos/`) ya está en fase F3/F4 bajo MVVM por feature con 201 nodos gobernados por `tools/pca_annotator.py`, mientras que `fida-kit` solo valida aduanas en TS/JS y no en Kotlin.
- **Decisión:** Mantener `pca_annotator.py` en `IberoMuseos/` y `docs/`, y configurar `fida-kit` (`backend/fida.config.json`, `backend/.fidaignore`) exclusivamente para los 5 microservicios Java/Spring Boot de `backend/`.

## ADR-02: Orquestador Interactivo con Instaladores Portables y Fallback H2
- **Contexto:** `backend/` no incluye `mvnw.cmd`, requiere JDK 17+ y Maven 3.9+, y en pruebas locales MySQL puede estar apagado o `adb` ausente del `PATH`.
- **Decisión:** Crear `backend/start-backend.bat` + `start-backend.ps1` + `stop-backend.bat` con menú interactivo, descarga portable en `backend/.tools/` (Maven 3.9.9, JDK 17, ADB), verificación de puertos `8080–8084`, fallback automático a `--spring.profiles.active=h2` si MySQL no responde en `3306`, y `adb reverse tcp:8080 tcp:8080` para dispositivos USB.
- **Endpoints de salud:** Los `pom.xml` no incluyen `spring-boot-starter-actuator`, por lo que el polling valida endpoints reales (`/api/v1/identity/roles`, `/api/v1/catalog/version`, `/v3/api-docs`, `/api/v1/payments/flow/diagnostics`).

## ADR-03: Sanitización de Correos y Simulador Navegable en Flow
- **Contexto:** Los usuarios demo usan dominios ficticios (`@museos.cl`, `@iberomuseos.cl`) que Flow Sandbox rechaza, y `LOCAL_SIMULATOR` generaba URLs `/pago/flow-gateway` sin controlador ni ruta en el Gateway.
- **Decisión:**
  - `FlowClientService.resolveSafeFlowEmail()` normaliza dominios ficticios/demo hacia `FLOW_SANDBOX_FALLBACK_EMAIL` (`matiasretamalbarrera.45@gmail.com`).
  - Se agregó `FlowSimulatorPageController` (`/pago/flow-gateway`, `/pago/exito`, `/pago/error`) y el predicado `/pago/**` en `api-gateway` para evitar `404`.
  - Se añadió el producto `MER-001` en `CatalogDataSeeder` para cubrir la categoría `MERCHANDISING`.

## ADR-04: App Android Local-First y Diagnóstico Debug de Microservicios
- **Decisión:** `NetworkClient.kt` lee `BuildConfig.GATEWAY_BASE_URL` (configurable vía `-PbackendUrl=...` o `local.properties`). `CatalogViewModel` carga datos locales de inmediato y solo actualiza en segundo plano si detecta cambios remotos. `SettingsViewModel` + `BackendDiagnosticsDialog` permiten probar en vivo los 4 microservicios desde Ajustes (builds `DEBUG`).

## ADR-05: Orquestación en Contenedores Docker Compose
- **Decisión:** Se incorporó `backend/docker-compose.yml` para levantar los 5 microservicios (`service-identity`, `service-catalog`, `service-order`, `service-payment-flow`, `api-gateway`) sobre la red `iberomuseos-net` usando sus `Dockerfile` existentes. Por defecto arranca con `SPRING_PROFILES_ACTIVE=h2` (demo sin dependencias externas) y soporta `--profile mysql` para levantar MySQL 8 en contenedor. `start-backend.ps1` y `stop-backend.bat` priorizan Docker Compose y conservan el arranque local JVM como respaldo.
