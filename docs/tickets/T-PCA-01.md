# Ticket T-PCA-01 — Calidad de Arquitectura, Gobernanza PCA y Ajuste Justificado de `@limit`

## Metadatos
- **Tipo:** refactor / chore
- **Fase / Sprint:** F4 · Cierre de Calidad
- **Rama sugerida:** `refactor/T-PCA-01-pca-limits-y-arquitectura`
- **Prioridad:** alta

## Contexto
Tras la evaluación del consejo de 4 especialistas (`docs/evaluacion_integral_consejo.md`), `pca_annotator check` reporta 17 archivos sobre `@limit` cuyo fraccionamiento artificial en micro-archivos sería contraproducente y añadiría indirección innecesaria, mientras que existen puntos arquitectónicos reales que sí conviene mejorar (desacoplar `Context` de `CheckoutViewModel`, registrar archivos de red en `pca.config.json`, unificar `SnackbarHost` y `saveState` en tabs).

## Convenciones aplicables
- `CONV-EST-01`, `CONV-EST-02`, `CONV-UI-01`, `CONV-DOC-05`

## Alcance (Qué SÍ / Qué NO)
- **SÍ:**
  - Actualizar en `tools/pca.config.json` y sincronizar con `pca_annotator.py annotate` los `@limit` de los 17 archivos cohesivos (con justificación documentada).
  - Registrar `NetworkClient.kt`, `BackendDtos.kt` e `IberoMuseosApiService.kt` en `tools/pca.config.json`.
  - Desacoplar `Context` de `CheckoutViewModel.kt` usando evento de un solo uso hacia `CheckoutRoute.kt`.
  - Activar `saveState/restoreState` en tabs top-level de `MuseoShell.kt` y unificar `SnackbarHost`.
  - Extraer `IdentityService` / `OrderService` y DTOs tipados en `backend/` (cuando toque refactorizar controladores).
- **NO:** No fragmentar artificialmente `ViewModel`s o `Screen`s cohesivos solo para cumplir un número arbitrario de líneas.

## Criterios de aceptación
- [ ] `python tools/pca_annotator.py check --strict` devuelve **0 advertencias de `@limit`**, **0 FK huérfanas**, **0 archivos sin anotación**.
- [ ] `CheckoutViewModel` no recibe `android.content.Context`.
- [ ] Cambiar entre pestañas top-level conserva estado/scroll.

## Casos límite (Edge Cases)
- Re-tocar la pestaña `Catálogo` activa debe seguir reiniciando a categorías (`catalogResetTrigger`).

## Definition of Done
- [ ] Criterios de aceptación cumplidos.
- [ ] `docs/estado_proyecto.md` actualizado.
- [ ] Commit propuesto al alumno.
