<!-- @pca:start
@id(docs.arquitectura_roles_admin)
@kind(doc)
@relates(docs.estado_proyecto, feature.admin.viewmodel, feature.admin.screen, feature.auth.presentation.autofill)
@desc(Arquitectura y maquetado del ecosistema hibrido de roles, aprobacion administrativa, auditoria, tokens de vida corta y bloqueo offline)
@pca:end -->
# Arquitectura — Ecosistema Híbrido de Roles, Supervisión y Seguridad de Sesión

## 1. Propósito
Convertir la gestión de roles en una base real para el ecosistema interno de la organización, combinando:
1. **Registro público seguro:** toda cuenta nueva nace con rol base (`GENERAL` / Visitante). Si declara afiliación institucional, genera una **solicitud de rol** (`PENDING`) en lugar de autoasignarse privilegios.
2. **Aprovisionamiento directo:** cuentas internas (`ADMIN`, `SUPERVISOR`) se crean únicamente desde administración/seeder, nunca desde el registro público.
3. **Paneles exclusivos sin romper lo existente:** `HomeScreen` y `MuseoShell` conservan intacta la experiencia actual y agregan paneles/accesos administrativos de forma condicional cuando existe sesión verificada online con rol administrativo.
4. **Cero acceso offline y tokens de vida corta:** las vistas administrativas requieren conectividad en vivo y revalidación/refresh periódico del token.
5. **Ayuda temporal de presentación en Login:** selector rápido que **solo rellena** correo y contraseña válidos en el formulario de `AuthScreen` (`AuthMode.LOGIN`) sin saltar validaciones ni autenticación.

---

## 2. Mapa de Estructura y Conexiones

### Android (`IberoMuseos/app/src/main/java/cl/duoc/iberomuseos/`)
```text
features/
├── auth/
│   └── ui/
│       ├── AuthScreen.kt                        (integra AuthPresentationAutofillCard solo en LOGIN)
│       └── components/
│           └── AuthPresentationAutofillCard.kt  [NUEVO - MAQUETADO] Rellena credenciales demo sin bypass
├── admin/                                       [NUEVO MÓDULO - MAQUETADO]
│   ├── model/
│   │   └── RoleRequestModels.kt                 Modelos @Immutable: RoleRequestItem, RoleAuditEntry, AdminSessionSecurityState
│   ├── ui/
│   │   ├── AdminRequestsUiState.kt              Estados explícitos: VerifyingSession, OfflineLocked, SessionExpired, Ready, Error
│   │   ├── AdminRequestsScreen.kt               Bandeja de solicitudes + trazabilidad de auditoría
│   │   └── components/
│   │       ├── AdminSecurityStatusBanner.kt     Feedback visual de seguridad (token TTL, online-only, bloqueo offline)
│   │       └── HomeAdminOverviewPanel.kt        Panel compacto para inyectar en HomeScreen solo a ADMIN/SUPERVISOR
│   └── viewmodel/
│       └── AdminRequestsViewModel.kt            Guardia online + single-flight refresh de token + carga perezosa
├── home/
│   └── ui/HomeScreen.kt                         (Conecta HomeAdminOverviewPanel al final/inicio sin alterar paneles existentes)
└── shell/
    └── ui/MuseoShell.kt                         (Agrega destino condicional ADMIN_REQUESTS solo si rol y token están vigentes)
```

### Backend (`backend/service-identity/` & `backend/api-gateway/` — Blueprint T-ADMIN-01)
```text
service-identity/
├── model/
│   ├── RoleRequestEntity.java       (id, requesterUserId, requestedRole, evidenceText, status, createdAtUtc)
│   └── RoleAuditLogEntity.java      (id, requestId, targetUserId, assignedRole, decision, supervisorId, decidedAtUtc, sourceIp, channel, reason)
├── controller/
│   ├── RoleRequestController.java   (POST /auth/role-requests, GET /admin/role-requests, POST /admin/role-requests/{id}/decision)
│   └── TokenRefreshController.java  (POST /auth/token/refresh, GET /auth/token/verify)
└── service/
    └── RoleGovernanceService.java   (valida permisos ADMIN/SUPERVISOR desde JWT, registra auditoría atómica)
```

---

## 3. Flujo de Conexión y Seguridad

```mermaid
flowchart LR
    U[Usuario / Supervisor] --> L[AuthScreen + PresentationAutofill]
    L -->|Credenciales válidas| GW[API Gateway /auth/login]
    GW -->|Access Token TTL corto + Refresh| SS[UserSessionStore]
    SS -->|Rol GENERAL/STUDENT/etc.| H1[HomeScreen estándar]
    SS -->|Rol ADMIN/SUPERVISOR| G{Guardia Online + Token Vigente?}
    G -->|Sí| H2[HomeScreen + HomeAdminOverviewPanel]
    G -->|Sí| NAV[MuseoShell -> AdminRequestsScreen]
    G -->|Offline| LOCK[OfflineLocked Banner + Bloqueo de acciones]
    G -->|Token Expirado| EXP[SessionExpired -> Re-verificar / Re-login]
    NAV -->|Aprobar / Rechazar| AUD[(RoleAuditLog: Quién, Cuándo, Dónde, A quién)]
```

---

## 4. Optimización y Feedback Visual de Seguridad

### Eficiencia (Performance)
- **Carga perezosa condicional:** `AdminRequestsViewModel` y los endpoints de supervisión no se consultan ni se instancian para usuarios no administrativos.
- **Modelos `@Immutable`:** `RoleRequestItem`, `RoleAuditEntry` y `AdminSessionSecurityState` evitan recomposiciones innecesarias en listas `LazyColumn`.
- **Single-flight token refresh:** si múltiples acciones coinciden cerca de la expiración, una sola corrutina refresca el token y comparte el resultado.
- **Sin polling en background:** el estado de vigencia del token se evalúa al entrar al panel o al ejecutar una acción crítica, no mediante bucles activos cuando la app está inactiva.

### Feedback Visual que Genera Seguridad
- **Indicador de sesión verificada:** chip/banner visible con estado `"Sesión verificada en línea"` y tiempo restante del token (`TTL`).
- **Bloqueo explícito sin conexión:** cuando no hay red, la pantalla muestra `OfflineLocked` (candado + explicación clara de política de seguridad) en lugar de fallar en silencio o mostrar datos cacheados modificables.
- **Confirmación con trazabilidad:** cada aprobación/rechazo refleja quién autorizó la operación, fecha/hora UTC y motivo registrado.
- **Autofill transparente en Login:** `AuthPresentationAutofillCard` indica claramente que solo completa los campos del formulario para agilizar la demostración, manteniendo intacto el flujo de validación y autenticación.
