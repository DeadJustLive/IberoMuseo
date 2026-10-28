<!-- @pca:start
@id(docs.diccionario_portabilidad_ts)
@kind(doc)
@relates(docs.index)
@relates(docs.convenciones)
@relates(docs.reglas_backend)
@relates(docs.backend_local_offline)
@relates(docs.arquitectura_desacoplamiento_room_flow)
@desc(Diccionario canonico de variables funciones y blueprint arquitectonico de portabilidad a React Native y Angular con TypeScript para iOS)
@pca:end -->
# Diccionario Canónico de Variables, Funciones y Blueprint de Portabilidad Multiplataforma (TypeScript / iOS)

> **Documento de Arquitectura y Referencia Técnica de Migración**  
> **Proyecto:** IberoMuseos (`cl.duoc.iberomuseos`)  
> **Objetivo:** Documentar exhaustivamente la estructura de carpetas, el diccionario canónico de entidades y variables, las funciones de dominio y las decisiones arquitectónicas para permitir un traspaso 1:1 hacia frameworks multiplataforma basados en TypeScript (**React Native / Expo** y **Angular / Ionic / Capacitor**) para desplegar la aplicación en **iOS** y Web sin reescribir las reglas de negocio.

---

## 1. Mapeo y Organización Canónica de Carpetas

La arquitectura actual en Android sigue una división limpia por **Features Verticales** y **Core Transversal**. A continuación se detalla cómo se organizan las carpetas en Kotlin y su traducción directa a proyectos en TypeScript:

```
┌──────────────────────────────────────┬──────────────────────────────────────────┬──────────────────────────────────────────┐
│ Android Nativo (Kotlin / Compose)    │ React Native (TypeScript / Expo)         │ Angular (TypeScript / Capacitor / iOS)   │
├──────────────────────────────────────┼──────────────────────────────────────────┼──────────────────────────────────────────┤
│ cl.duoc.iberomuseos/                 │ src/                                     │ src/app/                                 │
│ ├── core/                            │ ├── core/                                │ ├── core/                                │
│ │   ├── accessibility/               │ │   ├── accessibility/ (A11y helpers)    │ │   ├── a11y/ (Directivas / ARIA)        │
│ │   ├── error/                       │ │   ├── errors/ (AppError, ErrorHandler) │ │   ├── errors/ (GlobalErrorHandler)     │
│ │   ├── i18n/                        │ │   ├── i18n/ (i18next / traducciones)   │ │   ├── i18n/ (@ngx-translate o Transloco)│
│ │   ├── network/ (Connectivity)      │ │   ├── network/ (NetInfo + Watchdog)    │ │   ├── network/ (NetworkService)        │
│ │   ├── notification/                │ │   ├── notifications/ (ExpoNotif)       │ │   ├── notifications/ (LocalNotifPlugin)│
│ │   ├── presentation/                │ │   ├── presentation/ (BaseHooks / UDF)  │ │   ├── presentation/ (BaseComponent)    │
│ │   ├── theme/                       │ │   ├── theme/ (Tokens, spacing, colors) │ │   ├── theme/ (SCSS / Tailwind tokens)  │
│ │   └── ui/icons/                    │ │   └── icons/ (SVGs / Icon sets)        │ │   └── icons/ (Lucide / Material SVGs)  │
│ ├── data/                            │ ├── data/                                │ ├── data/                                │
│ │   └── local/                       │ │   └── local/                           │ │   └── local/                           │
│ │       ├── Entities.kt              │ │       ├── schema.ts (WatermelonDB/SQL) │ │       ├── entities.ts (SQLite DDL)     │
│ │       ├── MuseoDaos.kt             │ │       ├── daos/ (Consultas tipadas)    │ │       ├── daos/ (SQLite repositories)  │
│ │       ├── MuseoDatabase.kt         │ │       ├── database.ts (SQLite client)  │ │       ├── database.service.ts          │
│ │       └── OfflineFirstSyncManager  │ │       └── sync-manager.ts              │ │       └── sync-manager.service.ts      │
│ └── features/                        │ ├── features/                            │ ├── features/                            │
│     ├── catalog/                     │ │   ├── catalog/                         │ │   ├── catalog/                         │
│     │   ├── data/                    │ │   │   ├── api / mock-data.ts           │ │   │   ├── services/ catalog.service.ts │
│     │   ├── model/                   │ │   │   ├── models/ catalog.types.ts     │ │   │   ├── models/ catalog.models.ts    │
│     │   ├── ui/ (components/)        │ │   │   ├── components/                  │ │   │   ├── components/ (Standalone)     │
│     │   └── viewmodel/               │ │   │   └── hooks/ useCatalog.ts         │ │   │   └── catalog.store.ts (Signals)   │
│     ├── cart/                        │ │   ├── cart/ (types, store, components) │ │   ├── cart/ (signals store, views)   │
│     ├── checkout/                    │ │   ├── checkout/                        │ │   ├── checkout/                        │
│     ├── orders/                      │ │   ├── orders/                          │ │   ├── orders/                          │
│     ├── shipping/ (Calculator)       │ │   ├── shipping/ (Pure calculator TS)   │ │   ├── shipping/ (ShippingService)      │
│     ├── map/                         │ │   ├── map/ (react-native-maps / OSM)   │ │   ├── map/ (Leaflet / Mapbox OSM)      │
│     ├── podcast/                     │ │   ├── podcast/ (audio player / cards)  │ │   ├── podcast/ (AudioService / views)  │
│     ├── scanner/                     │ │   ├── scanner/ (expo-camera scanner)   │ │   ├── scanner/ (capacitor barcode)     │
│     ├── settings/                    │ │   ├── settings/ (profile, modals)      │ │   ├── settings/ (profile, dialogs)     │
│     └── shell/                       │ │   └── shell/ (Tabs navigation)         │ │   └── shell/ (IonTabs / App shell)     │
└──────────────────────────────────────┴──────────────────────────────────────────┴──────────────────────────────────────────┘
```

