<!-- @pca:start
@id(docs.backlog_requisitos)
@kind(doc)
@relates(docs.estado_proyecto, docs.convenciones, docs.reglas_backend, docs.reglas_ui)
@desc(Backlog oficial de requisitos del sistema, historias de usuario y casos límite)
@pca:end -->
# Backlog Oficial de Requisitos — Museo de los Museos

> **Documento de Fase F1 — Levantamiento de Requisitos (PCA)**  
> **Estado:** Listo para aprobación del usuario.

---

## 1. Resumen del Proyecto

La aplicación móvil **Museo de los Museos** es una solución integral desarrollada en Android nativo (Kotlin + Jetpack Compose) que resuelve la dispersión operativa de la institución, centralizando en una plataforma moderna la oferta académica (cursos y programas formativos) y comercial (merchandising, materiales de conservación y publicaciones museológicas). La aplicación dota a profesionales, estudiantes e instituciones de una experiencia fluida de compra, seguimiento de solicitudes y gestión de favoritos, operando bajo un paradigma *offline-first* con datos sintéticos en cumplimiento de las Leyes N.º 21.719 y N.º 19.628.

De manera paralela, la plataforma incorpora un módulo de exploración cartográfica interactiva basado en **osmdroid** para difundir la investigación del **Mapa de Museos Virtuales de Iberoamérica**, permitiendo visualizar fichas detalladas y compartirlas hacia el exterior. Además, provee un cotizador algorítmico independiente basado en reglas matemáticas puras (`ShippingCalculator`) para contrastar couriers nacionales e internacionales, informando de forma transparente costos, plazos de entrega y restricciones de cobertura o sobrepeso sin caídas del sistema.

---

## 2. Decisiones de Negocio y Reglas de Edge Cases Validadas

1. **Carrito Mixto (Digital + Físico):**
   - El carrito admite cursos y productos físicos simultáneamente.
   - La suma de precios es total, pero el cálculo de flete para el courier considera **estrictamente el peso de los productos físicos** (los cursos computan peso `0.0 kg`).
   - Si el carrito contiene únicamente cursos, el paso de cotización de despacho se omite automáticamente.
   - **Mensaje Explicativo Anti-Error (Capa 8):** Tanto en el carrito como en el cotizador integrado, la interfaz muestra de forma obligatoria un aviso/banner informativo: *"ℹ️ El cálculo de envío aplica únicamente a los productos físicos. Los cursos de formación se imparten en modalidad virtual y no generan costo de despacho."* Esto previene reclamos, dudas y asunciones erróneas del usuario.
2. **Componentes Defensivos Anti-Error (UX):**
   - Se incluyen diálogos modales de confirmación y temporizador/snackbars de deshacer (3 segundos) al vaciar el carrito o eliminar ítems, previniendo pérdidas accidentales por desliz de dedo.
3. **Favoritos con Persistencia Local (Wishlist):**
   - Almacenamiento en Room (`FavoriteEntity`) accesible sin conexión, con pantalla dedicada "Mis Favoritos" (gestión tipo Instagram) y filtro rápido en el catálogo.
4. **Tres Couriers Diferenciados — Tarifas Simuladas Aprobadas (✅ Decisión cerrada):**

   | Courier | Cobertura | Límite Peso | Tarifa Base | Por kg adicional | Plazo |
   | :--- | :--- | :--- | :--- | :--- | :--- |
   | **Starken** | Nacional (Chile) | 30 kg | $3.500 | $200/kg | 3–5 días hábiles |
   | **Chilexpress** | Nacional express (Chile) | 15 kg | $4.200 | $350/kg | 1–2 días hábiles |
   | **DHL Express** | Nacional + Internacional (Iberoamérica) | 50 kg | $12.000 | $800/kg | 2–3 días (CL) / 5–8 días (Int.) |

   - **Fórmula:** `costoTotal = tarifaBase + (pesoKg * precioPorKg)` — lógica pura en `ShippingCalculator`, sin dependencias Android.
   - **Modelado sellado:** `ResultadoCotizacion` → `Exito`, `SinCobertura`, `PesoExcedido`, `ErrorCalculo`. La UI **jamás oculta** couriers silenciosamente; los muestra deshabilitados con su motivo exacto.
5. **Simulación de Estados y Notificaciones (Modo Debug):**
   - Panel de desarrollo en la pantalla de Configuración para forzar transiciones de estado de solicitudes (`Pendiente` → `En proceso` → `Completada`) y probar la emisión de notificaciones locales de `NotificationManager`.
6. **Utilidades de Compartir (Intent.ACTION_SEND):**
   - Botón nativo para compartir cotizaciones de despacho y fichas de museos virtuales.
