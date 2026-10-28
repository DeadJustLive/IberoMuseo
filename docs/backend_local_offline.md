<!-- @pca:start
@id(docs.backend_local_offline)
@kind(doc)
@relates(docs.convenciones)
@relates(docs.reglas_backend)
@desc(Especificación integral del backend local offline: Room SQLite, reglas de negocio desconectadas, sincronización y SSOT)
@pca:end -->
# Especificación de Backend Local y Reglas de Negocio Offline

> **Documento de Arquitectura y Negocio**  
> **Proyecto:** Museo de los Museos (`cl.duoc.iberomuseos`)  
> **Referencias:** Caso Docente DSY1105 Duoc UC CITT e Informe de Reparto de Trabajo (Anais & Matías).  
> **Normativa de Datos:** Leyes N.º 21.719 y N.º 19.628 (Datos estrictamente sintéticos/simulados).

---

## 1. Visión y Propósito del Backend Local (Offline-First)

La aplicación **Museo de los Museos** opera bajo un entorno de alta movilidad y trabajo en terreno (visitas a museos, aulas de formación y zonas con conectividad intermitente). Para garantizar una experiencia de usuario ininterrumpida y mitigar caídas ante fallos de red:

1. **Room (SQLite) como Fuente Única de Verdad (SSOT):**  
   Toda la interfaz visual (Jetpack Compose) consume datos exclusivamente desde la base de datos local reactiva mediante Kotlin `Flow<T>`. La red nunca bloquea el renderizado.
2. **Operatividad Desconectada Total:**  
   El usuario puede explorar el catálogo, buscar ítems, gestionar favoritos (wishlist), añadir productos y cursos al carrito mixto, calcular el despacho mediante el cotizador algorítmico, simular escaneo de códigos de barra y registrar solicitudes completas aun en modo avión.
3. **Sincronización Transaccional en Segundo Plano:**  
   Cuando la conexión se restablece, un motor de sincronización (`OfflineFirstSyncManager`) concilia las versiones del catálogo remoto y envía los pedidos encolados (`sync_outbox`) sin duplicidad gracias a claves de idempotencia.

---

## 2. Diagrama de Arquitectura del Backend Local

```text
┌────────────────────────────────────────────────────────────────────────┐
│                   CAPA DE PRESENTACIÓN (UI COMPOSE)                    │
│   CatalogRoute │ CartRoute │ ShippingRoute │ OrdersRoute │ MapRoute    │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │ Observa Flow<UiState>
┌───────────────────────────────────▼────────────────────────────────────┐
│                  CAPA DE DOMINIO & REGLAS PURAS                        │
│  - ShippingCalculator (Cálculo algorítmico courier sin dependencias)   │
│  - CartPricingEngine (Regla de carrito mixto y segregación digital/físico)
│  - OrderStateMachine (Ciclo de vida de solicitudes y notificaciones)   │
│  - BarcodeResolver (Lookup EAN-13 offline en base local)               │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │ Accede a Repositorios
┌───────────────────────────────────▼────────────────────────────────────┐
│                    CAPA DE DATOS LOCAL (ROOM SSOT)                     │
│  ┌──────────────────────────────────────────────────────────────────┐  │
│  │ IberoDatabase (Room SQLite / RoomDaos)                           │  │
│  │  ├── catalog_items       (Cursos, productos y libros cacheados)  │  │
│  │  ├── cart_items          (Carrito persistente con unique index)  │  │
│  │  ├── favorites           (Lista de deseos local)                 │  │
│  │  ├── cached_orders       (Solicitudes y pedidos confirmados)     │  │
│  │  ├── cached_order_items  (Detalle inmutable de ítems comprados)  │  │
│  │  ├── virtual_museums     (Marcadores georreferenciados offline)  │  │
│  │  ├── sync_metadata       (Hash/versión de datos para smart-sync) │  │
│  │  └── sync_outbox         (Transacciones offline pendientes a API)│  │
│  └──────────────────────────────────▲───────────────────────────────┘  │
│                                     │ Sincronización inteligente        │
│  ┌──────────────────────────────────┴───────────────────────────────┐  │
│  │ OfflineFirstSyncManager & NetworkBoundResource                   │  │
│  │  - Verifica ETag / versionHash antes de reescribir Room          │  │
│  │  - Encola peticiones fallidas y reintenta con backoff exponencial│  │
│  └──────────────────────────────────▲───────────────────────────────┘  │
└─────────────────────────────────────┼──────────────────────────────────┘
                                      │ Retrofit (HTTPS / SafeApiCall)
┌─────────────────────────────────────▼──────────────────────────────────┐
│                     BACKEND SERVIDOR (API REST)                        │
└────────────────────────────────────────────────────────────────────────┘
```