---

## 2. Diccionario Canónico de Variables y Modelos de Datos

Todos los modelos de datos en Kotlin están diseñados como clases inmutables (`data class`) y uniones etiquetadas (`sealed interface`). A continuación, se define el contrato canónico en **TypeScript estricto** (`strict: true`, sin `any`):

### 2.1. Catálogo Patrimonial (`catalog.types.ts`)

```typescript
export type CatalogCategory = 'COURSES' | 'MATERIALS' | 'PUBLICATIONS';

export interface CatalogProduct {
  readonly id: string;
  readonly category: CatalogCategory;
  readonly title: string;
  readonly subtitle: string;
  readonly description: string;
  readonly price: number; // Monto entero en CLP (ej: 45000)
  readonly weightKg: number; // Peso físico en kg (0.0 para virtuales)
  readonly isVirtual: boolean; // true si es curso/digital exento de flete
  readonly modalityBadge: string; // Ej: "Virtual · 0 kg" | "Físico · 1.2 kg"
  readonly imageUrl: string;
  readonly ean13: string | null;
}

export type CatalogUiState =
  | { readonly kind: 'Loading' }
  | {
      readonly kind: 'Success';
      readonly allProducts: readonly CatalogProduct[];
      readonly selectedCategory: CatalogCategory | null;
      readonly showAllProducts: boolean;
      readonly maxPriceClp: number | null;
      readonly onlyVirtual: boolean;
      readonly hasActiveFilters: boolean;
    }
  | { readonly kind: 'Empty'; readonly message: string }
  | { readonly kind: 'Error'; readonly message: string; readonly canRetry: boolean };
```

### 2.2. Carrito de Compras Mixto (`cart.types.ts`)

```typescript
export interface CartItem {
  readonly id: string; // Clave primaria de línea en SQLite
  readonly catalogItemId: string; // ID del producto asociado
  readonly modality: string; // "VIRTUAL" | "PHYSICAL"
  readonly type: string; // Categoría ("COURSES", "MATERIALS", etc.)
  readonly title: string;
  readonly meta: string;
  readonly unitPrice: number; // Valor unitario CLP
  readonly quantity: number; // Tope: 1 para cursos, 20 para físicos
  readonly weightKg: number; // Peso unitario en kg
  readonly isVirtual: boolean;
  readonly addedAtEpochMs: number; // Timestamp de inserción para orden estable
  readonly lineTotal: number; // Calculado: unitPrice * quantity
  readonly lineWeightKg: number; // Calculado: weightKg * quantity
}

export interface CartTotals {
  readonly subtotalClp: number;
  readonly totalWeightKg: number;
  readonly physicalItemsCount: number;
  readonly virtualItemsCount: number;
  readonly requiresShipping: boolean;
}
```

