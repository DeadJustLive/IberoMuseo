# Ticket T-ADMIN-01 — Ecosistema Híbrido de Roles, Panel Administrativo y Seguridad de Sesión

## Metadatos
- **Tipo:** feat / architecture / security
- **Fase / Sprint:** Post-Entrega / Evolución Ecosistema Interno
- **Rama sugerida:** `feat/T-ADMIN-01-admin-role-requests`
- **Prioridad:** alta (base de gestión interna; maquetado listo, implementación completa tras entrega académica)
- **Relación PCA:** `docs.arquitectura_roles_admin`, `feature.admin.*`, `feature.auth.presentation.autofill`, `T-PROD-01`

## Contexto
Eliminar la autoasignación libre de roles en el registro público y habilitar un modelo híbrido:
1. Registro estándar con rol base + solicitud opcional de rol institucional.
2. Cuentas `ADMIN` / `SUPERVISOR` aprovisionadas directamente que acceden a una nueva opción de navegación y paneles exclusivos en `HomeScreen` para aprobar/rechazar solicitudes con registro de auditoría completo (quién, cuándo, dónde y a quién).
3. Validación estricta de token con expiración corta/refresh periódico y prohibición de uso offline para módulos administrativos.
4. Ayuda temporal en Login (`AuthPresentationAutofillCard`) para rellenar credenciales válidas de prueba durante la presentación, sin omitir ninguna validación de seguridad.

## Convenciones aplicables
- `CONV-UI-01`, `CONV-UI-02`, `CONV-ERR-01`, `CONV-SEG-01`, `KOT-SEC-03`

## Alcance (Qué SÍ / Qué NO)
- **SÍ (Fase Maquetado — actual):**
  - Documentar arquitectura y flujo completo en `docs/arquitectura_roles_admin.md`.
  - Crear estructura limpia bajo `features/admin/` (`model/`, `ui/`, `ui/components/`, `viewmodel/`) con anotaciones `@Immutable`, estados de seguridad explícitos y componentes de feedback visual.
  - Crear `AuthPresentationAutofillCard.kt` en `features/auth/ui/components/` para rellenar credenciales válidas por tipo de cuenta sin bypass.
- **SÍ (Fase Implementación — siguiente sprint):**
  - Conectar `service-identity` con `RoleRequestEntity`, `RoleAuditLogEntity` y refresh de JWT con TTL corto.
  - Conectar `MuseoShell` (destino condicional para `ADMIN`/`SUPERVISOR`) y `HomeScreen` (`HomeAdminOverviewPanel` no destructivo).
  - Conectar `AuthPresentationAutofillCard` en `AuthScreen` solo bajo `AuthMode.LOGIN` y `BuildConfig.DEBUG`.
- **NO:**
  - No romper ni ocultar los paneles existentes de `HomeScreen` para visitantes/estudiantes.
  - No permitir caché offline ni mutaciones locales de Room para aprobar/rechazar solicitudes de rol.

## Criterios de aceptación
- [ ] Registro público asigna siempre rol base; las solicitudes quedan en estado `PENDING`.
- [ ] Aprobación/rechazo por `ADMIN`/`SUPERVISOR` registra `supervisorId`, `decidedAtUtc`, origen y motivo.
- [ ] Paneles admin bloquean acciones cuando `isOnline == false` o el token expiró sin refresh válido.
- [ ] El botón de ayuda temporal en Login solo rellena texto en email/password y pasa por `AuthViewModel.onSubmit()`.

## Casos límite (Edge Cases)
- Supervisor intenta aprobar solicitud con token expirado: UI transiciona a `SessionExpired` y exige revalidación.
- Dispositivo pierde red con la bandeja abierta: UI transiciona a `OfflineLocked` y deshabilita botones de decisión.
- Doble tap en Aprobar/Rechazar: acción protegida por `isSubmitting` (idempotencia / `CMP-EVT-01`).

## Definition of Done
- [ ] `python tools\pca_annotator.py check --strict` pasa con 0 errores y 0 advertencias.
- [ ] Compilación Android (`assembleDebug`) sin errores.
- [ ] `docs/estado_proyecto.md` actualizado.