---

## 3. Modelo de Entidades y Esquema de Base de Datos Local (Room SQLite)

### 3.1. Tabla `catalog_items` (Catálogo Maestro Desconectado)
Almacena el inventario unificado de cursos académicos, publicaciones y materiales de conservación. Se inicializa mediante semilla sintética empaquetada en la app (`assets/data/`) y se actualiza desde el servidor solo si la versión remota es más reciente.

| Columna | Tipo SQLite | Restricción | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | TEXT | PRIMARY KEY | Identificador alfanumérico único (ej: `crs-01`, `mat-02`). |
| `category` | TEXT | NOT NULL | Categoría: `COURSES`, `MATERIALS`, `PUBLICATIONS`. |
| `title` | TEXT | NOT NULL | Título o nombre formal del producto/curso. |
| `subtitle` | TEXT | NOT NULL | Subtítulo corto o línea descriptiva de presentación. |
| `description`| TEXT | NOT NULL | Descripción pedagógica o ficha técnica completa. |
| `price_clp` | INTEGER | NOT NULL | Precio de venta oficial en pesos chilenos (CLP). |
| `weight_kg` | REAL | NOT NULL | Peso físico en kilogramos. Para cursos digitales es estrictamente `0.0`. |
| `is_virtual` | INTEGER | NOT NULL | Booleano (0 o 1). `1` = Curso/digital; `0` = Físico. |
| `modality` | TEXT | NOT NULL | Etiqueta de modalidad (`ONLINE_ASINCRONO`, `PRESENCIAL`, `ENVIO_FISICO`). |
| `image_url` | TEXT | NOT NULL | URL remota con fallback a recurso empaquetado offline. |
| `ean13` | TEXT | NULLABLE | Código de barras EAN-13 sintético para el módulo de escaneo. |
| `sync_version`| TEXT | NOT NULL | Hash o tag de versión del servidor para invalidación granular. |

### 3.2. Tabla `cart_items` (Carrito de Compras Persistente)
Garantiza que el carrito sobreviva a cierres de app, caídas del sistema o cambios de orientación de pantalla.

| Columna | Tipo SQLite | Restricción | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | TEXT | PRIMARY KEY | Identificador único de línea de carrito (`UUID`). |
| `catalog_item_id` | TEXT | NOT NULL | Clave foránea lógica a `catalog_items.id`. |
| `modality` | TEXT | NOT NULL | Modalidad del ítem (`VIRTUAL` o `PHYSICAL`). |
| `type` | TEXT | NOT NULL | Tipo de ítem (`COURSES`, `MATERIALS`, `PUBLICATIONS`). |
| `title` | TEXT | NOT NULL | Título cacheado para despliegue instantáneo. |
| `meta` | TEXT | NOT NULL | Detalle visual (ej: "Modalidad Virtual · 0 kg" o "Despacho físico · 1.2 kg"). |
| `unit_price` | REAL | NOT NULL | Precio unitario al momento de añadir. |
| `quantity` | INTEGER | NOT NULL | Cantidad de unidades (mínimo 1). |
| `weight_kg` | REAL | NOT NULL | Peso unitario para cómputo de flete. |
| `is_virtual` | INTEGER | NOT NULL | 1 si es curso digital; 0 si es producto físico. |

> **Restricción de Integridad Compuesta:**  
> `UNIQUE(catalog_item_id, modality)`. Si el usuario pulsa repetidamente "Añadir al carrito", la capa DAO no duplica registros, sino que ejecuta una actualización atómica: `quantity = quantity + 1`.

### 3.3. Tabla `favorites` (Lista de Deseos Offline)
Permite al usuario marcar elementos favoritos y consultarlos de inmediato sin internet.