### 2.3. Cotizador de Envíos y Couriers (`shipping.types.ts`)

```typescript
export type ShippingDestination = 'CHILE' | 'IBEROAMERICA' | 'INTERNATIONAL';

export type CourierQuoteStatus =
  | { readonly status: 'Available'; readonly totalClp: number }
  | { readonly status: 'Unavailable'; readonly reason: string };

export interface CourierQuote {
  readonly id: string; // "starken" | "chilexpress" | "dhl"
  readonly name: string;
  readonly etaDays: string; // Ej: "2-4 días hábiles"
  readonly status: CourierQuoteStatus;
}
```

### 2.4. Pasarela de Pago y Pedidos (`checkout-orders.types.ts`)

```typescript
export type PaymentMethod =
  | 'WEBPAY_CREDIT'
  | 'WEBPAY_DEBIT'
  | 'MERCADO_PAGO'
  | 'BANK_TRANSFER_SIMULATED';

export type OrderStatus = 'PENDING' | 'IN_PROGRESS' | 'COMPLETED';

export interface OrderLineItem {
  readonly title: string;
  readonly modalityLabel: string;
  readonly priceClp: number;
}

export interface OrderSummary {
  readonly id: string; // "order-UUID"
  readonly code: string; // "#SOL-12345" o "#PED-12345"
  readonly dateLabel: string; // "Hoy · Recién creada (2 ítems)"
  readonly status: OrderStatus;
  readonly courierLabel: string;
  readonly subtotalClp: number;
  readonly shippingClp: number;
  readonly totalClp: number;
  readonly items: readonly OrderLineItem[];
  readonly isRecent?: boolean; // true para resaltar en UI con badge "TU COMPRA"
}
```

### 2.5. Ajustes y Perfil de Usuario (`settings.types.ts`)

```typescript
export type UnitSystem = 'METRIC' | 'IMPERIAL';
export type SettingsLanguageOption = 'ES' | 'PT' | 'EN' | 'ZH';

export interface UserProfile {
  readonly name: string;
  readonly role: string;
  readonly email: string;
  readonly phone: string;
  readonly initials: string;
}

export interface PersonalShippingData {
  readonly streetAndNumber: string;
  readonly cityCommune: string;
  readonly region: string;
  readonly postalCode: string;
  readonly phone: string;
}
```

---

## 3. Diccionario Canónico de Funciones y Lógica de Negocio

Estas funciones representan el **núcleo de dominio** (Domain Layer) y están completamente libres de dependencias de Android, por lo que su traspaso a TypeScript en React Native o Angular es directo:

### 3.1. Motor Algorítmico de Flete (`ShippingCalculator.ts`)

```typescript
export class ShippingCalculatorService {
  /**
   * Calcula el peso volumétrico según norma IATA.
   * Fórmula: (Largo * Ancho * Alto) / FactorVolumetrico (5000)
   */
  public static calculateVolumetricWeight(
    lengthCm: number,
    widthCm: number,
    heightCm: number,
    factor: number = 5000
  ): number {
    if (lengthCm <= 0 || widthCm <= 0 || heightCm <= 0) return 0.0;
    return (lengthCm * widthCm * heightCm) / factor;
  }

  /**
   * Determina el peso tasable: el mayor entre peso físico real y volumétrico.
   */
  public static calculateChargeableWeight(physicalWeightKg: number, volumetricWeightKg: number): number {
    return Math.max(physicalWeightKg, volumetricWeightKg);
  }

  /**
   * Cotiza las 3 empresas de transporte según destino y peso tasable.
   */
  public static calculateQuotes(destination: ShippingDestination, weightKg: number): CourierQuote[] {
    if (weightKg <= 0.0) return [];
    
    // Starken Nacional (Solo Chile)
    const starkenStatus: CourierQuoteStatus = destination === 'CHILE'
      ? { status: 'Available', totalClp: Math.round(3200 + weightKg * 1100) }
      : { status: 'Unavailable', reason: 'Cobertura exclusiva territorio nacional' };

    // Chilexpress Prioritario (Nacional e Iberoamérica)
    const chilexpressStatus: CourierQuoteStatus = destination !== 'INTERNATIONAL'
      ? { status: 'Available', totalClp: Math.round(4500 + weightKg * 1450) }
      : { status: 'Unavailable', reason: 'Destino internacional no cubierto' };

    // DHL Express Internacional (Global)
    const dhlStatus: CourierQuoteStatus = {
      status: 'Available',
      totalClp: Math.round(12000 + weightKg * 4200)
    };

    return [
      { id: 'starken', name: 'Starken Nacional', etaDays: '2-4 días hábiles', status: starkenStatus },
      { id: 'chilexpress', name: 'Chilexpress Prioritario', etaDays: '24-48 hrs', status: chilexpressStatus },
      { id: 'dhl', name: 'DHL Express Internacional', etaDays: '3-6 días hábiles', status: dhlStatus }
    ];
  }
}
```