7. **Caché Inteligente y Seguridad en Pagos (Anti-Tampering):**
   - **Caché eficiente:** El catálogo se almacena localmente en Room y solo se refresca si el servidor reporta una versión o marca de tiempo superior, evitando descargas redundantes de red y optimizando la batería.
   - **Validación Segura de Precios:** En la confirmación de solicitudes o checkout, la app móvil envía únicamente identificadores de ítems y cantidades. El backend/repositorio recalcula y valida los precios unitarios y subtotales contra el catálogo oficial autenticado, evitando cualquier manipulación o alteración maliciosa de precios en el cliente antes de procesar el pago.
8. **Idempotencia y Prevención de Duplicados:**
   - **Clave de Idempotencia en Confirmación:** Toda solicitud de compra genera un `idempotencyKey = UUID.randomUUID().toString()`. Reintentos de red o envíos accidentales no duplican órdenes ni transacciones.
   - **Deduplicación en UI (Anti-Doble Clic):** Botones de confirmación y mutación se deshabilitan de inmediato ante el primer toque (`enabled = !isProcessing`).
   - **Deduplicación en Carrito (Room):** Restricción de unicidad sobre `(item_id, item_type)` en `CartEntity`; agregar un ítem existente incrementa su cantidad en vez de duplicar filas.

---

## 3. Historias de Usuario (User Stories)

### Módulo Catálogo, Carrito y Solicitudes (Responsable: Anais)

- **US-01: Explorar Catálogo Unificado**
  - *Como* usuario interesado en museología,
  - *Quiero* explorar un catálogo clasificado en pestañas (Cursos, Productos, Publicaciones),
  - *Para* conocer la oferta formativa y los insumos disponibles desde una sola vista.
- **US-02: Búsqueda y Filtrado en Tiempo Real (Modal Ergonómico)**
  - *Como* usuario que busca un ítem específico,
  - *Quiero* escribir en un buscador y abrir mediante un botón un modal a pantalla completa con opciones desplazables y footer fijo ("Aplicar filtros" y "Limpiar todos"),
  - *Para* filtrar con alta ergonomía móvil sin que los botones de acción se pierdan al hacer scroll.
  - *Criterio de diseño UX:* El modal de filtros cubre la pantalla completa; las opciones (categorías, solo favoritos, etc.) se desplazan verticalmente con scroll, mientras que los botones de acción ("Limpiar todos" y "Aplicar filtros") permanecen anclados y fijos en el pie (footer).

- **US-03: Visualizar Ficha de Detalle de Ítem**
  - *Como* usuario,
  - *Quiero* abrir el detalle de un curso o producto (descripción, precio, peso, temario/ficha técnica),
  - *Para* tomar una decisión informada antes de agregarlo al carrito.
- **US-04: Gestión de Favoritos (Wishlist)**
  - *Como* usuario,
  - *Quiero* marcar o desmarcar ítems con un ícono de corazón y verlos en una pantalla dedicada de "Mis Favoritos",
  - *Para* guardar cursos o libros de mi interés y revisarlos incluso sin conexión a internet.
- **US-05: Carrito de Compras Mixto**
  - *Como* usuario comprador,
  - *Quiero* agregar múltiples cursos y productos, modificar cantidades y ver el subtotal y peso físico acumulado,
  - *Para* consolidar mis requerimientos en una sola orden de compra.
  - *Criterio de aceptación anti-error (Capa 8):* Si la orden incluye cursos y productos físicos, la UI muestra un aviso visible indicando que el cálculo de flete corresponde exclusivamente a los ítems físicos.
- **US-06: Confirmación de Solicitud de Compra**
  - *Como* usuario,
  - *Quiero* confirmar mi carrito (asociando la cotización de courier si hay productos físicos) y recibir un número de solicitud con fecha y estado `Pendiente`,
  - *Para* iniciar formalmente el proceso de adquisición o matrícula.
- **US-07: Trazabilidad y Seguimiento de "Mis Solicitudes"**
  - *Como* usuario,
  - *Quiero* consultar el historial de mis solicitudes con sus estados (`Pendiente`, `En proceso`, `Completada`),
  - *Para* conocer el avance de mis despachos o inscripciones formativas.
- **US-08: Notificaciones Locales de Cambio de Estado**
  - *Como* usuario,
  - *Quiero* recibir una notificación local en mi teléfono cuando mi solicitud cambie de estado,
  - *Para* enterarme inmediatamente de las actualizaciones de mi pedido.

---

### Módulo Mapa, Cotizador y Escáner (Responsable: Matías)

- **US-09: Visualización del Mapa de Museos Virtuales**
  - *Como* investigador o estudiante cultural,
  - *Quiero* interactuar con un mapa georreferenciado con marcadores de museos virtuales de Iberoamérica,
  - *Para* descubrir iniciativas museológicas geolocalizadas.
