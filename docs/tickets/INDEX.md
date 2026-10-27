# Índice de Tickets Atómicos (Traspaso Mockups → Compose)

> Generados siguiendo plantilla PCA + convenciones + reglas UI/Backend. Orden sugerido para ejecución incremental.

## Sprint 1 (complemento resiliencia + datos)
- [T04-01](T04-01.md) — Resiliencia: core/error (AppError, ErrorMapper, GlobalCrashHandler)
- [T04-02](T04-02.md) — Resiliencia: core/network/error + SafeApiCall + ConnectivityObserver
- [T05-01](T05-01.md) — Datos sintéticos JSON (catalog/museums/couriers)

## Sprint 2 (Catálogo + Mapa + Ficha Museo + Detalle Ítem)
- [T09-01](T09-01.md) — Catálogo: base (Route+UiState+ViewModel+SampleData)
- [T09-02](T09-02.md) — Catálogo: Screen + Tabs + Buscador
- [T09-03](T09-03.md) — Catálogo: Cards + LazyColumn
- [T09-04](T09-04.md) — Catálogo: Filter Full-Screen (footer fijo CMP-PAT-01)
- [T06-01](T06-01.md) — Mapa: base osmdroid (UiState+VM+Route)
- [T06-02](T06-02.md) — Mapa: Screen con osmdroid + marcadores
- [T06-03](T06-03.md) — Mapa: integrar en Shell (Destino MAP)
- [T07-01](T07-01.md) — Museo: ficha detalle + compartir
- [T10-01](T10-01.md) — Ítem: detalle + favoritos UI

## Sprint 3 (Shipping + Tests + Carrito)
- [T11-01](T11-01.md) — ShippingCalculator: motor puro KOT-DOM-01
- [T12-01](T12-01.md) — JUnit: suite ShippingCalculator (EC-SHIP-01–07)
- [T13-01](T13-01.md) — Cotizador UI: Screen+Route+UiState+VM
- [T14-01](T14-01.md) — Carrito: Room (Entity/DAO/DB/Repo) + unicidad compuesta
- [T15-01](T15-01.md) — Carrito UI: Screen+estado + acciones + aviso Capa 8

## Sprint 4 (Solicitudes + integración futura + Fortalecimiento UI/UX)
- [T17-01](T17-01.md) — Mis Solicitudes UI + trazabilidad
- [T-AUTH-02](T-AUTH-02.md) — Validaciones defensivas con feedback en rojo en Login y Registro
- [T-SETTINGS-03](T-SETTINGS-03.md) — Acción y diálogo de cierre de sesión en Ajustes
- [T-SCANNER-02](T-SCANNER-02.md) — Escáner híbrido: pestaña QR patrimonial (JSON) y EAN-13
- [T-MAP-03](T-MAP-03.md) — Modal BottomSheet de lista de museos en el mapa

## Reglas de ejecución
- Un ticket a la vez. Seguir orden sugerido (UI pura con mocks primero).
- Respetar `@limit`, PCA (`annotate/check/impact`), convenciones y reglas UI/Backend.
- Subagentes para construir archivos (front limpio) tras aprobar ticket.
- Actualizar `docs/estado_proyecto.md` al cerrar sesión/ticket.
- No commitear solo (proponer mensaje).
- Usar `tools/pca_annotator.py` para mantener grafo e impacto actualizados.