### 3.2. Formateadores Moneda y Peso (`formatters.ts`)

```typescript
/**
 * Formatea valores CLP con puntos de miles y signo peso.
 * Ejemplo: 45000 -> "$45.000"
 */
export function formatClp(amount: number): string {
  const rounded = Math.round(amount);
  return '$' + rounded.toString().replace(/\B(?=(\d{3})+(?!\d))/g, '.');
}

/**
 * Formatea kilogramos con 2 decimales limpios.
 * Ejemplo: 1.2 -> "1.20", 0 -> "0.00"
 */
export function formatWeight(weightKg: number): string {
  return weightKg.toFixed(2);
}
```

### 3.3. Watchdog de Red y Auto-Reconexión Activa (`NetworkWatchdog.ts`)

```typescript
export class NetworkWatchdog {
  private isOnlineSubject = new BehaviorSubject<boolean>(true);
  private isReconnectingSubject = new BehaviorSubject<boolean>(false);
  private reconnectAttemptSubject = new BehaviorSubject<number>(0);
  private intervalId: any = null;

  public startHeartbeat(probeIntervalMs: number = 2500): void {
    if (this.intervalId) return;
    this.intervalId = setInterval(async () => {
      const hasNet = await this.probeConnection();
      if (this.isOnlineSubject.value !== hasNet) {
        this.isOnlineSubject.next(hasNet);
        if (hasNet) {
          this.reconnectAttemptSubject.next(0);
          this.isReconnectingSubject.next(false);
          this.onConnectionRestored();
        } else {
          this.isReconnectingSubject.next(true);
        }
      }
      if (!hasNet) {
        this.reconnectAttemptSubject.next(this.reconnectAttemptSubject.value + 1);
      }
    }, probeIntervalMs);
  }

  private async probeConnection(): Promise<boolean> {
    try {
      // Intento de socket DNS rápido o HTTP HEAD a endpoint ligero
      const controller = new AbortController();
      const timeoutId = setTimeout(() => controller.abort(), 1200);
      const res = await fetch('https://clients3.google.com/generate_204', {
        method: 'HEAD',
        signal: controller.signal,
        cache: 'no-store'
      });
      clearTimeout(timeoutId);
      return res.status === 204 || res.ok;
    } catch {
      return false;
    }
  }

  private onConnectionRestored(): void {
    // Dispara resincronización de caché SQLite
  }
}
```

---

## 4. Decisiones de Portabilidad hacia React Native (iOS)

Para compilar la aplicación en iOS mediante **React Native / Expo**:

1. **Gestión de Estado (State Management):**
   * *Equivalencia Jetpack Compose `StateFlow`:* Utilizar **Zustand** o **Redux Toolkit**. Zustand es la alternativa más cercana por su mínima verbosidad, inmutabilidad y soporte para subscripciones reactivas.
2. **Persistencia Local (SQLite):**
   * *Equivalencia Room:* Utilizar **Expo SQLite (`expo-sqlite/next`)** o **WatermelonDB**. Permiten mantener exactamente las mismas tablas (`catalog_items`, `cart_items`, `cached_orders`, `favorites`, `sync_metadata`) con soporte para consultas reactivas.
3. **Navegación:**
   * *Equivalencia Jetpack Compose Navigation:* Utilizar **React Navigation (Bottom Tabs + Native Stack)**. Mapear cada `Destination` a un screen stack de React Navigation.
