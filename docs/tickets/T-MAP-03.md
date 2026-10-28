# Ticket T-MAP-03 — Modal BottomSheet de Lista de Museos en el Mapa con Filtros y Navegación Reactiva

## Metadatos
- **Tipo:** feat
- **Fase / Sprint:** F3 · Sprint 4 (Exploración Cartográfica y Accesibilidad)
- **Rama sugerida:** `feature/T-MAP-03-lista-museos-bottomsheet`
- **Prioridad:** media

## Contexto
En la pantalla del Mapa de Museos Virtuales (`MapScreen`), los museos solo se exploran visualmente como marcadores sobre el lienzo cartográfico osmdroid. En condiciones offline / Modo Avión (donde las baldosas del mapa no descargan) o para usuarios que prefieren lectura secuencial accesible, se requiere una vista en lista accesible desde el mapa que agrupe los museos filtrados.

## Convenciones aplicables
- `CONV-GEN-01` — Código en inglés, interfaz y etiquetas en español.
- `CONV-UI-01` — Flujo UDF estricto (recibe lista inmutable, emite eventos de selección y navegación).
- `CMP-MOD-01` — Componente modal modular y reutilizable.
- `CMP-ACC-01` — Accesibilidad en listas con descripciones de contenido.

## Alcance (Qué SÍ / Qué NO)
- **SÍ:**
  - Agregar botón de acción "Ver lista de museos" (`IconButton` o botón flotante con icono `Icons.AutoMirrored.Filled.List`) en la barra superior o controles flotantes de `MapScreen`.
  - Crear componente `MuseumListBottomSheet` (usando `ModalBottomSheet` de Material Design 3) que renderice un `LazyColumn` con los museos actualmente filtrados (respetando búsqueda por texto y chip de país).
  - Cada fila o tarjeta de museo exhibirá nombre, ciudad, país, tipología y dos acciones:
    1. "Ubicar en mapa": Cierra el BottomSheet, centra la cámara del mapa en sus coordenadas y despliega la tarjeta peek inferior.
    2. "Ver detalle": Navega directamente a la ficha detallada del museo (`MuseumDetailRoute`).
  - Estado vacío descriptivo si la búsqueda o filtro de país no arroja resultados.
- **NO:**
  - Sustituir la vista de mapa (es una vista complementaria tipo sheet superpuesta al mapa).

## Criterios de aceptación
- [x] En la pantalla de Mapa se visualiza un botón de fácil acceso para abrir la lista de museos.
- [x] Al pulsar el botón, se despliega una hoja inferior (`ModalBottomSheet`) con los museos correspondientes al filtro activo.
- [x] Pulsar "Ubicar en mapa" cierra el modal, centra el mapa en las coordenadas del museo y abre su tarjeta peek.
- [x] Pulsar "Ver detalle" navega a la ficha del museo (`MuseumDetailRoute`).
- [x] El modal se cierra correctamente al deslizarlo hacia abajo o presionar fuera.

## Archivos afectados (previstos)
| Archivo | @kind | @limit |
| :--- | :--- | :--- |
| `features/map/ui/components/MuseumListBottomSheet.kt` | component | 195 |
| `features/map/ui/components/MapFloatingControls.kt` | component | 125 |
| `features/map/ui/components/MapFloatingTopBar.kt` | component | 205 |
| `features/map/ui/MapScreen.kt` | component | 420 |

## Casos límite (Edge Cases)
- Lista filtrada vacía (búsqueda sin coincidencias): muestra mensaje amigable dentro del sheet ("No se encontraron museos con ese criterio").
- Pantallas compactas en orientación horizontal: el sheet debe ser scrolleable (`LazyColumn`).

## Definition of Done
- [x] Criterios de aceptación cumplidos.
- [x] Respeto estricto de `@limit` y Material 3 dark-only.
- [x] `docs/estado_proyecto.md` actualizado.
