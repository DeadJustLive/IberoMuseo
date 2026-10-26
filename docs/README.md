$ruta = Join-Path (Get-Location) "docs\README.md"
$txt = @'
# Índice de documentación

| Categoría | Documento | Contenido |
| :--- | :--- | :--- |
| **Gestión** | [estado_proyecto.md](estado_proyecto.md) | Fase, sprints y tablero de tickets (memoria anti-amnesia). |
| | [backlog_requisitos.md](backlog_requisitos.md) | Historias de usuario y requisitos no funcionales. |
| | [plan_sprints.md](plan_sprints.md) | Plan maestro de sprints. |
| | [tickets/INDEX.md](tickets/INDEX.md) | Tickets atómicos de traspaso mockup → Compose. |
| | [plantilla_ticket.md](plantilla_ticket.md) · [plantilla_ticket_ui.md](plantilla_ticket_ui.md) | Plantillas de ticket (general y UI). |
| **Reglas** | [convenciones.md](convenciones.md) | Nomenclatura, estilo y errores. |
| | [reglas_ui.md](reglas_ui.md) · [reglas_backend.md](reglas_backend.md) | Reglas de Compose/M3 y de dominio/Room. |
| | [git.md](git.md) | Ramas, commits y versionado. |
| | [sistema_anotaciones.md](sistema_anotaciones.md) | Anotaciones PCA y grafo de impacto. |
| **Arquitectura** | [backend_local_offline.md](backend_local_offline.md) | Offline-first, modelo Room y SSOT. |
| | [requerimientos_backend_servidor.md](requerimientos_backend_servidor.md) | Contratos REST futuros. |
| | [arquitectura_desacoplamiento_room_y_pagos_flow.md](arquitectura_desacoplamiento_room_y_pagos_flow.md) | Puertos/adaptadores y pasarela Flow. |
| | [instrucciones_desarrollo_offline.md](instrucciones_desarrollo_offline.md) | Guía de finalización funcional offline. |
| | [auditoria_rendimiento.md](auditoria_rendimiento.md) | Auditoría de rendimiento. |
| **Aprendizaje** | [cicatrices_guerra.md](cicatrices_guerra.md) | Errores resueltos (Learning Loop). |
'@
[System.IO.File]::WriteAllText($ruta, $txt, (New-Object System.Text.UTF8Encoding($false)))