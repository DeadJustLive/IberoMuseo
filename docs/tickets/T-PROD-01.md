# Ticket T-PROD-01 — Hardening y Limpieza Pre-Producción (Post-Entrega Académica)

## Metadatos
- **Tipo:** feat / security / chore
- **Fase / Sprint:** Post-F5 · Paso a Producción
- **Rama sugerida:** `release/T-PROD-01-hardening-produccion`
- **Prioridad:** bloqueante para producción (diferido durante etapa académica)

## Contexto
Consolidar todos los requisitos de seguridad, privacidad y limpieza de UI identificados en `docs/auditoria_elementos_desarrollo.md`, `docs/evaluacion_integral_consejo.md` y `docs/plan_entrega_academica_vs_produccion.md` que intencionalmente no se aplican durante la evaluación docente para no bloquear el entorno de pruebas.

## Convenciones aplicables
- `CONV-SEG-01`, `KOT-SEC-03`, `RNF-03`

## Alcance (Qué SÍ / Qué NO)
- **SÍ:**
  - **Backend Auth/Gateway:** eliminar `"Admin2026!"`/`"Ibero2026!"` de `IdentityController.java`, exigir `JWT_SECRET` por entorno (sin fallback en `JwtService.java`), activar filtro JWT + RBAC en Gateway/servicios, forzar `rol = GENERAL` en `/auth/register`, restringir CORS y rate-limit.
  - **Pasarela Flow:** `FLOW_STRICT_REAL_MODE=true`, retirar `/pago/*` y `/diagnostics`, prohibir mutación en `GET /status/{token}`, validar firma HMAC con `MessageDigest.isEqual` + monto en webhook, y rotar claves `.env`.
  - **Android Seguridad:** `EncryptedSharedPreferences` en `UserSessionStore.kt`, `android:allowBackup="false"`, solo HTTPS en `network_security_config.xml` release, `Migration` explícitas en `MuseoDatabase.kt` y `Authorization: Bearer` en `NetworkClient.kt`.
  - **Limpieza QA UI & DevOps:** retirar o proteger con `BuildConfig.DEBUG` `AuthLabSimulationBar`, `AuthPresentationAutofillCard` (relleno temporal de presentación en Login), switch 504, `UUID:`/`EC-04`, `FlowTestCardsBottomSheet`, `ShippingLabScenario`, `ScannerLabModePanel`, textos `"DSY1105"`/`"Capa 8"`/`"Sintético"`, desactivar Swagger/H2 en prod y agregar Actuator + CI/CD.
  - **Gobernanza de Roles (`T-ADMIN-01`):** completar la transición del flujo híbrido de solicitudes de rol, auditoría inmutable y tokens de vida corta con bloqueo offline para módulos administrativos.
- **NO:** No ejecutar este ticket antes de completar la evaluación académica sin autorización explícita.

## Criterios de aceptación
- [ ] 0 endpoints administrativos/perfil/órdenes/pagos accesibles sin JWT válido.
- [ ] `GET /status/{token}` estrictamente de solo lectura y webhook Flow verificado criptográficamente.
- [ ] Build `release` sin textos de laboratorio, credenciales de prueba ni tráfico HTTP plano.

## Casos límite (Edge Cases)
- Token JWT expirado (`401`) debe limpiar sesión y redirigir a `Auth`.
- Actualización de versión de BD Room debe migrar datos sin pérdida.

## Definition of Done
- [ ] Auditoría de seguridad aprobada sin riesgos P0/P1.
- [ ] `docs/estado_proyecto.md` actualizado.
- [ ] Commit propuesto.
