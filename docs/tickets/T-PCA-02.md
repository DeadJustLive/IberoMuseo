# Ticket T-PCA-02 — Esencial para Entrega Académica (Estabilidad E2E sin Bloquear Laboratorio)

## Metadatos
- **Tipo:** fix / test
- **Fase / Sprint:** F4 · Validación Académica
- **Rama sugerida:** `fix/T-PCA-02-entrega-academica`
- **Prioridad:** alta

## Contexto
Asegurar que el flujo completo (App Android + Microservicios Docker/H2 + Pasarela Flow WebView) funcione de forma estable para la demostración y rúbrica académica, corrigiendo fallos puntuales sin introducir restricciones de seguridad que bloqueen las pruebas locales (`h2`, `Ibero2026!`, simulador Flow, tarjetas prueba, paneles docentes).

## Convenciones aplicables
- `CONV-ERR-01`, `KOT-ERR-02`, `RNF-02`, `RNF-03`

## Alcance (Qué SÍ / Qué NO)
- **SÍ:**
  - Impedir login con `password` nulo o vacío `""` en `IdentityController.java:93` (conservando `Ibero2026!` para las cuentas semilla de demo).
  - Configurar `connectTimeout` (5s) y `readTimeout` (10s) en `RestTemplate` de `FlowClientService.java`.
  - Corregir formato menor en `docs/cicatrices_guerra.md` (líneas 72–73) y duplicado `T09-04` en `docs/estado_proyecto.md`.
  - Validar suites unitarias (`testDebugUnitTest` y `service-payment-flow` `mvn test`) y flujo E2E completo.
- **NO:** No eliminar perfil `h2`, simulador `/pago/flow-gateway`, `AuthLabSimulationBar`, `ShippingLabScenario`, `SettingsDebugCard` ni `FlowTestCardsBottomSheet`.

## Criterios de aceptación
- [ ] Login con contraseña vacía devuelve `HTTP 401` y no emite JWT.
- [ ] `FlowClientService` tiene timeouts explícitos y no bloquea hilos ante caída de `sandbox.flow.cl`.
- [ ] Suite JUnit Android y tests de `service-payment-flow` pasan al 100%.

## Casos límite (Edge Cases)
- `sandbox.flow.cl` inaccesible o sin internet → cae al simulador local `/pago/flow-gateway` dentro del timeout.

## Definition of Done
- [ ] Criterios de aceptación cumplidos.
- [ ] `docs/estado_proyecto.md` actualizado.
- [ ] Commit propuesto al alumno.