| Columna | Tipo SQLite | Restricción | Descripción |
| :--- | :--- | :--- | :--- |
| `item_id` | TEXT | PRIMARY KEY | Identificador del ítem referenciado. |
| `added_at_epoch_ms` | INTEGER | NOT NULL | Marca de tiempo Unix de agregación para ordenar descendentemente. |

### 3.4. Tabla `cached_orders` (Solicitudes y Pedidos Confirmados)
Registra la trazabilidad histórica de pedidos generados en el dispositivo.

| Columna | Tipo SQLite | Restricción | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | TEXT | PRIMARY KEY | Identificador interno único (ej: `ord-uuid-2026`). |
| `code` | TEXT | NOT NULL | Código amigable de solicitud (ej: `SOL-84920`). |
| `idempotency_key` | TEXT | UNIQUE NOT NULL | UUID generado en cliente para evitar órdenes duplicadas. |
| `date_label` | TEXT | NOT NULL | Fecha formateada para el usuario (ej: "25 Oct 2026, 17:30"). |
| `status` | TEXT | NOT NULL | Estado actual: `PENDIENTE`, `EN_PROCESO`, `COMPLETADA`, `CANCELADA`. |
| `courier_name` | TEXT | NOT NULL | Courier seleccionado o `"NO_APLICA"` si solo incluye cursos. |
| `subtotal_clp` | INTEGER | NOT NULL | Subtotal consolidado de productos y cursos. |
| `shipping_clp`| INTEGER | NOT NULL | Costo de flete ($0 si solo son cursos digitales). |
| `total_clp` | INTEGER | NOT NULL | Total final pagado/comprometido. |
| `is_synced` | INTEGER | NOT NULL DEFAULT 0 | 1 si ya fue confirmado en el servidor; 0 si fue generado offline. |
| `created_at_epoch_ms` | INTEGER | NOT NULL | Timestamp Unix de creación. |

### 3.5. Tabla `cached_order_items` (Detalle Inmutable de Ítems de la Solicitud)
Guarda un snapshot inmutable de los productos comprados, protegiéndolos contra modificaciones posteriores de precio o catálogo.

| Columna | Tipo SQLite | Restricción | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | TEXT | PRIMARY KEY | Identificador de línea (`UUID`). |
| `order_id` | TEXT | NOT NULL | Clave foránea referenciando `cached_orders.id`. |
| `item_id` | TEXT | NOT NULL | Identificador del catálogo. |
| `title` | TEXT | NOT NULL | Título histórico al momento de la compra. |
| `unit_price_clp` | INTEGER | NOT NULL | Precio unitario congelado. |
| `quantity` | INTEGER | NOT NULL | Cantidad adquirida. |
| `is_virtual` | INTEGER | NOT NULL | Indica si era curso o producto físico. |

### 3.6. Tabla `virtual_museums` (Directorio Cartográfico Desconectado)
Almacena las coordenadas y atributos de los museos virtuales iberoamericanos para que el mapa interactivo (`osmdroid`) funcione con marcadores aun sin señal de datos en terreno.

| Columna | Tipo SQLite | Restricción | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | TEXT | PRIMARY KEY | Código del museo (ej: `mus-prado`, `mus-bellas-artes`). |
| `name` | TEXT | NOT NULL | Nombre oficial de la institución museal. |
| `country` | TEXT | NOT NULL | País de ubicación (Chile, España, México, Colombia, etc.). |
| `city` | TEXT | NOT NULL | Ciudad sede. |
| `latitude` | REAL | NOT NULL | Coordenada latitud (ej: `-33.4372`). |
| `longitude`| REAL | NOT NULL | Coordenada longitud (ej: `-70.6506`). |
| `description` | TEXT | NOT NULL | Reseña del recorrido virtual o acervo disponible. |
| `virtual_tour_url` | TEXT | NOT NULL | Enlace al tour 360 / portal oficial. |
| `category_badge` | TEXT | NOT NULL | Etiqueta tipológica (Arte, Historia, Ciencias). |

