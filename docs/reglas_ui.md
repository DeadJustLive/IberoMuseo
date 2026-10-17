<!-- @pca:start
@id(docs.reglas_ui)
@kind(doc)
@relates(docs.convenciones)
@desc(Reglas y convenciones de interfaz de usuario con Jetpack Compose y Material 3)
@pca:end -->
# Reglas de UI — Jetpack Compose & Material 3

> **Instrucción para la IA:** Aplica estas directrices para todo componente visual y pantalla en Jetpack Compose. Aseguran legibilidad, desacoplamiento y consistencia en el flujo de datos.

---

## 1. Flujo Unidireccional de Datos (UDF)

Todo componente de pantalla debe adherirse al patrón **Unidirectional Data Flow**:

```text
┌────────────────────────────────────────┐
│            ViewModel                   │
│  - Expone StateFlow<UiState>           │
│  - Procesa eventos / intenciones       │
└──────────────┬──────────────────▲──────┘
               │ Estado           │ Eventos
               │ (hacia abajo)    │ (hacia arriba)
┌──────────────▼──────────────────┴──────┐
│         Composable (Screen)            │
│  - Observa StateFlow                   │
│  - Emite eventos al usuario            │
└────────────────────────────────────────┘
```

- **El estado fluye hacia abajo (Down):** La UI solo recibe y renderiza un estado inmutable (`UiState`).
- **Los eventos fluyen hacia arriba (Up):** La UI jamás muta datos ni ejecuta lógica de negocio directa; emite lambdas de eventos hacia el `ViewModel`.

---

## 2. Convenciones de Pantallas: Stateful vs. Stateless

Para cada pantalla existirán dos composables en el archivo `...Screen.kt`:

### A. Composable Stateful (Contenedor de Pantalla)
Es el punto de entrada que se conecta con el `ViewModel` y la navegación:
```kotlin
@Composable
fun CatalogRoute(
    viewModel: CatalogViewModel = viewModel(),
    onNavigateToDetail: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CatalogScreen(
        uiState = uiState,
        onProductClick = onNavigateToDetail,
        onAddToCart = { productId -> viewModel.addToCart(productId) },
        onRetry = { viewModel.loadCatalog() }
    )
}
```

### B. Composable Stateless (Puro y Previsualizable)
Recibe únicamente datos primitivos / data classes y funciones lambda. **No conoce al ViewModel**:
```kotlin
@Composable
fun CatalogScreen(
    uiState: CatalogUiState,
    onProductClick: (String) -> Unit,
    onAddToCart: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Renderizado según uiState
}
```

---

## 3. Manejo Explícito de los 4 Estados de UI (`CONV-UI-02`)

Toda pantalla debe contemplar y modelar explícitamente sus 4 estados:

```kotlin
sealed interface CatalogUiState {
    data object Loading : CatalogUiState
    data class Success(val products: List<Product>, val courses: List<Course>) : CatalogUiState
    data object Empty : CatalogUiState
    data class Error(val message: String) : CatalogUiState
}
```

En la UI:
- **`Loading`:** Mostrar indicador de carga (`CircularProgressIndicator` o skeleton).
- **`Success`:** Mostrar lista o contenido principal.
- **`Empty`:** Mostrar mensaje explicativo y acción recomendada (ej. "No hay productos disponibles").
- **`Error`:** Mostrar mensaje de error legible y botón de reintento (`onRetry`).

---

## 4. Reglas de Modifiers y Nomenclatura

- **Regla del Modifier (`CMP-MOD-01`):** Todo Composable reutilizable debe recibir un parámetro `modifier: Modifier = Modifier` como primer parámetro opcional y aplicarlo en el nodo raíz del layout.
- **Nomenclatura de Composables (`CMP-NAM-01`):** Nombres en `PascalCase` y sustantivos: `ProductCard`, `ShippingOptionRow`, `MuseumMarkerPopup`.
- **Nomenclatura de Eventos (`CMP-NAM-02`):** Lambdas nombradas con el prefijo `on`: `onItemClick: (Id) -> Unit`, `onDismiss: () -> Unit`, `onCourierSelected: (Courier) -> Unit`.
- **Tokens de Diseño (`CMP-THM-01`):** Prohibido usar colores fijos (`Color(0xFF...)`) o tamaños fijos arbitrarios. Usar siempre `MaterialTheme.colorScheme.*` y `MaterialTheme.typography.*`.
- **Accesibilidad básica (`CMP-ACC-01`):** Todo `Icon` o `Image` debe tener `contentDescription` explicativo o `null` si es meramente decorativo.
- **Prevención de Doble Clic / Debouncing (`CMP-EVT-01`):** Todo botón que dispare una mutación crítica (ej. "Confirmar Solicitud", "Agregar al Carrito", "Vaciar") debe deshabilitarse explícitamente mientras el estado sea de procesamiento (`enabled = !isProcessing`) o aplicar un debouncing temporal para impedir envíos dobles por desliz o doble toque accidental.


---

## 5. Patrón de Modal de Pantalla Completa con Footer Fijo (`CMP-PAT-01`)

Para diálogos extensos de filtrado o configuración, se debe implementar una estructura desacoplada con scroll en el contenido y footer persistente:

```kotlin
@Composable
fun FilterFullScreenDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onApply: () -> Unit,
    onClearAll: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    if (!isOpen) return

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false) // Pantalla completa
    ) {
        Scaffold(
            topBar = {
                // Header con botón de cerrar
            },
            bottomBar = {
                // Footer fijo: nunca hace scroll, siempre accesible para el pulgar
                Surface(tonalElevation = 3.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onClearAll,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Limpiar todos")
                        }
                        Button(
                            onClick = onApply,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Aplicar filtros")
                        }
                    }
                }
            }
        ) { paddingValues ->
            // Contenido con scroll vertical
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                content()
            }
        }
    }
}
```
**Regla:** El usuario jamás debe tener que scrollear hasta el fondo de la pantalla para encontrar el botón de confirmación o reseteo.