- **US-10: Ficha de Museo y Difusión**
  - *Como* usuario que interactúa con el mapa,
  - *Quiero* pulsar sobre un marcador para ver la ficha del museo (nombre, país, tipología, enlace al proyecto) y compartirla mediante aplicaciones externas,
  - *Para* consultar su contenido y difundir el patrimonio cultural iberoamericano.
- **US-11: Cotizador Algorítmico de Couriers**
  - *Como* comprador de productos físicos,
  - *Quiero* seleccionar destino (Chile o países de Iberoamérica) e indicar peso en kg para comparar couriers (Starken, Chilexpress, DHL),
  - *Para* elegir la opción de envío más económica o rápida de forma transparente.
  - *Criterio de aceptación anti-error (Capa 8):* Al recibir un carrito mixto, el cotizador informa explícitamente qué ítems físicos conforman el peso total y recuerda que los cursos virtuales no computan en el flete.
  - **Edge Cases formalizados (✅ Decisión cerrada — aplican como criterios JUnit obligatorios):**
    - `EC-SHIP-01` **Carrito solo con cursos:** Si `pesoFisicoTotal == 0.0 kg`, el paso de cotización se omite automáticamente. La UI no muestra la pantalla del cotizador y avanza directo a la confirmación.
    - `EC-SHIP-02` **Peso exactamente en el límite:** `pesoKg == limiteMaximo` del courier devuelve `Exito` (el límite es inclusivo).
    - `EC-SHIP-03` **Peso un gramo sobre el límite:** `pesoKg > limiteMaximo` devuelve `PesoExcedido(courier, pesoMaxKg, pesoSolicitadoKg)`.
    - `EC-SHIP-04` **Destino internacional con courier solo nacional:** Devuelve `SinCobertura(courier, motivo = "Solo cobertura nacional (Chile)")`.
    - `EC-SHIP-05` **Todos los couriers inviables:** La UI muestra los 3 couriers deshabilitados con su motivo individual. Nunca lista vacía ni pantalla en blanco.
    - `EC-SHIP-06` **Peso cero con productos físicos (bug de datos):** Si hay ítems físicos pero `pesoKg == 0.0`, devuelve `ErrorCalculo("Peso inválido: debe ser mayor a 0")`.
    - `EC-SHIP-07` **Destino nulo o vacío:** `ErrorCalculo("Destino no especificado")`.

- **US-12: Retroalimentación Explícita de Restricciones de Envío**
  - *Como* usuario que cotiza un despacho inviable,
  - *Quiero* ver couriers con sobrepeso o sin cobertura en estado deshabilitado con el motivo claro (`SinCobertura`, `PesoExcedido`),
  - *Para* comprender por qué una opción no aplica y ajustar mi pedido.
  - **Comportamiento de UI por tipo de resultado (✅ Decisión cerrada):**
    - `Exito` → tarjeta de courier **habilitada** con precio, plazo y desglose (`"Base $3.500 + 2 kg × $200 = $3.900"`).
    - `SinCobertura` → tarjeta **deshabilitada** (gris) con ícono ⚠️ y texto: *"[Courier] no tiene cobertura para [destino]"*.
    - `PesoExcedido` → tarjeta **deshabilitada** (gris) con ícono ⚠️ y texto: *"Peso máx. [X] kg · Tu pedido: [Y] kg"*.
    - `ErrorCalculo` → tarjeta **deshabilitada** con ícono ❌ y texto del error. Nunca provoca crash.
- **US-13: Exportar / Compartir Cotización**
  - *Como* profesional o comprador institucional,
  - *Quiero* presionar "Compartir cotización" para enviar el desglose de flete por mensajería o correo,
  - *Para* respaldar costos o solicitar aprobación presupuestaria.
- **US-14: Simulación de Escáner de Códigos de Barra**
  - *Como* usuario o personal de laboratorio,
  - *Quiero* activar un botón de escáner simulado que identifique un código y me lleve al producto correspondiente,
  - *Para* agilizar el registro y consulta rápida de inventario.

---

### Módulo Transversal y Soporte (Compartido)

- **US-15: Indicador Visual de Conectividad (Modo Offline)**
  - *Como* usuario en terreno sin señal,
  - *Quiero* ver un banner informativo sutil ("Modo sin conexión — datos locales"),
  - *Para* tener certeza de que sigo operando con información almacenada en el dispositivo.
- **US-16: Navegación Centralizada con Bottom Navigation**
  - *Como* usuario,
  - *Quiero* moverme fluidamente entre Inicio, Catálogo, Mapa, Envíos y Solicitudes mediante una barra inferior accesible,
  - *Para* acceder a cualquier sección clave en un solo toque.