### 3.7. Tabla `sync_metadata` y `sync_outbox`
- **`sync_metadata`:** Registra claves de entidad (`key`), hash de versión (`versionHash`) y `updatedAtEpochMs` para saber cuándo consultar el endpoint delta.
- **`sync_outbox`:** Almacena peticiones HTTP mutables (`POST /api/v1/orders`) generadas en modo desconectado con su payload JSON, cabeceras y timestamp, listas para despacharse cuando el `ConnectivityObserver` detecte red.

---

## 4. Reglas de Negocio Offline Específicas

### Regla 1: Carrito Mixto y Exclusión de Flete para Cursos Digitales
1. **Doble Naturaleza de Ítems:**
   - Un pedido puede contener simultáneamente Cursos formativos (`is_virtual = true`) y Bienes físicos (`is_virtual = false`, publicaciones o materiales).
2. **Cómputo de Peso Físico:**
   $$\text{PesoTotalFlete} = \sum_{i \in \text{ItemsFísicos}} (\text{item}_i.\text{weight\_kg} \times \text{item}_i.\text{quantity})$$
   Los cursos computan un peso de exactamente `0.0 kg`.
3. **Omisión Automática del Cotizador:**
   - Si $\text{PesoTotalFlete} == 0.0$ (el pedido consta exclusivamente de cursos de capacitación):
     - El subproceso de cotización de despacho se **omite en su totalidad**.
     - El costo de envío se fija en `$0 CLP`.
     - El courier asignado se registra como `"NO_APLICA (Formación Virtual)"`.
4. **Mensaje Defensivo Anti-Error (Capa 8):**
   - Siempre que existan cursos en el carrito (solo o acompañado de físicos), se debe desplegar el banner informativo obligatorio:
     > *"ℹ️ El cálculo de envío aplica únicamente a los productos físicos. Los cursos de formación se imparten en modalidad virtual y no generan costo de despacho."*

### Regla 2: Motor Algorítmico de Couriers Autónomo (`ShippingCalculator`)
1. **Aislamiento de Dominio Puro:**
   - Implementado en Kotlin estándar sin importar `android.*`.
   - Se ejecuta en el hilo de trabajo local (`Dispatchers.Default`), garantizando evaluación inmediata sin latencia ni dependencia de APIs externas.
2. **Parámetros Tarifarios Oficiales de los Couriers:**

   | Courier | Cobertura Permitida | Techo de Peso | Tarifa Base | Costo por kg adicional | Plazo Estimado |
   | :--- | :--- | :--- | :--- | :--- | :--- |
   | **Starken** | Nacional (Chile) | 30.0 kg | $3.500 CLP | $200 CLP / kg | 3 a 5 días hábiles |
   | **Chilexpress** | Nacional express (Chile) | 15.0 kg | $4.200 CLP | $350 CLP / kg | 1 a 2 días hábiles |
   | **DHL Express** | Nacional + Iberoamérica | 50.0 kg | $12.000 CLP | $800 CLP / kg | 2-3 días (CL) / 5-8 días (Int.) |

3. **Fórmula Matemática:**
   $$\text{CostoFinal} = \text{TarifaBase} + (\text{pesoKg} \times \text{PrecioPorKg})$$
4. **Respuestas Selladas y No Supresión:**
   - Si un courier no tiene cobertura para el destino seleccionado o el peso supera el techo permitido, el sistema **no lo oculta de la pantalla**: retorna `ResultadoCotizacion.SinCobertura` o `ResultadoCotizacion.PesoExcedido` con el motivo exacto para informar al usuario de manera transparente.

### Regla 3: Máquina de Estados de Solicitudes y Notificaciones Locales
1. **Ciclo de Vida de una Solicitud:**
   $$\text{PENDIENTE} \longrightarrow \text{EN\_PROCESO} \longrightarrow \text{COMPLETADA}$$
   - Posibilidad excepcional: `CANCELADA` (solo permitida mientras esté en `PENDIENTE`).
2. **Generación Offline:**
   - Toda solicitud creada sin red se inserta en Room en estado `PENDIENTE` con flag `is_synced = 0`.
   - Se genera de inmediato el código amigable y la fecha local.