4. **Cámara y Escáner Óptico:**
   * *Equivalencia Camera2 / TextureView:* Utilizar **`expo-camera`** o **`react-native-vision-camera`** con el hook `useCodeScanner` para detección directa de EAN-13 / ISBN en iOS.
5. **Mapas Georreferenciados:**
   * *Equivalencia osmdroid:* Utilizar **`react-native-maps`** configurando el componente `<UrlTile urlTemplate="https://tile.openstreetmap.org/{z}/{x}/{y}.png" />` para conservar el uso libre y gratuito de OpenStreetMap en iOS sin requerir API Keys pagas de Google o Apple.

---

## 5. Decisiones de Portabilidad hacia Angular (iOS / Capacitor)

Para compilar la aplicación en iOS mediante **Angular 19+ / Ionic / Capacitor**:

1. **Gestión de Estado Reactivo:**
   * *Equivalencia StateFlow:* Utilizar **Angular Signals (`signal()`, `computed()`)** o **RxJS (`BehaviorSubject`)**. Cada ViewModel de Kotlin se traduce exactamente en un `Injectable({ providedIn: 'root' }) Service` en Angular.
2. **Persistencia Local (SQLite):**
   * *Equivalencia Room:* Utilizar el plugin oficial **`@capacitor-community/sqlite`**. Permite ejecutar scripts DDL y mantener la base de datos `museo_database.db` intacta en el filesystem de iOS.
3. **Cámara y Escáner Óptico:**
   * *Equivalencia BarcodeScannerDialog:* Utilizar **`@capacitor-mlkit/barcode-scanning`** o `@capacitor/camera` para captura y lectura de códigos de barra en iOS nativo.
4. **Mapas Georreferenciados:**
   * *Equivalencia osmdroid:* Utilizar **Leaflet.js (`L.map`)** con capa de tiles de OpenStreetMap dentro de un componente Angular Standalone.

---

## 6. Inyección de Dependencias y Portabilidad hacia iOS (Hilt vs TypeScript / Swift)

Una consideración arquitectónica clave al evaluar **Hilt** en Android es no contaminar la portabilidad hacia iOS:

* **El Riesgo de Hilt:** Hilt utiliza anotaciones fuertemente acopladas al SDK de Android (`@HiltAndroidApp`, `@AndroidEntryPoint`, `@HiltViewModel`, `@Inject`, `@ApplicationContext`). Si estas anotaciones invaden las entidades, calculadores o repositorios del dominio, un desarrollador de iOS o TypeScript encontrará barreras de lectura, confundiendo la lógica del negocio con la "magia" del compilador de Android.
* **La Regla de Aislamiento (Constructor Injection Universal):**
  * Mantener el dominio puro recibiendo dependencias únicamente mediante parámetros en el constructor estándar de Kotlin (`class CatalogRepository(private val dao: CatalogDao)`).
  * En **Angular (iOS):** Se mapea de forma 100% natural utilizando `@Injectable({ providedIn: 'root' })` con inyección por constructor en TypeScript:
    ```typescript
    @Injectable({ providedIn: 'root' })
    export class CatalogService {
      constructor(private catalogDao: CatalogDao) {}
    }
    ```
  * En **React Native (iOS):** Se resuelve limpiamente mediante React Context Providers (`<CatalogProvider>`) o stores modulares como Zustand.
  * En **Swift Nativo (iOS):** Se mapea directamente con inicializadores basados en protocolos (`init(catalogDao: CatalogDaoProtocol)`).

---

## 7. Verificación de Cumplimiento Normativo (Leyes N.º 21.719 y 19.628)

En cualquiera de las dos plataformas de destino (React Native o Angular para iOS):
* **Cero Captura de Datos Bancarios:** La pasarela opera exclusivamente mediante llaves de transacción de idempotencia (UUID v4) y redirección externa (Chrome Custom Tabs en Android / ASWebAuthenticationSession / SFSafariViewController en iOS).
* **Entorno de Datos Sintéticos:** No se deben transferir datos personales reales; los nombres, direcciones de despacho y solicitudes generadas deben permanecer resguardados localmente en SQLite sin sincronización no consentida a servidores externos.
