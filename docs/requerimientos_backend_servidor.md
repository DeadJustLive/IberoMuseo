<!-- @pca:start
@id(docs.requerimientos_backend_servidor)
@kind(doc)
@relates(docs.convenciones)
@relates(docs.reglas_backend)
@desc(Especificacion tecnica y funcional de requerimientos para el backend en el servidor REST API)
@pca:end -->
# Especificación de Requerimientos para el Backend en el Servidor (API REST)

> **Documento de Arquitectura y Especificación de Servicios Remotos**  
> **Proyecto:** Museo de los Museos (`cl.duoc.iberomuseos`)  
> **Referencias:** Caso Docente DSY1105 Duoc UC CITT e Informe de Reparto de Trabajo (Anais & Matías).  
> **Normativa de Datos:** Leyes N.º 21.719 y N.º 19.628 (Entorno de laboratorio con datos estrictamente sintéticos).

---

## 1. Propósito y Rol del Servidor

El backend en el servidor cumple la función de nodo centralizador de la organización *Museo de los Museos*, resolviendo la dispersión histórica de canales. Sus responsabilidades primarias son:

1. **Fuente Maestra de Catálogos e Investigación:** Servir de manera estructurada y optimizada la oferta de programas formativos, productos museológicos y el inventario georreferenciado de museos virtuales de Iberoamérica.
2. **Validación Centralizada y Anti-Tampering:** Servir como árbitro de integridad financiera y comercial, verificando precios, cantidades y costos de envío antes de consolidar cualquier pedido.
3. **Persistencia Central y Trazabilidad:** Almacenar solicitudes para permitir seguimiento multicanal y cambios de estado.
4. **Soporte Nativo para Clientes Offline-First:** Proveer endpoints ligeros de metadatos de sincronización (`ETag`, `versionHash`, deltas) y recepción en lote de transacciones encoladas fuera de línea.

---

## 2. Convenciones Globales de la API REST

- **Protocolo de Transporte:** Exclusivamente **HTTPS** (TLS 1.3 recomendado, TLS 1.2 mínimo).
- **Formato de Intercambio:** **JSON** codificado en UTF-8.
- **Nomenclatura JSON:** `camelCase` para nombres de atributos en requests y responses.
- **Formato de Fechas:** Estándar **ISO 8601** en zona horaria UTC (`YYYY-MM-DDTHH:mm:ssZ`).
- **Moneda:** Pesos chilenos enteros (`CLP`), sin decimales ni redondeos engañosos.
- **Pesos:** Números reales en kilogramos (`Double`, ej: `1.25`).
- **Autenticación e Identificación:** Cabeceras HTTP `X-Api-Key` o `Authorization: Bearer <token_sintetico>`, configurables vía `local.properties` / `BuildConfig` (prohibido quemar secretos en código).

### 2.1. Wrapper Estándar de Respuesta
Todas las respuestas de la API deben apegarse a la siguiente estructura unificada:

```json
{
  "success": true,
  "data": { ... },
  "error": null,
  "meta": {
    "timestamp": "2026-10-25T20:30:00Z",
    "version": "v2026.10.20",
    "requestId": "req-98fbc1-2026"
  }
}
```