3. **Disparo de Notificaciones Locales (`NotificationManager`):**
   - Cada transición de estado (disparada localmente por el panel de simulaciones DEBUG o recibida desde el servidor) gatilla una notificación local push simulada:
     - **De PENDIENTE a EN_PROCESO:** *"Tu solicitud [CÓDIGO] ha sido aprobada y se encuentra en preparación/empaque."*
     - **De EN_PROCESO a COMPLETADA:** *"Tu pedido [CÓDIGO] ha sido despachado o tus accesos al curso han sido habilitados."*
   - Las notificaciones se emiten a través de un canal prioritario `CHANNEL_ORDERS` con vibración y badge, sin necesidad de conectividad a Google Firebase / FCM.

### Regla 4: Módulo de Escaneo Simulado de Códigos de Barra
1. **Resolución Offline de Productos:**
   - La funcionalidad de escaneo (simulada o vía cámara) extrae una cadena numérica correspondiente a un código EAN-13.
   - El sistema ejecuta una consulta reactiva local:
     ```sql
     SELECT * FROM catalog_items WHERE ean13 = :scannedCode LIMIT 1
     ```
   - Si el producto existe en Room, la aplicación navega directamente a la ficha detallada (`ItemDetailRoute`).
   - Si el código no existe en la base local, se despliega un diálogo informativo con opción de reintentar, impidiendo caídas o llamadas infructuosas a la red.

### Regla 5: Idempotencia y Prevención de Tampering Local
1. **Anti-Doble Envío:**  
   Al pulsar "Confirmar pedido", la UI deshabilita de inmediato el botón de acción (`enabled = false`) y genera un UUID criptográfico `idempotency_key`. Si la transacción se reintenta por micro-cortes, viaja con la misma clave.
2. **Anti-Tampering de Precios:**  
   El backend local ignora los precios manipulables en memoria. Al momento de crear la orden en `cached_orders`, los subtotales se calculan consultando los precios almacenados en la tabla oficial `catalog_items` de SQLite.

---

## 5. Estrategia de Sincronización Inteligente (Cache-Aside & Delta Sync)

```text
               ┌──────────────────────────────┐
               │  Inicio / Apertura de la App │
               └──────────────┬───────────────┘
                              │
               ┌──────────────▼───────────────┐
               │ ¿Hay registros en Room?      │
               └──────┬────────────────┬──────┘
                  NO  │                │  SÍ
                      │                │
┌─────────────────────▼──────┐  ┌──────▼──────────────────────────────────┐
│ Carga inicial desde        │  │ ¿Hay conexión activa a internet?        │
│ assets sintéticos locales  │  └──────┬───────────────────────────┬──────┘
│ (Seed instantáneo en Room) │     NO  │                           │  SÍ
└─────────────────────┬──────┘         │                           │
                      │         ┌──────▼────────────┐  ┌───────────▼──────────────┐
                      └────────►│ Operar 100% con   │  │ Consultar                │
                                │ datos de Room     │  │ GET /api/v1/catalog/meta │
                                └───────────────────┘  └───────────┬──────────────┘
                                                                   │
                                                ┌──────────────────▼──────────────┐
                                                │ ¿versionHash remota != local?   │
                                                └──────────┬───────────────┬──────┘
                                                       SÍ  │               │  NO
                                                           │               │
                                        ┌──────────────────▼─────┐   ┌─────▼──────────────┐
                                        │ Descargar catálogo     │   │ Mantener Room      │
                                        │ remoto y upsert en Room│   │ (0 bytes de red    │
                                        └────────────────────────┘   │ transferidos)      │
                                                                     └────────────────────┘
```

1. **Arranque en Frío sin Conexión:**
   - Si la aplicación se instala por primera vez y el usuario no tiene conexión, un seeder local lee los archivos JSON sintéticos de `assets/data/` (`catalog.json`, `virtual_museums.json`) y puebla las tablas de Room. La app nunca arranca con pantalla en blanco.
2. **Consumo Eficiente de Datos y Batería:**
   - La app nunca descarga el catálogo completo si el `versionHash` coincide.
   - En peticiones al catálogo completo se incluye la cabecera HTTP `If-None-Match: "<versionHash>"`. Un código HTTP 304 (Not Modified) ahorra el consumo de red en terreno.
3. **Cola de Salida Offline (`sync_outbox`):**
   - Las solicitudes creadas sin internet quedan en cola. Al activarse la red (`ConnectivityObserver`), un worker en segundo plano procesa la cola por orden cronológico (FIFO).
