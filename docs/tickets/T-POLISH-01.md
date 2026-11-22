# Ticket T-POLISH-01 — Pulido UX, Refresh Token Real y Cobertura de Tests

## Metadatos
- **Tipo:** fix / ux / test
- **Fase / Sprint:** F4 · Validación y Presentación
- **Rama sugerida:** `fix/T-POLISH-01-demo-polish`
- **Prioridad:** alta

## Contexto
Resolver las mejoras priorizadas por el Consejo de 4 revisores para asegurar una presentación fluida y cobertura de pruebas unitarias sobre la nueva lógica administrativa.

## Alcance
- UX de registro híbrido: aviso previo en `AuthScreen` (Registro) y estado visible `pendingRequestedRole` en `UserSessionStore` / `HomeScreen`.
- Persistencia de `refreshToken` en `UserSessionStore` + uso real en `AdminRequestsViewModel` + ticker TTL de 1s en `AdminSecurityStatusBanner` + filtro `Pendientes / Todas` en `AdminRequestsScreen` + recarga `ON_RESUME` en `HomeRoute`.
- `BackHandler` y manejo de error en `CheckoutGatewayWebView`; `verticalScroll` en `CourseClassroomDialog` y pista `"Ver pedido →"` en `MyLibraryScreen`.
- Tests unitarios: `AdminRequestsViewModelTest.kt` (Android) y `RoleRequestServiceTest.java` (`service-identity`).
