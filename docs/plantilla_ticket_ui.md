<!--
@pca:start
@id(docs.plantilla_ticket_ui)
@kind(doc)
@relates(docs.plantilla_ticket, prompts.workflow_03_mockup_to_compose, docs.reglas_ui)
@desc(Plantilla de ticket especializada para tareas de tipo UI: diseño de mockup y traducción a Jetpack Compose)
@pca:end
-->

# Plantilla de Ticket — Tarea UI (Mockup → Jetpack Compose)

> **⚠️ Instrucción para la IA:** Antes de implementar este ticket, lee obligatoriamente:
> 1. [`prompts/workflow_03_mockup_to_compose.md`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/prompts/workflow_03_mockup_to_compose.md) — protocolo completo de diseño y traducción
> 2. [`docs/reglas_ui.md`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/reglas_ui.md) — reglas de Jetpack Compose y UDF
> 3. [`docs/convenciones.md`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/convenciones.md) — nomenclatura y estilo de código

---

## Identificación

| Campo | Valor |
| :--- | :--- |
| **ID del Ticket** | `T-UI-XX` |
| **Sprint** | Sprint [N] |
| **Tipo** | `UI — Mockup + Composable` |
| **Fase PCA** | F3 — Ejecución |
| **Historia de Usuario** | `US-XX: [Nombre de la historia]` |
| **Responsable** | [Anais / Matías / Compartido] |
| **Estado** | `Pendiente` |

---

## 1. Descripción de la tarea

### Pantalla a diseñar e implementar
> Describe brevemente qué pantalla es, qué problema resuelve para el usuario y cuál es su función dentro del flujo de la app.

**Nombre de la pantalla:** `[NombrePantalla]Screen`  
**Feature / carpeta:** `[feature]/ui/`  
**Ruta de navegación:** `[ruta en el NavHost, ej: "catalog/detail/{id}"]`

---

## 2. Estados a cubrir (UI Shell — Sprint 1)

Marca los estados que aplican a esta pantalla. Para cada estado marcado, **debes** crear el archivo HTML correspondiente.

| Estado | ¿Aplica? | Archivo mockup | Motivo si no aplica |
| :--- | :--- | :--- | :--- |
| `Loading` | [ ] Sí / [ ] No | `mockups/[feature]/[feature]_loading.html` | |
| `Success` | [ ] Sí / [ ] No | `mockups/[feature]/[feature]_success.html` | |
| `Empty` | [ ] Sí / [ ] No | `mockups/[feature]/[feature]_empty.html` | |
| `Error` | [ ] Sí / [ ] No | `mockups/[feature]/[feature]_error.html` | |

> Si un estado no aplica, documenta el motivo en la columna correspondiente.

---

## 3. Sub-composables identificados

Lista los componentes reutilizables que se crean en este ticket. Si son compartidos entre features, van en `core/ui/components/`.

| Nombre del Composable | Dónde vive | Es reutilizable fuera de esta feature |
| :--- | :--- | :--- |
| `[NombreComposable]` | `[feature]/ui/` o `core/ui/components/` | Sí / No |

---

## 4. Datos fake para Sprint 1

Define los datos hardcodeados que usarás en el Composable Stateless durante el Sprint 1 (sin ViewModel ni Room).

```kotlin
// Datos fake para @Preview y Stateful del Sprint 1
// Estos se reemplazarán por datos reales en Sprint 3

val fakeProducto = Producto(
    id = "P001",
    nombre = "[Nombre del producto]",
    precio = 12000.0,
    // ...
)
```

---

## 5. Parámetros del Composable Stateless

Define la firma del Composable antes de implementarlo. Esto previene cambios costosos a mitad del sprint.

```kotlin
@Composable
fun [Nombre]Screen(
    uiState: [Nombre]UiState,
    // Lambdas de eventos (prefijo 'on' obligatorio):
    on[Evento1]: ([TipoParam]) -> Unit,
    on[Evento2]: () -> Unit,
    // ...
    modifier: Modifier = Modifier   // siempre último, siempre con default
)
```