- **US-17: Panel de Depuración de Simulaciones (Debug Mode)**
  - *Como* evaluador o docente en la demo académica,
  - *Quiero* presionar un botón flotante de debug (visible solo en builds `DEBUG`) que abre un modal con una lista de simulaciones seleccionables (checkboxes), para marcar una o varias, y al ejecutarlas la app regrese al inicio y las corra en orden secuencial,
  - *Para* demostrar en vivo el ciclo completo de estados y notificaciones sin manipular datos manualmente.
  - **Flujo exacto (✅ Decisión cerrada):**
    1. Botón flotante `[🐛 Debug]` visible solo con `BuildConfig.DEBUG = true` (no aparece en producción); el mismo modal es accesible también desde la pantalla de Ajustes (una única ruta/componente compartido).
    2. Al pulsarlo, abre un `AlertDialog` / `BottomSheet` con la lista de simulaciones disponibles como checkboxes de selección múltiple.
    3. El usuario marca las simulaciones deseadas y pulsa **"Ejecutar seleccionadas"**.
    4. La app navega automáticamente a la pantalla de inicio (`HomeScreen`).
    5. Las simulaciones seleccionadas se ejecutan **en orden** (FIFO), con un intervalo configurable entre ellas para observar el cambio de estado y la notificación.
  - **Simulaciones disponibles (conjunto inicial):**
    - `SIM-01`: Solicitud `Pendiente` → `En proceso` + notificación local.
    - `SIM-02`: Solicitud `En proceso` → `Completada` + notificación local.
    - `SIM-03`: Ciclo completo `Pendiente` → `En proceso` → `Completada` encadenado.
  - *Criterio de aceptación:* Cada simulación dispara su notificación local visible en la barra de estado del sistema Android.
- **US-18: Pantalla de Inicio (Hub de Descubrimiento)**
  - *Como* visitante o usuario recurrente,
  - *Quiero* una pantalla de inicio con paneles visuales (obras/patrimonio) que resuman las áreas clave y me permitan saltar directo a Mapa, Catálogo o al estado de mi solicitud,
  - *Para* orientar mi intención en pocos segundos y dar protagonismo a la investigación cartográfica sin pasos intermedios.
  - **Decisiones cerradas (mockup `home/home_screen.html`):**
    - Cero saludos o textos de relleno: la superficie útil se dedica a navegación directa.
    - 4 paneles: Mapa (hero), Cursos, Materiales de Conservación, Publicaciones/Merch.
    - Fondo de obra por panel (dominio público) con overlay degradado y color de fallback si la imagen no carga.
    - Home 100% oscuro; al ser la app **dark-only global** (paleta de `mockups/design.md`), no existe modo claro. Los colores de `mockups/_tokens.css` son **placeholder** de estructura, no identidad real.
    - Si hay solicitud activa → widget de trazabilidad; si no → card de curso destacado.
  - *Criterio de aceptación:* La pantalla no provoca crash sin conexión ni sin solicitudes; cada panel navega a su destino y el widget refleja el estado real de la orden.

---

## 4. Requisitos No Funcionales (RNF)

- **RNF-01: Resiliencia y Cero Caídas (Anti-Crash):** Toda llamada asíncrona y de red debe estar protegida con `safeApiCall` y `CoroutineExceptionHandler`. La aplicación jamás debe cerrarse por excepciones no controladas.
- **RNF-02: Dominio Puro y Testabilidad:** La clase `ShippingCalculator` debe ser 100% Kotlin sin dependencias de `android.*`, con cobertura de pruebas unitarias al 100% en JUnit para todas las variantes de `ResultadoCotizacion`.
- **RNF-03: Cumplimiento Normativo y Privacidad:** En estricto cumplimiento de las Leyes N.º 21.719 y N.º 19.628, todos los catálogos, pedidos y museos emplearán datos sintéticos preconfigurados; no se solicitarán ni persistirán datos personales reales.
- **RNF-04: Accesibilidad y Diseño:** Cumplimiento de Material 3 con etiquetas de accesibilidad (`contentDescription`), áreas táctiles mínimas de 48dp y tipografía responsiva.
- **RNF-05: Arquitectura MVVM y Trabajo Colaborativo:** Separación modular por características (`catalog`, `cart`, `orders`, `map`, `shipping`) que permita el desarrollo independiente de Anais y Matías sin conflictos de Git.

---

## 5. Alcance Diferido para Versión 2 (Post-MVP)

Las siguientes funcionalidades quedan formalmente catalogadas para iteraciones futuras:
1. *Clustering de marcadores en el mapa* (para densidades de más de 100 museos).
2. *Notificaciones programadas periódicas* (recordatorios de inicio de cursos con WorkManager).
3. *Widget de Android para pantalla de inicio* (seguimiento del último pedido).
4. *Historial persistente de cotizaciones comparadas*.
5. *Deep links personalizados* (`museo://producto/{id}`).