En caso de error:
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "OUT_OF_STOCK",
    "message": "Uno de los productos seleccionados no cuenta con stock disponible.",
    "details": [
      { "field": "items[2].catalogItemId", "issue": "Stock insuficiente" }
    ]
  },
  "meta": {
    "timestamp": "2026-10-25T20:30:00Z",
    "requestId": "req-error-778"
  }
}
```

---

## 3. Especificación Detallada de Endpoints

### 3.1. Módulo Catálogo y Metadatos de Sincronización

#### `GET /api/v1/catalog/version` (Smart-Sync Check)
Permite al cliente móvil saber si su base de datos Room está actualizada sin descargar el catálogo completo.
- **Headers Requeridos:** `X-Api-Key: <key>`
- **Respuesta Exitosa (200 OK):**
```json
{
  "success": true,
  "data": {
    "catalogVersion": "v2026.10.20",
    "updatedAt": "2026-10-20T12:00:00Z",
    "totalItems": 24,
    "checksumSha256": "8f4a123e4b7..."
  }
}
```

#### `GET /api/v1/catalog` (Catálogo Unificado de Cursos y Productos)
Entrega el listado completo clasificado por categorías para alimentar Room SQLite.
- **Headers Soportados:** `If-None-Match: "<checksumSha256>"`
- **Respuestas:**
  - `304 Not Modified`: Si la versión en el cliente sigue vigente (ahorro total de payload).
  - `200 OK`: Si hay datos nuevos o el cliente no envió cabecera de caché.
- **Esquema del Payload (`data`):**
```json
{
  "courses": [
    {
      "id": "crs-01",
      "category": "COURSES",
      "title": "Diplomado en Conservación Preventiva",
      "subtitle": "Especialización técnica en preservación de colecciones",
      "description": "Programa integral de mediación y manejo de factores ambientales en depósitos y salas.",
      "priceClp": 180000,
      "weightKg": 0.0,
      "isVirtual": true,
      "modality": "ONLINE_ASINCRONO",
      "imageUrl": "https://images.unsplash.com/photo-1579783902614-a3fb3927b675?auto=format&fit=crop&w=600&q=80",
      "ean13": "7800000001015"
    }
  ],
  "materials": [
    {
      "id": "mat-01",
      "category": "MATERIALS",
      "title": "Caja de Conservación Libre de Ácido",
      "subtitle": "Cartón microcorrugado pH neutro 35x25x10 cm",
      "description": "Contenedor rígido para resguardo patrimonial de documentos y textiles.",
      "priceClp": 14900,
      "weightKg": 0.85,
      "isVirtual": false,
      "modality": "ENVIO_FISICO",
      "imageUrl": "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&w=600&q=80",
      "ean13": "7800000002012"
    }
  ],
  "publications": [
    {
      "id": "pub-01",
      "category": "PUBLICATIONS",
      "title": "Manual de Museología Contemporánea",
      "subtitle": "Segunda edición ampliada con casos iberoamericanos",
      "description": "Texto de referencia académica sobre curaduría, diseño museográfico y audiencias.",
      "priceClp": 22500,
      "weightKg": 1.20,
      "isVirtual": false,
      "modality": "ENVIO_FISICO",
      "imageUrl": "https://images.unsplash.com/photo-1532012164546-f432f2e3777a?auto=format&fit=crop&w=600&q=80",
      "ean13": "7800000003019"
    }
  ]
}
```

---

### 3.2. Módulo de Cartografía y Museos Virtuales

#### `GET /api/v1/museums` (Directorio Georreferenciado de Iberoamérica)
Alimenta los marcadores del mapa interactivo (`osmdroid`).
- **Query Params Opcionales:**
  - `country` (filtro por país, ej: `Chile`, `Espana`, `Mexico`).
  - `category` (Arte, Historia, Ciencias).
- **Respuesta Exitosa (200 OK):**
```json
{
  "success": true,
  "data": [
    {
      "id": "mus-01",
      "name": "Museo Nacional de Bellas Artes",
      "country": "Chile",
      "city": "Santiago",
      "latitude": -33.4358,
      "longitude": -70.6433,
      "description": "Pabellón centenario con recorridos 360° de la colección de pintura chilena e iberoamericana.",
      "virtualTourUrl": "https://www.mnba.gob.cl/recorrido-virtual",
      "badge": "Arte Patrimonial",
      "thumbnailUrl": "https://images.unsplash.com/photo-1582555172866-f73bb12a2ab3?auto=format&fit=crop&w=600&q=80"
    },
    {
      "id": "mus-02",
      "name": "Museo del Prado Virtual",
      "country": "España",
      "city": "Madrid",
      "latitude": 40.4138,
      "longitude": -3.6921,
      "description": "Galería interactiva con gigapíxeles de obras maestras y mediateca pedagógica.",
      "virtualTourUrl": "https://www.museodelprado.es/coleccion",
      "badge": "Pinacoteca",
      "thumbnailUrl": "https://images.unsplash.com/photo-1566127444979-b3d2b654e3d7?auto=format&fit=crop&w=600&q=80"
    }
  ]
}
```

---

### 3.3. Módulo de Couriers y Tarifas de Despacho

#### `GET /api/v1/shipping/rates` (Tarifas y Reglas Algorítmicas Maestras)
Permite al backend local actualizar los parámetros del `ShippingCalculator` si la administración ajusta tarifas.
- **Respuesta Exitosa (200 OK):**
```json
{
  "success": true,
  "data": [
    {
      "courierId": "STARKEN",
      "name": "Starken",
      "coverageZone": "NACIONAL_CHILE",
      "maxWeightKg": 30.0,
      "baseRateClp": 3500,
      "ratePerKgClp": 200,
      "deliveryDaysMin": 3,
      "deliveryDaysMax": 5
    },
    {
      "courierId": "CHILEXPRESS",
      "name": "Chilexpress",
      "coverageZone": "NACIONAL_EXPRESS",
      "maxWeightKg": 15.0,
      "baseRateClp": 4200,
      "ratePerKgClp": 350,
      "deliveryDaysMin": 1,
      "deliveryDaysMax": 2
    },
    {
      "courierId": "DHL_EXPRESS",
      "name": "DHL Express",
      "coverageZone": "IBEROAMERICA_Y_NACIONAL",
      "maxWeightKg": 50.0,
      "baseRateClp": 12000,
      "ratePerKgClp": 800,
      "deliveryDaysMin": 2,
      "deliveryDaysMax": 8
    }
  ]
}
```

---

### 3.4. Módulo de Pedidos, Checkout e Idempotencia

#### `POST /api/v1/orders` (Creación / Confirmación Segura de Solicitud)
Crea una solicitud de compra o matrícula. Implementa **Idempotencia Estricta** y **Protección Anti-Tampering**.
- **Headers Obligatorios:**
  - `Idempotency-Key: <UUID>` (Identificador único de transacción generado en el cliente móvil).
  - `Content-Type: application/json`
- **Regla Anti-Tampering en Servidor:**
  El cliente envía **únicamente los identificadores (`catalogItemId`) y las cantidades (`quantity`)**. El servidor no confía en precios ni subtotales enviados por el cliente: consulta su base maestra, computa precios unitarios oficiales, suma el peso de productos físicos (cursos = 0.0 kg), calcula el flete y totaliza.
- **Request Body:**
```json
{
  "items": [
    { "catalogItemId": "crs-01", "quantity": 1 },
    { "catalogItemId": "pub-01", "quantity": 2 }
  ],
  "shipping": {
    "courierId": "STARKEN",
    "destinationCountry": "Chile",
    "destinationCity": "Valparaíso",
    "deliveryAddressSimulated": "Calle Prat 123, Depto 40"
  },
  "clientTimestamp": "2026-10-25T17:35:00Z"
}
```

- **Respuesta Exitosa (201 Created o 200 OK si ya fue procesada por idempotencia):**
```json
{
  "success": true,
  "data": {
    "orderId": "ord-2026-99824",
    "orderCode": "SOL-84920",
    "idempotencyKey": "a4d3f2c1-88bc-4e2a-9f11-002934892abc",
    "status": "PENDIENTE",
    "createdAt": "2026-10-25T17:35:02Z",
    "subtotalClp": 225000,
    "shippingClp": 3980,
    "totalClp": 228980,
    "totalWeightKg": 2.4,
    "courier": "Starken",
    "estimatedDeliveryDays": "3 a 5 días hábiles",
    "itemsBreakdown": [
      {
        "catalogItemId": "crs-01",
        "title": "Diplomado en Conservación Preventiva",
        "quantity": 1,
        "unitPriceClp": 180000,
        "subtotalClp": 180000,
        "weightKg": 0.0,
        "isVirtual": true
      },
      {
        "catalogItemId": "pub-01",
        "title": "Manual de Museología Contemporánea",
        "quantity": 2,
        "unitPriceClp": 22500,
        "subtotalClp": 45000,
        "weightKg": 1.20,
        "isVirtual": false
      }
    ]
  }
}
```

#### `GET /api/v1/orders/{orderId}` (Consulta de Trazabilidad)
Obtiene el estado actual de una solicitud específica.
- **Respuesta Exitosa (200 OK):**
```json
{
  "success": true,
  "data": {
    "orderId": "ord-2026-99824",
    "orderCode": "SOL-84920",
    "status": "EN_PROCESO",
    "statusTimeline": [
      { "status": "PENDIENTE", "reachedAt": "2026-10-25T17:35:02Z", "note": "Solicitud ingresada correctamente" },
      { "status": "EN_PROCESO", "reachedAt": "2026-10-25T17:40:15Z", "note": "Pago validado y materiales en preparación de despacho" }
    ]
  }
}
```

#### `PATCH /api/v1/orders/{orderId}/status` (Simulación de Transición de Estados)
Permite al equipo docente y a la app móvil (panel DEBUG) cambiar el estado de una orden para probar en vivo la respuesta del sistema y las notificaciones locales.
- **Request Body:**
```json
{
  "newStatus": "EN_PROCESO",
  "reason": "Simulación de confirmación de despacho"
}
```
- **Respuesta Exitosa (200 OK):** Retorna el objeto orden actualizado con nuevo estado.

#### `POST /api/v1/sync/batch` (Sincronización de Salida Offline / Outbox)
Permite que el cliente envíe en un único lote múltiples órdenes generadas mientras estuvo fuera de cobertura.
- **Request Body:**
```json
{
  "orders": [
    {
      "idempotencyKey": "uuid-1",
      "items": [{ "catalogItemId": "mat-01", "quantity": 1 }],
      "courierId": "CHILEXPRESS"
    },
    {
      "idempotencyKey": "uuid-2",
      "items": [{ "catalogItemId": "crs-01", "quantity": 1 }],
      "courierId": "NO_APLICA"
    }
  ]
}
```
- **Respuesta (200 OK):** Array con los resultados individuales (éxito o rechazo de cada orden procesada por su `idempotencyKey`).

---

## 4. Requisitos No Funcionales del Backend en el Servidor

### 4.1. Seguridad y Manejo de Secretos (`RNF-SEG-01`)
- **Prohibición de Credenciales Críticas:** El servidor no debe exigir ni exponer credenciales bancarias reales, certificados de producción ni accesos a infraestructura institucional privada.
- **Canal Seguro:** Se rechazarán todas las peticiones no encriptadas sobre HTTP plano (redirección 301 obligatoria a HTTPS o bloqueo HSTS).
- **Control de Abuso / Rate Limiting:** Límite preventivo de 100 peticiones por minuto por dirección IP / clave sintética para mitigar saturación de recursos en laboratorio.

### 4.2. Rendimiento y Optimización de Ancho de Banda (`RNF-PERF-01`)
- **Tiempo de Respuesta:** Las respuestas del catálogo y endpoints de versión deben responder en menos de **200 ms** en condiciones estándar.
- **Compresión de Payload:** El servidor debe soportar compresión gzip o Brotli para respuestas mayores a 1 KB.
- **Soporte de Cache HTTP:** Cabecera `ETag` obligatoria en catálogos y museos para reducir el tráfico a respuestas vacías `304 Not Modified`.

### 4.3. Resiliencia e Idempotencia (`RNF-IDEM-01`)
- Las claves recibidas en `Idempotency-Key` deben persistirse en el servidor durante un lapso mínimo de **24 horas**.
- Si ingresa una petición con una clave ya procesada exitosamente, el servidor debe retornar el resultado original sin generar una orden duplicada ni recalcular cargos.

### 4.4. Cumplimiento Normativo Estricto (Leyes N.º 21.719 y N.º 19.628) (`RNF-LEGAL-01`)
- **Datos 100% Sintéticos:** Los usuarios, direcciones, correos y catálogos corresponden a datos simulados de prueba.
- **Prohibición Expresa:** Queda terminantemente prohibido almacenar RUTs reales, números de tarjeta de crédito/débito reales o direcciones domiciliarias verificadas de personas reales en la base de datos del servidor.

---

## 5. Hoja de Ruta de Continuidad: Panel de Administración y Telemetría de Impacto Cultural (Post-MVP)

> [!NOTE]
> **Alcance del Módulo:** Esta sección formaliza la propuesta de extensibilidad y continuidad comercial del proyecto tras la entrega del MVP móvil (DSY1105 Duoc UC CITT). Define cómo la arquitectura actual se acopla de manera natural a un **Backoffice de Gestión y Métricas Estadísticas** para las autoridades de *Museo de los Museos*.

### 5.1. Justificación y Valor para la Institución
Las instituciones museales y culturales requieren justificar su operación y postular a fondos concursables públicos e internacionales (FONDART, Fondos Ibermuseos, UNESCO, Fondos de Patrimonio). Para ello, la aplicación móvil opera como un sensor de campo de alta fidelidad, recopilando telemetría anonimizada y métricas de consumo cultural sin requerir reestructuración de código.

### 5.2. Clusters de Métricas Diseñados sobre la Arquitectura Actual

#### 1. Telemetría de Interés Cartográfico y Patrimonial
* **Fuente de Datos en App:** Interacciones con `VirtualMuseum` en `MapScreen` (OpenStreetMap / osmdroid).
* **Métricas Extraíbles:**
  * Museos virtuales más consultados por país y categoría (Arte, Arqueología, Historia).
  * Mapa de calor (Heatmap) de puntos georreferenciados con mayor tasa de apertura de fichas técnicas.
  * Tiempos de permanencia en descripciones patrimoniales.
* **Endpoint Propuesto:** `GET /api/v1/admin/analytics/museums`
* **Utilidad Institucional:** Detección de brechas de visibilidad para museos de zonas rurales o regiones aisladas de Iberoamérica.

#### 2. Estadísticas de Formación y Comercialización (Cursos vs. Bienes Físicos)
* **Fuente de Datos en App:** `OrderEntity` (`itemsSummary`), catálogo unificado y Room SQLite.
* **Métricas Extraíbles:**
  * Ratio de consumo formativo (Cursos 100% digitales) versus bienes culturales tangibles (Libros, Materiales de Conservación, Merchandising).
  * Ticket promedio por usuario y tasa de conversión del carrito de compras.
  * Productos y publicaciones con mayor rotación de stock.
* **Endpoint Propuesto:** `GET /api/v1/admin/analytics/commerce`
* **Utilidad Institucional:** Planificación presupuestaria de tirajes editoriales y apertura de nuevos cupos para programas formativos con alta demanda.

#### 3. Logística y Cobertura Geográfica de Envíos
* **Fuente de Datos en App:** Resultados de `ShippingCalculator` (Starken, Chilexpress, DHL) almacenados en pedidos consolidados.
* **Métricas Extraíbles:**
  * Comunas y regiones de Chile con mayor volumen de despachos físicos.
  * Proporción de envíos nacionales versus internacionales (DHL Iberoamérica).
  * Costo promedio de flete absorbido por zona geográfica.
* **Endpoint Propuesto:** `GET /api/v1/admin/analytics/shipping`
* **Utilidad Institucional:** Negociación de convenios corporativos con couriers para subsidiar o abaratar costos de flete a zonas extremas.

#### 4. Generador de Reportes de Impacto para Fondos Concursables
* **Fuente de Datos:** Agregación estadística de órdenes y eventos de sincronización del `OfflineFirstSyncManager`.
* **Funcionalidad:**
  * Exportación en formatos estándar (PDF ejecutivo y CSV/Excel) de resúmenes de impacto cultural por período trimestral/anual.
  * Total de beneficiarios alcanzados, desglose por región y nivel de interacción en terreno.
* **Endpoint Propuesto:** `GET /api/v1/admin/reports/grants-export?format=pdf&year=2026`

### 5.3. Garantía de Cumplimiento Legal (Leyes N.º 21.719 y 19.628)
Todas las métricas administrativas se calculan a nivel de **datos agregados y anonimizados**:
* El panel de administración no expone nombres, correos ni datos personales sensibles de los compradores.
* Las consultas estadísticas operan sobre identificadores hash y agrupaciones cuantitativas (`GROUP BY category`, `COUNT(DISTINCT sessionHash)`), garantizando cumplimiento normativo estricto y seguridad por diseño (*Privacy by Design*).
