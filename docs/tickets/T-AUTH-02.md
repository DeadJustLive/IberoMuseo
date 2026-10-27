# Ticket T-AUTH-02 — Validaciones Defensivas con Feedback en Rojo en Login y Registro

## Metadatos
- **Tipo:** feat / fix
- **Fase / Sprint:** F3 · Sprint 4 (Ajustes y Fortalecimiento UI/UX)
- **Rama sugerida:** `feature/T-AUTH-02-validaciones-feedback-rojo`
- **Prioridad:** alta

## Contexto
El flujo de autenticación actual no proporciona retroalimentación visual granular por campo cuando el usuario ingresa datos incompletos o erróneos. En el registro, los campos de nombre y confirmación de contraseña no reflejan el estado de error, y al pulsar los botones de acción no se resalta qué campos específicos deben corregirse.

## Convenciones aplicables
- `CONV-GEN-01` — Código en inglés, UI y mensajes de error en español.
- `CONV-UI-01` — Flujo UDF estricto (StateFlow inmutable, eventos hacia el ViewModel).
- `CONV-UI-02` — Feedback visual inmediato con Material 3 (`isError = true`, `supportingText`).
- `CONV-ERR-01` — Validación defensiva y clara de campos de entrada.
- `CMP-EVT-01` — Bloqueo anti-doble toque durante envíos.

## Alcance (Qué SÍ / Qué NO)
- **SÍ:**
  - Agregar campos de error específicos en `AuthFormState`: `fullNameError`, `confirmPasswordError`.
  - Validación exhaustiva en `AuthViewModel` al hacer submit y en tiempo real al escribir:
    - Nombre completo: obligatorio en registro (mínimo 3 caracteres).
    - Email: formato válido (contiene `@` y dominio, longitud mínima).
    - Contraseña: mínimo 6 caracteres.
    - Confirmar contraseña: coincidencia exacta con contraseña en registro.
    - Consentimiento Ley 21.719/19.628: obligatorio en registro con feedback en rojo.
  - Actualizar `AuthScreen` con `isError = true` y `supportingText` en rojo en cada campo aplicable.
  - Mensaje de alerta visible junto al botón principal si el formulario es inválido.
- **NO:**
  - Integración con backend remoto real (se mantiene la simulación local y offline).

## Criterios de aceptación
- [x] Intentar iniciar sesión con campos vacíos resalta email y contraseña con bordes rojos y texto explicativo.
- [x] En modo registro, contraseñas no coincidentes marcan el campo de confirmación en rojo con el texto "Las contraseñas no coinciden".
- [x] El nombre vacío en registro marca error con el texto "Ingresa el nombre del titular o investigador".
- [x] No marcar el checkbox de consentimiento de datos sintéticos resalta el cuadro de consentimiento en rojo.
- [x] Corregir un campo erróneo limpia de inmediato su estado de error visual en tiempo real.

## Archivos afectados (previstos)
| Archivo | @kind | @limit |
| :--- | :--- | :--- |
| `features/auth/model/AuthModels.kt` | model | 70 |
| `features/auth/viewmodel/AuthViewModel.kt` | component | 155 |
| `features/auth/ui/AuthScreen.kt` | component | 195 |

## Casos límite (Edge Cases)
- Usuario cambia de pestaña entre "Iniciar sesión" y "Registrar cuenta": los errores previos deben limpiarse para no arrastrar mensajes inconsistentes.
- Espacios en blanco al inicio o final del email o nombre: sanitizar con `.trim()` antes de validar.

## Definition of Done
- [x] Criterios de aceptación cumplidos y verificables en Compose.
- [x] `@limit` respetados sin sobrepasar líneas máximas.
- [x] `pca_annotator check` ejecutado sin errores.
- [x] Actualización en `docs/estado_proyecto.md`.
