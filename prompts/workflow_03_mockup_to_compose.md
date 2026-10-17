# Workflow 03 — Mockup HTML → Jetpack Compose
## Prompt de Agente para Traducción de Diseño a Código

> **Uso:** Asigna este prompt a la IA cuando el ticket corresponda a una tarea de tipo UI.  
> La IA debe leer este documento completo antes de escribir una sola línea de código.  
> **Nivel de autoridad:** Este documento tiene prioridad sobre cualquier preferencia inferida del contexto.

---

## PARTE A — Crear el Mockup HTML (rol: Diseñador)

### A.1 — Archivos base obligatorios

Antes de crear cualquier mockup, debes tener en la misma carpeta:
- [`mockups/_tokens.css`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/mockups/_tokens.css) — tokens de color, tipo, espaciado y radio
- [`mockups/_base.html`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/mockups/_base.html) — template con el contenedor de teléfono y componentes base

Duplica `_base.html` y renómbralo según el patrón:
```
[feature]_[state].html
```
Ejemplos válidos: `catalog_success.html` · `cart_mixed.html` · `shipping_restricted.html`

### A.2 — Reglas de diseño

| Regla | Descripción |
|:---|:---|
| **Sin valores hardcodeados** | Usa siempre variables de `_tokens.css`. `color: #4A6FA5` → ❌. `color: var(--md-primary)` → ✅ |
| **Grid de 4dp** | Todos los espaciados usan `var(--sp-N)`. Nunca valores arbitrarios como `padding: 13px` |
| **Área táctil mínima** | Todo elemento interactivo tiene mínimo `min-height: var(--touch-target)` (48px) |
| **Sin `position: absolute`** | Excepción permitida: FAB, Snackbar, overlays modales. Todo lo demás usa `flex` |
| **Un archivo por estado** | No mezcles Success y Error en el mismo archivo. El template base los separa en bloques |

### A.3 — Convención de anotación Compose (OBLIGATORIA)

Cada `div` contenedor estructural debe tener un comentario con su equivalente exacto en Compose **antes** del tag de apertura:

```html
<!-- Compose: Column(
       modifier = Modifier.fillMaxWidth().padding(16.dp),
       verticalArrangement = Arrangement.spacedBy(12.dp)
     ) -->
<div class="col-gap-12 fill-width pad-16">
  ...
</div>
```

```html
<!-- Compose: Row(
       modifier = Modifier.fillMaxWidth(),
       horizontalArrangement = Arrangement.SpaceBetween,
       verticalAlignment = Alignment.CenterVertically
     ) -->
<div class="row-between fill-width">
  ...
</div>
```

```html
<!-- Compose: LazyColumn(
       modifier = Modifier.fillMaxSize(),
       contentPadding = PaddingValues(16.dp),
       verticalArrangement = Arrangement.spacedBy(12.dp)
     ) -->
<div class="scroll-col" style="flex:1">
  ...
</div>
```

### A.4 — Tabla de equivalencias CSS → Compose

| HTML / CSS | Compose | Cuándo usarlo |
|:---|:---|:---|
| `flex-direction: column` | `Column` | Siempre que apilas verticalmente |
| `flex-direction: row` | `Row` | Siempre que pones elementos en línea |
| `position: relative` + hijos apilados | `Box` | Overlays, imágenes con badge, FAB |
| `position: fixed` + bottom | `Scaffold(bottomBar=)` | **Solo para bottom nav y bottom bar** |
| `overflow-y: auto` + lista corta (<10) | `Column + verticalScroll(rememberScrollState())` | Formularios, pantallas fijas |
| `overflow-y: auto` + lista larga | `LazyColumn` | Catálogo, solicitudes, favoritos |
| `display: grid; grid-template-columns: 1fr 1fr` | `LazyVerticalGrid(columns = Fixed(2))` | Grid de productos |
| `gap: 12px` en column | `verticalArrangement = Arrangement.spacedBy(12.dp)` | |
| `gap: 12px` en row | `horizontalArrangement = Arrangement.spacedBy(12.dp)` | |
| `justify-content: space-between` | `horizontalArrangement = Arrangement.SpaceBetween` | |
| `align-items: center` | `verticalAlignment = Alignment.CenterVertically` | En Row |
| `flex: 1` en un hijo | `Modifier.weight(1f)` | Divide espacio proporcional |
| `display: none` | `if (condition) { Composable() }` | Visibilidad condicional |
| `opacity: 0.38` | `Modifier.alpha(0.38f)` | Deshabilitado |
| `border-radius: 12px` | `RoundedCornerShape(12.dp)` | |
| `box-shadow` | `Modifier.shadow(elevation = 4.dp, shape = ...)` o `tonalElevation` en `Surface` | |
| `.skeleton` (clase CSS) | `ShimmerEffect` o `Modifier.placeholder()` | Carga |

### A.5 — Estados obligatorios por pantalla

Toda pantalla **debe** documentar sus 4 estados (en archivos separados o en bloques separados dentro del mismo archivo):

