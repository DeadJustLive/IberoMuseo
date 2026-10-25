<!-- @pca:start
@id(docs.arquitectura_desacoplamiento_room_flow)
@kind(doc)
@relates(docs.convenciones)
@relates(docs.reglas_backend)
@relates(docs.backend_local_offline)
@relates(docs.requerimientos_backend_servidor)
@desc(Guia de desacoplamiento de Room para portabilidad KMP e integracion de pasarela Flow sin captura de datos bancarios)
@pca:end -->
# Arquitectura de Desacoplamiento de Room (KMP-Ready) y Pasarela Flow

> **Documento de Diseño Técnico y Seguridad**  
> **Proyecto:** Museo de los Museos (`cl.duoc.iberomuseos`)  
> **Referencias:** `BibliotecaDeComponentes/ModuloPasarelaDePagosFLow`, Leyes N.º 21.719 y 19.628.

---

## 1. Desacoplamiento de Room para Portabilidad Multiplataforma (KMP-Ready)

### 1.1. El Problema del Acoplamiento Fuerte
Si las pantallas (Compose) o los ViewModels importan directamente anotaciones de Room (`@Entity`, `@Dao`, `RoomDatabase`) o clases generadas por Room, migrar el proyecto a **Kotlin Multiplatform (KMP / iOS / Desktop)** se convierte en una refactorización costosa y propensa a regresiones.

### 1.2. Solución: Patrón Puertos y Adaptadores (Clean Architecture)
Para aislar Room por completo, se divide la persistencia en tres capas estrictas:

```text
┌───────────────────────────────────────────────────────────────┐
│                      CAPA DE DOMINIO                          │
│  (Kotlin Puro — Compatible con KMP / commonMain)              │
│                                                               │
│  - Modelos de Dominio: Product, CartItem, Order               │
│  - Contrato (Puerto): interface LocalDataSource<T>            │
│  - [REGLA]: 0 importaciones de androidx.room.* o android.*    │
└──────────────────────────────▲────────────────────────────────┘
                               │ Implementa contrato
┌──────────────────────────────┴────────────────────────────────┐
│                   ADAPTADOR DE PLATAFORMA                     │
│  (Capa de Infraestructura — androidMain / app)                │
│                                                               │
│  - Entidades Room: CatalogItemEntity (@Entity)               │
│  - DAOs: CatalogDao (@Dao)                                    │
│  - Mappers de conversión: Entity -> Domain / Domain -> Entity │
│  - Implementación: RoomCatalogDataSource : LocalDataSource    │
└───────────────────────────────────────────────────────────────┘
```

### 1.3. Reglas de Implementación en Código

#### A. Contrato de Dominio (Sin dependencias de Android ni Room)
```kotlin
// Ubicación: core/domain/datasource/CartLocalDataSource.kt (Puro)
interface CartLocalDataSource {
    fun observeCart(): Flow<List<CartItem>>
    suspend fun saveItem(item: CartItem)
    suspend fun updateQuantity(itemId: String, quantity: Int)
    suspend fun removeItem(itemId: String)
    suspend fun clearCart()
}
```

#### B. Modelo de Dominio Puro vs Entidad de Infraestructura
```kotlin
// Dominio: Inmutable, sin anotaciones de base de datos
data class CartItem(
    val id: String,
    val catalogItemId: String,
    val title: String,
    val unitPrice: Double,
    val quantity: Int,
    val weightKg: Double,
    val isVirtual: Boolean
)

// Infraestructura (Room): Específico de SQLite en Android
@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val id: String,
    val catalogItemId: String,
    val title: String,
    val unitPrice: Double,
    val quantity: Int,
    val weightKg: Double,
    val isVirtual: Boolean
)
```

