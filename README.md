# IberoMuseos — Museo de los Museos

> Aplicación móvil oficial de la organización **Museo de los Museos**. Centraliza en una sola plataforma la oferta académica y comercial, el mapa de museos virtuales de Iberoamérica y el cotizador algorítmico de envíos, resolviendo la fragmentación operativa de la institución.

![Kotlin](https://img.shields.io/badge/Kotlin-Android-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Room](https://img.shields.io/badge/Room-SQLite-003B57?logo=sqlite&logoColor=white)
![Retrofit](https://img.shields.io/badge/Retrofit-REST-009688)
![osmdroid](https://img.shields.io/badge/osmdroid-OpenStreetMap-7EBC6F?logo=openstreetmap&logoColor=white)
![Estado](https://img.shields.io/badge/Fase-F2%20Plan%20de%20Sprints-orange)

---

## Índice

- [Descripción](#descripción)
- [Estado del proyecto](#estado-del-proyecto)
- [Stack tecnológico](#stack-tecnológico)
- [Arquitectura](#arquitectura)
- [Estructura del repositorio](#estructura-del-repositorio)
- [Flujo de trabajo PCA](#flujo-de-trabajo-pca)
- [Documentación](#documentación)
- [Mockups de UI](#mockups-de-ui)
- [Herramientas](#herramientas)
- [Cómo empezar](#cómo-empezar)
- [Equipo](#equipo)
- [Cumplimiento normativo](#cumplimiento-normativo)
- [Convenciones de Git](#convenciones-de-git)

---

## Descripción

**IberoMuseos** (paquete canónico `cl.duoc.iberomuseos`) es una solución integral diseñada para profesionales del sector cultural, estudiantes e instituciones museales. Su objetivo es resolver la **dispersión de servicios** —cursos en la web, merchandising en canales aislados, cartografía de investigación oculta y cotizaciones manuales— reuniendo todo en una única aplicación móvil.

Módulos principales:

| Módulo | Función |
| :--- | :--- |
| **Catálogo unificado** | Cursos, publicaciones, merchandising y materiales de conservación con búsqueda, filtros y favoritos. |
| **Mapa de Museos Virtuales** | Visualización georreferenciada de iniciativas museográficas de Iberoamérica (osmdroid). |
| **Cotizador de envíos** | Motor algorítmico puro (`ShippingCalculator`) con comparación de couriers y edge cases cubiertos por JUnit. |
| **Carrito mixto** | Ítems físicos y digitales persistidos en Room con deduplicación atómica. |
| **Solicitudes** | Trazabilidad de estados (`Pendiente` / `En proceso` / `Completada`) y notificaciones locales. |
| **Resiliencia** | Manejo global de errores (anti-crash), modo offline y panel de depuración para demostraciones. |

---

## Estado del proyecto

| Campo | Valor |
| :--- | :--- |
| **Fase actual** | F2 — Plan de Sprints |
| **Siguiente fase** | F3 — Ejecución por tickets |
| **Próximo hito** | Aprobar el plan de sprints e iniciar el ticket `T01` (configuración base del proyecto) |
| **Código Android** | `IberoMuseos/` — por inicializar en F3 |
| **Diseño (mockups)** | Disponible y navegable (ver [Mockups de UI](#mockups-de-ui)) |

### Plan de sprints

| Sprint | Objetivo | Estado |
| :--- | :--- | :--- |
| **Sprint 1** | Base, Shell Transversal (5 pestañas), Home Hub, Errores y Datos Sintéticos | Pendiente |
| **Sprint 2** | Mapa osmdroid y Catálogo con búsqueda, filtros y favoritos | Pendiente |
| **Sprint 3** | `ShippingCalculator` + JUnit y Carrito Room | Pendiente |
| **Sprint 4** | Integración Carrito–Courier, Solicitudes, Notificaciones, Debug y Cierre | Pendiente |

> El tablero de tickets completo vive en [`docs/plan_sprints.md`](docs/plan_sprints.md) y [`docs/estado_proyecto.md`](docs/estado_proyecto.md).

---

## Stack tecnológico

| Capa | Tecnología |
| :--- | :--- |
| Plataforma / Lenguaje | Android nativo (**Kotlin**) |
| Frontend / UI | **Jetpack Compose** (Material Design 3) |
| Arquitectura | **MVVM** (Model-View-ViewModel) por Features / Clean Architecture |
| Persistencia local | **Room** (SQLite) |
| Red / API | **Retrofit** + Gson/Moshi (API REST / JSON sintético) |
| Mapas y georreferenciación | **osmdroid** (OpenStreetMap) |
| Notificaciones | **NotificationManager** (locales/simuladas) |
| Testing unitario | **JUnit** (lógica de negocio pura, sin dependencias de Android) |
| Herramientas de repo | **Python 3.9+** (anotador PCA, solo biblioteca estándar) |

---

## Arquitectura

- **MVVM + Package-by-Feature:** cada dominio vive aislado para permitir trabajo en paralelo sin conflictos (features `catalog`, `cart`, `orders`, `map`, `shipping`, `scanner`, `home`, y `core` transversal).
- **Flujo Unidireccional de Datos (UDF):** el `ViewModel` expone un `StateFlow<UiState>` inmutable; la UI solo emite eventos. Ver [`docs/reglas_ui.md`](docs/reglas_ui.md).
- **Dominio puro y testeable:** `ShippingCalculator` no depende del SDK de Android, lo que habilita pruebas JUnit veloces y deterministas.
- **Offline-first:** Room actúa como fuente de verdad con sincronización inteligente y degradación elegante. Ver [`docs/reglas_backend.md`](docs/reglas_backend.md).
- **Manejo de errores anti-crash:** jerarquía sellada de errores de red e internos, `safeApiCall` y `CoroutineExceptionHandler`.

---

## Estructura del repositorio

```text
MuseoDeLosMuseos/
├── AGENTS.md                 # Enrutador de contexto y flujo de fases (lo lee la IA)
├── README.md                 # Este archivo
├── IberoMuseos/              # Código fuente Android (se inicializa en F3)
├── docs/                     # Documentación y memoria del proyecto
│   ├── estado_proyecto.md    # Tablero anti-amnesia (fase, sprints, tickets)
│   ├── backlog_requisitos.md # Historias de usuario y RNF
│   ├── plan_sprints.md       # Plan maestro de sprints y tickets atómicos
│   ├── convenciones.md       # Nomenclatura, estilo y buenas prácticas
│   ├── reglas_ui.md          # Reglas de Jetpack Compose y Material 3
│   ├── reglas_backend.md     # Dominio puro, Room, Result pattern
│   ├── git.md                # Estrategia de ramas, commits y versionado
│   ├── sistema_anotaciones.md# Diccionario de anotaciones PCA
│   ├── plantilla_ticket.md   # Plantilla estándar de ticket
│   ├── plantilla_ticket_ui.md# Plantilla de ticket UI (mockup -> Compose)
│   └── cicatrices_guerra.md  # Registro de errores y soluciones (Learning Loop)
├── mockups/                  # Prototipos HTML navegables del diseño
│   ├── _base.html            # Plantilla base de pantallas
│   ├── _tokens.css           # Tokens de diseño (mapeo directo a Material 3)
│   ├── splash/               # Carga / bienvenida
│   ├── home/                 # Inicio (Hub Visual de Paneles)
│   ├── catalog/              # Catálogo: home, grilla, detalle y filtros
│   ├── map/                  # Mapa de museos virtuales
│   └── settings/             # Configuración y perfil
├── prompts/                  # Prompts de arranque por fase para la IA
│   ├── workflow_01_levantamiento_ia.md
│   ├── workflow_02_extraccion_componentes.md
│   └── workflow_03_mockup_to_compose.md
├── tools/                    # Herramientas de repo
│   ├── pca_annotator.py      # Inyecta anotaciones y genera el grafo de impacto
│   ├── pca.config.json       # Manifiesto de archivos y lenguajes
│   └── README.md             # Guía del anotador
├── grafo.json                # Grafo de impacto (generado)
└── grafo.mmd                 # Grafo de impacto en Mermaid (generado)
```

---

## Flujo de trabajo PCA

El proyecto usa la metodología **PCA (Por qué, Cómo, A qué)** con fases secuenciales. **Regla de oro:** la IA declara siempre su fase y **no avanza a la siguiente sin aprobación explícita**.

```mermaid
flowchart LR
    F0[F0 · Setup] --> F1[F1 · Levantamiento]
    F1 --> F2[F2 · Plan de Sprints]
    F2 --> F3[F3 · Ejecución por tickets]
    F3 --> F4[F4 · Validación / Testing]
    F4 --> F5[F5 · Cierre / Extracción]
```

| Fase | Objetivo | Entregable |
| :--- | :--- | :--- |
| **F0** | Definir stack y configuración base | Stack confirmado |
| **F1** | Aterrizar la idea y edge cases | Backlog de requisitos |
| **F2** | Dividir el backlog en sprints | Plan de sprints |
| **F3** | Programar con micro-tareas controladas | Tickets + código |
| **F4** | Verificar calidad y casos límite | Tests y evidencia |
| **F5** | Extraer componentes y registrar aprendizajes | Biblioteca + cicatrices |

---

## Documentación

| Archivo | Para qué sirve |
| :--- | :--- |
| [`AGENTS.md`](AGENTS.md) | Enrutador de contexto y flujo de fases (lo lee la IA cada sesión). |
| [`docs/estado_proyecto.md`](docs/estado_proyecto.md) | Tablero de control: fase, sprints y tickets. Motor anti-amnesia. |
| [`docs/backlog_requisitos.md`](docs/backlog_requisitos.md) | Historias de usuario (US) y requisitos no funcionales (RNF). |
| [`docs/plan_sprints.md`](docs/plan_sprints.md) | Plan maestro de sprints y tickets atómicos. |
| [`docs/convenciones.md`](docs/convenciones.md) | Reglas de nomenclatura, estilo y buenas prácticas. |
| [`docs/reglas_ui.md`](docs/reglas_ui.md) | Reglas de UI con Jetpack Compose y Material 3. |
| [`docs/reglas_backend.md`](docs/reglas_backend.md) | Reglas de dominio, persistencia y red. |
| [`docs/git.md`](docs/git.md) | Estrategia de ramas, commits y versionado. |
| [`docs/sistema_anotaciones.md`](docs/sistema_anotaciones.md) | Diccionario de anotaciones PCA y cómo usarlas. |
| [`docs/cicatrices_guerra.md`](docs/cicatrices_guerra.md) | Registro de errores y soluciones (Learning Loop). |

---

## Mockups de UI

Los mockups son archivos **HTML estáticos y navegables** (sin build ni dependencias) que validan la estructura visual antes de escribir código Compose.

- Se abren directamente en cualquier navegador (doble clic sobre el `.html`).
- Todos heredan de [`mockups/_tokens.css`](mockups/_tokens.css), que mapea **1 a 1** cada variable CSS a un token de Material 3 (`--md-primary` -> `MaterialTheme.colorScheme.primary`).
- La plantilla [`mockups/_base.html`](mockups/_base.html) sirve de punto de partida para nuevas pantallas y muestra los 4 estados de UI (Loading / Success / Empty / Error).
- Cada bloque lleva un comentario `<!-- Compose: ... -->` con su equivalente exacto en Jetpack Compose, para traducir sin ambigüedad.
- El logotipo institucional se define una sola vez en `_tokens.css` (`.brand-logo`) y se reutiliza en la cabecera de todas las vistas.

| Feature | Mockups |
| :--- | :--- |
| Splash | `splash/splash_screen.html` |
| Inicio | `home/home_screen.html` |
| Catálogo | `catalog/catalog_home.html`, `catalog_products_grid.html`, `catalog_product_detail.html`, `catalog_filter_modal.html` |
| Mapa | `map/map_screen.html` |
| Configuración | `settings/settings_screen.html` |

> Flujo oficial de diseño y traducción: [`prompts/workflow_03_mockup_to_compose.md`](prompts/workflow_03_mockup_to_compose.md).

---

## Herramientas

El anotador **`pca_annotator`** construye un **grafo de impacto** para saber qué depende de cada archivo antes de modificarlo. Requiere solo Python 3.9+ (biblioteca estándar).

```bash
python tools/pca_annotator.py annotate --dry-run   # previsualiza los cambios
python tools/pca_annotator.py annotate --backup    # inyecta/actualiza anotaciones
python tools/pca_annotator.py graph                # genera grafo.json + grafo.mmd
python tools/pca_annotator.py check                # valida límites y relaciones
python tools/pca_annotator.py impact auth.login --transitive   # ¿qué depende de este archivo?
```

- Diccionario de etiquetas: [`docs/sistema_anotaciones.md`](docs/sistema_anotaciones.md).
- Guía completa y cómo soportar más lenguajes: [`tools/README.md`](tools/README.md).

---

## Cómo empezar

**Requisitos**

- Android Studio (versión reciente, con soporte para Compose).
- JDK 17+.
- Python 3.9+ (solo para las herramientas de `tools/`).
- Un navegador moderno (para revisar los mockups).

**Pasos**

1. Clona el repositorio.
   ```bash
   git clone <url-del-repositorio>
   cd MuseoDeLosMuseos
   ```
2. Revisa el diseño navegable abriendo los archivos de `mockups/` en el navegador.
3. Lee [`AGENTS.md`](AGENTS.md) y [`docs/estado_proyecto.md`](docs/estado_proyecto.md) para conocer la fase y el próximo paso.
4. A partir de F3, abre el proyecto `IberoMuseos/` en Android Studio y compila.

> Si trabajas con una IA, pégale este mensaje de arranque:
>
> "Lee el archivo `AGENTS.md` completo y el estado actual en `docs/estado_proyecto.md`. Dime en qué fase estamos y cuál es el siguiente paso."

---

## Equipo

| Integrante | Rol / Módulos principales |
| :--- | :--- |
| **Anais** | Catálogo, Carrito (Room), Solicitudes y Notificaciones |
| **Matías** | Mapa (osmdroid), Cotizador (`ShippingCalculator`) y Home |
| **Compartido** | Shell de navegación, errores transversales, integración y release |

---

## Cumplimiento normativo

El proyecto opera en un **entorno de laboratorio con datos estrictamente sintéticos**. No se solicitan ni persisten datos personales reales, en cumplimiento de:

- **Ley N.º 21.719** — Protección de datos personales (Chile).
- **Ley N.º 19.628** — Vida privada y protección de datos personales (Chile).

---

## Convenciones de Git

**Ramas**

| Rama | Propósito |
| :--- | :--- |
| `main` | Código estable (**protegida**). |
| `develop` | Integración del trabajo en curso. |
| `feature/<ID>-<descripcion>` | Nueva funcionalidad (ej. `feature/T05-home-hub`). |
| `fix/<ID>-<descripcion>` | Corrección de un bug. |
| `chore/<descripcion>` | Mantenimiento, dependencias y docs. |

**Commits** (Conventional Commits): `<tipo>(<alcance>): <descripción>` + `Refs: #<ID-ticket>`.

```
feat(home): agregar hub visual de paneles
docs(readme): documentar estructura del repositorio
Refs: #T-UI-01
```

> La IA **propone** la rama y el mensaje; el equipo ejecuta. Detalle en [`docs/git.md`](docs/git.md).

---

<p align="center">
  <sub>Proyecto académico — Museo de los Museos · Construido con metodología PCA.</sub>
</p>