```
[feature]_loading.html  →  CircularProgressIndicator o Skeleton
[feature]_success.html  →  Contenido principal con datos
[feature]_empty.html    →  Ilustración + mensaje + acción principal
[feature]_error.html    →  Mensaje de error + botón "Reintentar"
```

Si un estado no aplica para la pantalla, documenta el motivo en un comentario:
```html
<!-- ESTADO EMPTY: No aplica. El cotizador siempre muestra resultados (Exito o deshabilitado). -->
```

---

## PARTE B — Traducir Mockup a Jetpack Compose (rol: Implementador)

### B.1 — Antes de escribir código

1. Lee el mockup HTML del ticket completamente.
2. Lee [`docs/reglas_ui.md`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/reglas_ui.md) — reglas de Compose y UDF.
3. Lee [`docs/convenciones.md`](file:///home/nodead/Escritorio/MuseoDeLosMuseos/docs/convenciones.md) — nomenclatura y estilo.
4. Identifica: ¿cuántos Composables necesitas? ¿Hay componentes reutilizables?
5. Si hay ambigüedad en el mockup, **detente y pregunta**. No asumas.

### B.2 — Estructura de archivos a generar

Por cada pantalla, genera exactamente estos archivos:

```
app/src/main/java/com/museo/[feature]/
├── ui/
│   ├── [Feature]Screen.kt       ← Composables (Stateful + Stateless + sub-componentes)
│   └── [Feature]UiState.kt      ← sealed interface UiState
└── [Feature]ViewModel.kt        ← (solo si el ticket lo solicita — ver Sprint 3)
```

> **Sprint 1:** Solo genera `[Feature]Screen.kt` y `[Feature]UiState.kt`.  
> **NO generes ViewModel en Sprint 1.** El ViewModel se agrega en Sprint 3.

### B.3 — Estructura obligatoria de `[Feature]Screen.kt`

Todo archivo de pantalla tiene exactamente esta estructura en orden:

```kotlin
// 1. Anotación PCA (cabecera del archivo)
/*
@pca:start
@id([feature].screen)
@kind(component)
@limit(lines: 300)
@contract(props: uiState, onEvent...)
@relates([feature].viewmodel, [feature].uistate)
@desc([Descripción de la pantalla])
@pca:end
*/

// 2. Package y imports

// 3. UiState (si no está en archivo separado)

// 4. Composable STATEFUL (Route) — conecta con ViewModel (Sprint 3)
//    En Sprint 1: solo llama al Stateless con datos fake

// 5. Composable STATELESS (Screen) — recibe UiState + lambdas
//    Es la pantalla principal. No conoce al ViewModel.

// 6. Sub-composables de la pantalla (privados o internos al archivo)
//    Ejemplo: ProductCard, CourierOptionRow, MuseumMarkerPopup

// 7. @Preview del estado Success (mínimo obligatorio)
// 8. @Preview del estado Loading (si aplica)
// 9. @Preview del estado Empty (si aplica)
// 10. @Preview del estado Error (si aplica)
```

### B.4 — Reglas de traducción directa

#### Colores
```kotlin
// ❌ PROHIBIDO
color = Color(0xFF4A6FA5)
containerColor = Color.White

// ✅ CORRECTO — siempre desde MaterialTheme
color = MaterialTheme.colorScheme.primary
containerColor = MaterialTheme.colorScheme.surface
```

#### Tipografía
```kotlin
// ❌ PROHIBIDO
fontSize = 16.sp

// ✅ CORRECTO — siempre desde MaterialTheme
style = MaterialTheme.typography.bodyLarge
```

#### Espaciado
```kotlin
// ❌ PROHIBIDO
padding = 13.dp    // valor no pertenece al grid de 4dp

// ✅ CORRECTO — múltiplos de 4
modifier = Modifier.padding(16.dp)
verticalArrangement = Arrangement.spacedBy(12.dp)
```

#### Modifier en composables reutilizables
```kotlin
// ❌ PROHIBIDO — sin modifier externo
@Composable
fun ProductCard(product: Product) { ... }

// ✅ CORRECTO — siempre recibe modifier
@Composable
fun ProductCard(
    product: Product,
    onAddToCart: (String) -> Unit,
    modifier: Modifier = Modifier   // último parámetro, con default
) {
    Card(modifier = modifier) { ... }   // aplicado en el nodo raíz
}
```

#### Lambdas de eventos
```kotlin
// ❌ PROHIBIDO — nombres sin prefijo 'on'
addToCart: (String) -> Unit
click: () -> Unit

// ✅ CORRECTO — siempre prefijo 'on'
onAddToCart: (String) -> Unit
onItemClick: (String) -> Unit
onRetry: () -> Unit
onDismiss: () -> Unit
```

#### Tipado estricto
```kotlin
// ❌ PROHIBIDO
fun calcular(destino: Any): Any

// ✅ CORRECTO — tipos explícitos, never Any
fun calcular(destino: Destino, courier: Courier): ResultadoCotizacion
```

#### Accesibilidad
```kotlin
// ❌ PROHIBIDO — sin contentDescription
Icon(imageVector = Icons.Default.Favorite, contentDescription = null)

// ✅ CORRECTO — siempre descriptivo (null solo si es decorativo puro)
Icon(
    imageVector = Icons.Default.Favorite,
    contentDescription = "Agregar a favoritos"
)
```

### B.5 — Mapeo de clases CSS a Compose (referencia rápida)

| Clase CSS (`_tokens.css`) | Equivalente Compose |
|:---|:---|
| `.col-gap-16` | `Column(verticalArrangement = Arrangement.spacedBy(16.dp))` |
| `.row-between` | `Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically)` |
| `.fill-width` | `Modifier.fillMaxWidth()` |
| `.fill-size` | `Modifier.fillMaxSize()` |
| `.pad-16` | `Modifier.padding(16.dp)` |
| `.card` | `Card(shape = RoundedCornerShape(12.dp)) { ... }` |
| `.card-lg` | `Card(shape = RoundedCornerShape(16.dp)) { ... }` |
| `.scroll-col` | `Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp))` |
| `.grid-2col` | `LazyVerticalGrid(columns = GridCells.Fixed(2), horizontalArrangement = Arrangement.spacedBy(12.dp))` |
| `.btn-primary` | `Button(onClick = ...) { Text("...") }` |
| `.btn-outline` | `OutlinedButton(onClick = ...) { Text("...") }` |
| `.btn-text` | `TextButton(onClick = ...) { Text("...") }` |
| `.chip` | `FilterChip(selected = false, onClick = ..., label = { Text("...") })` |
| `.chip-selected` | `FilterChip(selected = true, ...)` |
| `.disabled` | `Modifier.alpha(0.38f)` + `enabled = false` en el componente |
| `.badge-pending` | `Surface(color = Color(0xFFFFF3CD)) { Text("Pendiente", ...) }` |
| `.badge-progress` | `Surface(color = Color(0xFFCCE5FF)) { Text("En proceso", ...) }` |
| `.badge-done` | `Surface(color = Color(0xFFD4EDDA)) { Text("Completada", ...) }` |
| `.info-banner` | `Surface(color = MaterialTheme.colorScheme.primaryContainer) { Row { Icon(...); Text(...) } }` |
| `.offline-banner` | `Surface(color = MaterialTheme.colorScheme.errorContainer) { Text(...) }` |
| `.skeleton-line` | `Modifier.height(14.dp).fillMaxWidth(fraction).placeholder(visible=true, ...)` |
| `.snackbar` | Manejado por `SnackbarHost` dentro de `Scaffold` |
| `.fab` | `FloatingActionButton(onClick = ...) { Icon(...) }` dentro de `Scaffold(floatingActionButton=)` |
| `.bottom-nav` | `NavigationBar { NavigationBarItem(...) × N }` dentro de `Scaffold(bottomBar=)` |

### B.6 — Checklist de Definition of Done para tickets UI

Antes de marcar un ticket como **Hecho**, verifica cada punto:

- [ ] El Composable Stateless existe con todos sus parámetros como lambdas
- [ ] El `sealed interface [Feature]UiState` tiene los 4 estados (Loading, Success, Empty, Error)
- [ ] `modifier: Modifier = Modifier` presente en el nodo raíz
- [ ] Cero colores hardcodeados (`Color(0xFF...)` o `Color.White/Black`)
- [ ] Cero `fontSize` o `fontWeight` sin `MaterialTheme.typography`
- [ ] Todos los `Icon` tienen `contentDescription` (descriptivo o `null` si decorativo)
- [ ] Todos los elementos interactivos tienen área táctil ≥ 48.dp
- [ ] Al menos 1 `@Preview` con datos fake en estado Success
- [ ] La pantalla compila sin warnings en Android Studio
- [ ] El diseño visual coincide con el mockup HTML del ticket

---

## Referencia de Estructura de Carpetas

```
app/src/main/java/com/museo/
├── catalog/
│   └── ui/
│       ├── CatalogScreen.kt       ← Route + Screen + sub-composables + Previews
│       └── CatalogUiState.kt
├── cart/
│   └── ui/
│       ├── CartScreen.kt
│       └── CartUiState.kt
├── orders/
│   └── ui/
│       ├── OrdersScreen.kt
│       └── OrdersUiState.kt
├── map/
│   └── ui/
│       ├── MapScreen.kt
│       └── MapUiState.kt
├── shipping/
│   └── ui/
│       ├── ShippingScreen.kt
│       └── ShippingUiState.kt
├── scanner/
│   └── ui/
│       └── ScannerScreen.kt
└── core/
    └── ui/
        ├── components/            ← Componentes reutilizables entre features
        │   ├── OfflineBanner.kt
        │   ├── EmptyStateContent.kt
        │   ├── ErrorStateContent.kt
        │   └── DebugFab.kt
        └── theme/
            ├── Color.kt
            ├── Theme.kt
            └── Type.kt
```
