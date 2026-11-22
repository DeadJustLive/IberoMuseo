# Ticket T-ADMIN-02 — CRUD de Catálogo en Android para Administrador (Online-Only)

## Metadatos
- **Tipo:** feat / admin
- **Fase / Sprint:** Post-Entrega / Ecosistema Interno
- **Rama sugerida:** `feat/T-ADMIN-02-admin-catalog-crud`
- **Prioridad:** alta

## Contexto
Permitir que usuarios autenticados con rol `ADMIN` gestionen (crear, editar, eliminar y adjuntar/optimizar imagen por URL o archivo) los ítems de `service-catalog` directamente desde la app Android, sin depender de una aplicación de escritorio externa y respetando la política *online-only* + token verificado.

## Alcance
- **SÍ:**
  - DTO `CatalogProductRequestDto` y endpoints CRUD en `IberoMuseosApiService.kt` (`POST/PUT/DELETE /api/v1/catalog/products` y `POST /products/{id}/image`).
  - `AdminCatalogViewModel`, `AdminCatalogUiState`, `AdminCatalogScreen`, `AdminCatalogFormDialog`, `AdminCatalogRoute`.
  - Acceso desde `HomeAdminOverviewPanel` ("Gestionar Catálogo") y ruta protegida `Destination.ADMIN_CATALOG` en `MuseoShellNavHost`.
- **NO:** No habilitar creación/edición de catálogo en modo offline ni para roles no administrativos.

## Criterios de aceptación
- [x] `ADMIN` puede crear, editar, eliminar ítems del catálogo y subir/optimizar imagen por URL o archivo desde la app.
- [x] Modo offline o token expirado bloquea las acciones de escritura.
- [x] Roles no administrativos no ven ni pueden acceder a `Destination.ADMIN_CATALOG`.