---

## 6. Casos de borde / Edge Cases específicos de esta pantalla

> Lista los edge cases visuales que el mockup debe contemplar.
> Ejemplo: ¿Qué pasa si el nombre del producto tiene 80 caracteres? ¿El precio tiene muchos dígitos?

- [ ] `[EC-UI-XX]` **[Descripción del caso]:** [Comportamiento esperado en la UI]
- [ ] `[EC-UI-XX]` **[Descripción del caso]:** [Comportamiento esperado en la UI]

---

## 7. Referencia al Workflow de Traducción

Este ticket sigue el protocolo definido en [`prompts/workflow_03_mockup_to_compose.md`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/prompts/workflow_03_mockup_to_compose.md).

**Flujo de trabajo obligatorio:**

```
1. DISEÑAR  → Crear archivo(s) HTML en mockups/[feature]/ usando _base.html
              Anotar cada div con su equivalente Compose
              Cubrir todos los estados marcados en sección 2

2. REVISAR  → El alumno revisa el mockup en el navegador y aprueba
              Sin aprobación, NO se pasa al paso 3

3. TRADUCIR → La IA lee el HTML + sus anotaciones
              Genera [Nombre]Screen.kt siguiendo PARTE B del workflow
              Genera [Nombre]UiState.kt

4. VERIFICAR → Ejecutar el checklist de DoD (sección 8)
```

---

## 8. Definition of Done (DoD)

El ticket se considera **Hecho** cuando **TODOS** los siguientes puntos están cumplidos:

### Mockup HTML
- [ ] Archivo(s) HTML creados en `mockups/[feature]/`
- [ ] Todos los estados marcados en sección 2 tienen su archivo
- [ ] Se usan exclusivamente variables de `_tokens.css` (sin valores hardcodeados)
- [ ] Cada `div` estructural está anotado con su equivalente Compose
- [ ] El mockup se ve correctamente en un navegador (sin errores CSS)
- [ ] El alumno aprobó el diseño visualmente

### Código Compose
- [ ] `[Feature]UiState.kt` creado con los 4 estados (solo los que aplican)
- [ ] `[Feature]Screen.kt` tiene el Composable Stateful y el Stateless separados
- [ ] `modifier: Modifier = Modifier` en el nodo raíz del Stateless
- [ ] Cero colores hardcodeados (solo `MaterialTheme.colorScheme.*`)
- [ ] Cero valores de tipografía hardcodeados (solo `MaterialTheme.typography.*`)
- [ ] Todos los `Icon` tienen `contentDescription` no vacío (o `null` si decorativo)
- [ ] Todos los elementos interactivos tienen área táctil ≥ 48.dp
- [ ] Al menos 1 `@Preview` con datos fake en estado Success
- [ ] El código compila en Android Studio sin errores ni warnings críticos
- [ ] El diseño visual del Composable coincide con el mockup HTML aprobado

### Documentación
- [ ] El archivo tiene el bloque de anotación `@pca:start ... @pca:end`
- [ ] `docs/estado_proyecto.md` actualizado (ticket marcado como Hecho)

---

## 9. Notas y decisiones del ticket

> Registra aquí cualquier decisión tomada durante la implementación que no estaba en el backlog.  
> Formato: `[Fecha] — [Decisión] — [Motivo]`

- 

---

## 10. Mensaje de commit sugerido

```
feat([feature]): add [NombrePantalla] UI shell (Sprint 1)

- [NombrePantalla]Screen stateless composable with 4 UiStates
- [Sub-composable 1] and [Sub-composable 2] extracted
- HTML mockup reviewed and approved
- @Preview for Success, Empty and Error states

Closes T-UI-XX
```

> Recuerda: la IA **propone** el commit. Tú lo ejecutas.