#### C. Mappers Bidireccionales Aislados
```kotlin
// Ubicación: core/data/mapper/CartMappers.kt
fun CartItemEntity.toDomain(): CartItem = CartItem(
    id = id,
    catalogItemId = catalogItemId,
    title = title,
    unitPrice = unitPrice,
    quantity = quantity,
    weightKg = weightKg,
    isVirtual = isVirtual
)

fun CartItem.toEntity(): CartItemEntity = CartItemEntity(
    id = id,
    catalogItemId = catalogItemId,
    title = title,
    unitPrice = unitPrice,
    quantity = quantity,
    weightKg = weightKg,
    isVirtual = isVirtual
)
```

#### D. Adaptador de Room
```kotlin
// Ubicación: core/data/datasource/RoomCartDataSource.kt
class RoomCartDataSource(
    private val cartDao: CartLocalDao
) : CartLocalDataSource {

    override fun observeCart(): Flow<List<CartItem>> {
        return cartDao.observeCart().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun saveItem(item: CartItem) {
        cartDao.upsert(item.toEntity())
    }

    override suspend fun updateQuantity(itemId: String, quantity: Int) {
        // Operación delegada al DAO
    }

    override suspend fun removeItem(itemId: String) {
        cartDao.deleteById(itemId)
    }

    override suspend fun clearCart() {
        cartDao.clearAll()
    }
}
```

### 1.4. Ventajas para la Migración Multiplataforma (KMP)
Si en el futuro se migra a KMP:
1. **Opción Oficial (Room 2.7+ KMP):** Room soporta oficialmente Kotlin Multiplatform (Android + iOS). Las entidades y DAOs se mueven a `commonMain` sin modificar la UI ni el dominio.
2. **Opción SQLDelight / Multiplatform Settings:** Si se reemplaza Room por otra librería de base de datos, solo se crea una nueva clase `SqlDelightCartDataSource : CartLocalDataSource`. Ni los ViewModels ni Compose sufrirán cambios.

---

## 2. Integración Segura de la Pasarela Flow (Zero-Banking-Data)

En el directorio `/home/nodead/Documentos/BibliotecaDeComponentes/ModuloPasarelaDePagosFLow` se encuentra la implementación de referencia (`mainFlow.ts`) basada en Deno / Supabase Edge Functions con firmas **HMAC SHA-256**.

### 2.1. Arquitectura de Seguridad: Por qué NO se registran datos bancarios
En estricto cumplimiento normativo institucional (Leyes N.º 21.719 y 19.628) y estándares PCI-DSS:
- La app móvil del Museo de los Museos **jamás solicita, procesa ni almacena números de tarjeta de crédito/débito, códigos de seguridad (CVV) ni claves bancarias**.
- La aplicación delega el cobro a la infraestructura certificada de **Flow / Webpay**.

```text
┌─────────────────┐           ┌──────────────────────┐          ┌────────────────┐
│   App Móvil     │           │  Servidor / Edge     │          │   Pasarela     │
│  (IberoMuseos)  │           │  (mainFlow.ts)       │          │   Flow (CL)    │
└────────┬────────┘           └──────────┬───────────┘          └────────┬───────┘
         │                               │                               │
         │ 1. POST /api/v1/checkout      │                               │
         │ (orderId, monto, email)       │                               │
         ├──────────────────────────────►│                               │
         │                               │ 2. Firma HMAC-SHA256          │
         │                               │    con FLOW_SECRET_KEY        │
         │                               │                               │
         │                               │ 3. POST /payment/create       │
         │                               ├──────────────────────────────►│
         │                               │                               │
         │                               │ 4. Retorna { url, token }     │
         │                               │◄──────────────────────────────┤
         │ 5. Responde con redirectUrl   │                               │
         │◄──────────────────────────────┤                               │
         │                                                               │
         │ 6. Abre Chrome Custom Tabs con https://flow.cl/...            │
         ├──────────────────────────────────────────────────────────────►│
         │                                                               │
         │                    7. Usuario paga en Webpay / Servipag      │
         │                       (Datos bancarios quedan en Flow)        │
         │                                                               │
         │                               │ 8. Webhook confirmación       │
         │                               │◄──────────────────────────────┤
         │ 9. Deep Link retorno          │                               │
         │ iberomuseos://checkout/finish │                               │
         │◄──────────────────────────────┴───────────────────────────────┤
         │                                                               │
         │ 10. Consulta estado final y actualiza Room a EN_PROCESO       │
         │     Notificación local emitida al usuario                     │
```

