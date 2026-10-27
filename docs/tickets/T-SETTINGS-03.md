# Ticket T-SETTINGS-03 — Acción y Diálogo de Cierre de Sesión con Redirección a Auth

## Metadatos
- **Tipo:** feat
- **Fase / Sprint:** F3 · Sprint 4 (Ajustes y Fortalecimiento UI/UX)
- **Rama sugerida:** `feature/T-SETTINGS-03-logout-dialogo`
- **Prioridad:** alta

## Contexto
Actualmente la pantalla de Configuración y Perfil (`SettingsScreen`) no cuenta con un botón para cerrar la sesión activa. Una vez que el usuario ingresa a la aplicación (`MuseoShell`), queda atrapado en el flujo principal sin posibilidad de cerrar sesión o cambiar de perfil sin reinstalar o forzar cierre.

## Convenciones aplicables
- `CONV-GEN-01` — Código en inglés, UI y etiquetas en español.
- `CONV-UI-01` — Flujo UDF estricto (eventos suben hacia el Shell y raíz).
- `CONV-UI-02` — Diálogo defensivo de confirmación antes de una acción destructiva/de salida.
- `CMP-MOD-01` — Composable desacoplado y reutilizable.

## Alcance (Qué SÍ / Qué NO)
- **SÍ:**
  - Agregar botón "Cerrar sesión" con estilo de advertencia/error (`OutlinedButton` con color `MaterialTheme.colorScheme.error` e icono de salida) en `SettingsScreen`.
  - Crear diálogo de confirmación `LogoutConfirmDialog` antes de cerrar sesión.
  - Añadir callback `onLogout: () -> Unit` en `SettingsActions` y propagarlo a través de `SettingsRoute` y `MuseoShell`.
  - En `IberoMuseosApp.kt`, conectar el evento de logout para navegar a la ruta `auth`, limpiando el backstack (`popUpTo("shell") { inclusive = true }`).
- **NO:**
  - Borrado compulsivo de órdenes o historial en Room (el historial persiste en la base de datos local).

## Criterios de aceptación
- [x] En la pantalla de Ajustes se visualiza el botón "Cerrar sesión".
- [x] Al presionar "Cerrar sesión", se despliega un diálogo emergente solicitando confirmación con opciones "Cancelar" y "Cerrar sesión".
- [x] Al confirmar, la aplicación navega a la pantalla de Login/Registro (`AuthRoute`).
- [x] Presionar el botón Atrás del sistema desde la pantalla de login no regresa al Shell (el backstack queda limpio).

## Archivos afectados (previstos)
| Archivo | @kind | @limit |
| :--- | :--- | :--- |
| `features/settings/ui/components/LogoutConfirmDialog.kt` | component | 80 |
| `features/settings/ui/SettingsScreen.kt` | component | 235 |
| `features/settings/ui/SettingsRoute.kt` | component | 95 |
| `features/shell/ui/MuseoShellNavHost.kt` | component | 205 |
| `features/shell/ui/MuseoShell.kt` | component | 230 |
| `app/IberoMuseosApp.kt` | component | 85 |

## Casos límite (Edge Cases)
- Usuario cancela el diálogo de logout: la pantalla permanece en Ajustes sin efecto colateral.
- Cierre rápido o múltiple toque en el diálogo: protegido contra doble despacho (`CMP-EVT-01`).

## Definition of Done
- [x] Criterios de aceptación cumplidos.
- [x] Navegación fluida y comprobable sin ciclos ni pantallas en blanco.
- [x] Respeto de `@limit` y anotaciones `@pca`.
- [x] `docs/estado_proyecto.md` actualizado.
