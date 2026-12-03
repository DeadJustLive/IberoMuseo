<!-- @pca:start
@id(docs.index)
@kind(doc)
@relates(docs.estado_proyecto)
@relates(docs.backlog_requisitos)
@relates(docs.plan_sprints)
@relates(docs.convenciones)
@relates(docs.reglas_ui)
@relates(docs.reglas_backend)
@relates(docs.sistema_anotaciones)
@relates(docs.backend_local_offline)
@relates(docs.requerimientos_backend_servidor)
@relates(docs.arquitectura_desacoplamiento_room_flow)
@relates(docs.diccionario_portabilidad_ts)
@relates(docs.inventario_tecnologias)
@desc(Indice central de navegacion y mapa de documentacion tecnica y arquitectonica del proyecto)
@pca:end -->
# Índice de Documentación del Proyecto

> **Museo de los Museos (`cl.duoc.iberomuseos`)**  
> Guía central de acceso y mapa de navegación para la revisión docente, auditoría de código y migración multiplataforma.

---

## 1. Mapa General de Documentos

| Categoría | Documento | Contenido y Propósito |
| :--- | :--- | :--- |
| **Gestión y Avance** | [`estado_proyecto.md`](estado_proyecto.md) | Tablero de control: fase actual, sprints, estado de tickets y memoria anti-amnesia. |
| | [`backlog_requisitos.md`](backlog_requisitos.md) | Historias de usuario (`US-01` a `US-18`) y requisitos no funcionales (`RNF`). |
| | [`plan_sprints.md`](plan_sprints.md) | Plan maestro de sprints y asignación de responsabilidades. |
| | [`tickets/INDEX.md`](tickets/INDEX.md) | Catálogo de tickets atómicos de desarrollo. |
| | [`plantilla_ticket.md`](plantilla_ticket.md) · [`plantilla_ticket_ui.md`](plantilla_ticket_ui.md) | Formatos estándar para tickets de funcionalidad y componentes de UI. |
| **Reglas y Estándares** | [`convenciones.md`](convenciones.md) | Reglas obligatorias de nomenclatura, tipado, manejo de errores y código limpio. |
| | [`reglas_ui.md`](reglas_ui.md) · [`reglas_backend.md`](reglas_backend.md) | Directrices de Jetpack Compose / M3 y de Clean Architecture / Room SQLite. |
| | [`git.md`](git.md) | Estrategia de ramas (`develop`/`main`), convención de commits y flujo de trabajo. |
| | [`sistema_anotaciones.md`](sistema_anotaciones.md) | Diccionario de etiquetas PCA (`@pca`, `@id`, `@contract`, `@relates`) y grafo de impacto. |
| **Arquitectura, Stack y Portabilidad** | [`inventario_tecnologias_y_librerias.md`](inventario_tecnologias_y_librerias.md) | **Inventario detallado de herramientas, frameworks y bibliotecas (Room, Cámara/Barcode, Compose, M3, osmdroid, Coil, NotificationManager) por archivo.** |
| | [`diccionario_arquitectura_y_portabilidad_crossplatform_ts.md`](diccionario_arquitectura_y_portabilidad_crossplatform_ts.md) | **Diccionario canónico de variables, funciones y blueprint de traspaso a React Native / Angular TS (iOS).** |
| | [`backend_local_offline.md`](backend_local_offline.md) | Arquitectura Offline-First, modelo de datos Room SQLite, SSOT y sincronizador. |
| | [`arquitectura_desacoplamiento_room_y_pagos_flow.md`](arquitectura_desacoplamiento_room_y_pagos_flow.md) | Patrón Puertos y Adaptadores para desacoplamiento e integración segura de pasarela Flow. |
| | [`requerimientos_backend_servidor.md`](requerimientos_backend_servidor.md) | Contratos REST de servidor, DTOs sintéticos y cumplimiento Leyes 21.719 y 19.628. |
| | [`instrucciones_desarrollo_offline.md`](instrucciones_desarrollo_offline.md) | Guía técnica para pruebas y operación 100% autónoma en Modo Avión. |
| | [`auditoria_rendimiento.md`](auditoria_rendimiento.md) | Métricas de rendimiento, tiempos de inicio y consumo de memoria. |
| **Calidad y Pruebas** | [`pruebas_unitarias.md`](pruebas_unitarias.md) | **Ubicación de pruebas unitarias (`src/test`), patrón JUnit4 + Kotest + MockK + Coroutines Test y guía de ejecución en Android Studio.** |
| **Aprendizaje** | [`cicatrices_guerra.md`](cicatrices_guerra.md) | Registro de incidencias resueltas y soluciones consolidadas (Learning Loop). |