### 2.2. Adaptación del Módulo Flow a la Solución

#### A. Backend / Servidor (o Edge Function Deno de la Biblioteca)
El módulo `mainFlow.ts` existente en la biblioteca se mantiene en la capa del servidor para resguardar la clave secreta:
1. `FLOW_API_KEY` y `FLOW_SECRET_KEY` se configuran en el servidor (en `.env.local`). **Nunca van en el APK de Android**.
2. Parámetros enviados a Flow:
   ```typescript
   const params = {
     apiKey: config.apiKey,
     commerceOrder: order.code, // ej: "SOL-84920"
     subject: `Compra Museo de los Museos - ${order.code}`,
     amount: order.totalClp,
     email: order.simulatedCustomerEmail,
     urlConfirmation: "https://api.museodelosmuseos.cl/api/v1/payments/flow/confirm",
     urlReturn: "iberomuseos://checkout/finish"
   };
   ```
3. La función retorna al móvil el enlace seguro generado:
   ```json
   {
     "checkoutUrl": "https://sandbox.flow.cl/app/web/pay.php?token=TOKEN_GENERADO"
   }
   ```

#### B. Cliente Android (Jetpack Compose)
1. **Lanzamiento mediante Chrome Custom Tabs:**
   La app abre la pasarela de Flow en un navegador integrado seguro que no expone datos a la memoria de la aplicación:
   ```kotlin
   fun openFlowCheckout(context: Context, checkoutUrl: String) {
       val customTabsIntent = CustomTabsIntent.Builder()
           .setShowTitle(true)
           .build()
       customTabsIntent.launchUrl(context, Uri.parse(checkoutUrl))
   }
   ```
2. **Recepción mediante Deep Link:**
   En `AndroidManifest.xml`, se declara el intent filter para la URL de retorno:
   ```xml
   <intent-filter>
       <action android:name="android.intent.action.VIEW" />
       <category android:name="android.intent.category.DEFAULT" />
       <category android:name="android.intent.category.BROWSABLE" />
       <data android:scheme="iberomuseos" android:host="checkout" />
   </intent-filter>
   ```
3. **Cierre de Ciclo en Room y Notificación:**
   Al retornar a la aplicación móvil:
   - La pantalla de checkout consulta el estado de la orden.
   - El backend local (Room) actualiza la entidad `cached_orders`:
     `status = "EN_PROCESO"` y `is_synced = 1`.
   - Se vacía el carrito local (`cartDao.clearAll()`).
   - El servicio `MuseoNotificationHelper` dispara una notificación local:  
     *"¡Pago acreditado! Tu solicitud SOL-XXXXX está en preparación."*

---

## 3. Matriz de Cumplimiento de Seguridad y Normativa

| Aspecto | Implementación | Cumplimiento Legal / Técnico |
| :--- | :--- | :--- |
| **Datos Bancarios** | 0% en la app o base local. Procesados en servidores de Flow. | Ley N.º 21.719, 19.628 y PCI-DSS |
| **Secretos Criptográficos** | `FLOW_SECRET_KEY` vive solo en el servidor/Deno. | Requisito Duoc: Sin claves críticas en el cliente |
| **Integridad de Cobro** | El monto a cobrar lo firma el servidor a partir de Room/Catálogo. | Anti-tampering de precios (`KOT-SEC-02`) |
| **Portabilidad Room** | Inversión de dependencias con interfaces de dominio. | KMP-Ready (Android / iOS / Desktop) |
