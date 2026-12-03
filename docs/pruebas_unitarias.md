<!-- @pca:start
@id(docs.pruebas_unitarias)
@kind(doc)
@relates(docs.index)
@relates(app.build.gradle)
@desc(Ubicación de pruebas unitarias, patrón JUnit4 + Kotest + MockK + Coroutines Test y guía paso a paso para ejecutarlas en Android Studio)
@pca:end -->
# Pruebas Unitarias — Ubicación y Guía de Ejecución en Android Studio

> **Módulo:** `IberoMuseos/app/src/test/java/cl/duoc/iberomuseos/`  
> **Stack de pruebas:** JUnit 4 (`4.13.2`) · Kotest Assertions (`5.9.1`) · MockK (`1.13.16`) · `kotlinx-coroutines-test` (`1.10.2`) · JaCoCo

---

## 1. Ubicación de las Pruebas Unitarias

Todas las pruebas unitarias se ejecutan en la **JVM del PC (sin emulador)** y residen bajo:

```text
IberoMuseos/app/src/test/java/cl/duoc/iberomuseos/
├── core/
│   ├── CoreAndUtilsTest.kt                 # Utilidades base y helpers
│   ├── error/ErrorMapperTest.kt            # Mapeo de excepciones HTTP/red a AppError
│   └── network/error/SafeApiCallTest.kt    # Envoltorio seguro de llamadas Retrofit
├── data/
│   ├── catalog/AssetCatalogSourceTest.kt   # Lectura y parseo del catálogo JSON local
│   └── synthetic/SyntheticDataFormatTest.kt# Validación de datos sintéticos
├── features/
│   ├── admin/viewmodel/
│   │   ├── AdminCatalogViewModelTest.kt    # CRUD catálogo admin, offline lock y MockK API
│   │   └── AdminRequestsViewModelTest.kt   # Aprobación/rechazo de solicitudes y HTTP 401
│   ├── auth/
│   │   └── AuthViewModelTest.kt            # Login, registro por rol y validaciones con MockK
│   ├── cart/
│   │   ├── CartSessionStoreTest.kt         # Persistencia de estado de sesión del carrito
│   │   └── data/InMemoryCartRepositoryTest.kt # Contrato CartRepository (CRUD en StateFlow)
│   ├── catalog/
│   │   ├── CartAndCatalogViewModelTest.kt  # Flujo catálogo y carrito
│   │   ├── FavoritesLogicTest.kt           # Lógica de lista de deseos
│   │   └── ItemDetailViewModelTest.kt      # Detalle y conversión CLP → USD/EUR
│   ├── home/
│   │   └── HomeViewModelTest.kt            # Curso destacado + Artic API simulada con MockK
│   ├── map/
│   │   └── MapAndSplashViewModelTest.kt    # Museos georreferenciados y Splash
│   ├── orders/
│   │   ├── OrdersAndCheckoutTest.kt        # Flujo de checkout y generación de orden
│   │   └── OrdersViewModelTest.kt          # Historial y estados de solicitudes
│   ├── podcast/PodcastLogicTest.kt         # Lógica del reproductor de podcast
│   ├── scanner/
│   │   ├── HeritageQrParsingTest.kt        # Decodificación de QR patrimoniales JSON
│   │   └── LabBarcodeOptionTest.kt         # Opciones de laboratorio EAN-13/QR
│   ├── settings/SettingsViewModelTest.kt   # Diagnóstico, perfil y cierre de sesión
│   └── shipping/
│       ├── ShippingCalculatorTest.kt       # Motor algorítmico Starken / Chilexpress / DHL
│       └── viewmodel/ShippingViewModelTest.kt # Estados Success / Loading / Error con corrutinas
└── testutil/
    └── MainDispatcherRule.kt               # Regla JUnit para reemplazar Dispatchers.Main
```

### Capa 3 (Pruebas Instrumentadas de UI en Compose — `src/androidTest/`)

Requiere un **emulador o teléfono conectado**:

```text
IberoMuseos/app/src/androidTest/java/cl/duoc/iberomuseos/
└── features/shipping/ui/
    └── ShippingScreenTest.kt               # Compose UI Test (Loading, Success couriers, Error + caché)
```

---

## 2. Patrón Utilizado (Acorde al Ejemplo Oficial de la Asignatura)

Las pruebas siguen el mismo patrón de `docs/Rubricas/ejemplos/108 Fuente Ejemplo Pruebas Unitarias en Aplicaciones Móviles`:

1. **Inyección de dependencias por constructor con valores por defecto:**
   Los `ViewModel` y repositorios reciben sus dependencias (`IberoMuseosApiService`, `ArticMuseumApiService`, `CartRepository`, `CoroutineDispatcher`) por constructor, permitiendo reemplazarlas por *mocks* o *fakes* en `src/test` sin alterar la app en producción.
2. **Simulaciones con MockK (`mockk`, `coEvery`, `coVerify`, `coAnswers`):**
   - `mockk<IberoMuseosApiService>()` crea una API falsa sin tráfico HTTP real.
   - `coEvery { ... } returns ...` programa respuestas de funciones `suspend`.
   - `coEvery { ... } coAnswers { delay(1_000); ... }` simula latencia de red en tiempo virtual.
   - `coVerify(exactly = 1) { ... }` verifica que el endpoint fue invocado.
3. **Verificaciones legibles con Kotest (`io.kotest.matchers`):**
   - `shouldBe`, `shouldHaveSize`, `shouldContain`, `shouldBeEmpty`, `shouldBeInstanceOf<T>()`.
4. **Control de corrutinas (`kotlinx-coroutines-test`):**
   - `@Before prepararCorrutinas()` ejecuta `Dispatchers.setMain(StandardTestDispatcher())`.
   - `@After restaurarCorrutinas()` ejecuta `Dispatchers.resetMain()`.
   - `runTest { ... }` con `runCurrent()` (para verificar estados intermedios como `Loading`) y `advanceUntilIdle()` (para completar todas las corrutinas pendientes).
5. **Estructura Preparar → Actuar → Verificar** en cada método `@Test`.

---

## 3. Cómo Ejecutar las Pruebas en Android Studio

### Opción A: Ejecutar TODAS las pruebas unitarias
1. Abre la carpeta **`IberoMuseos`** en **Android Studio**.
2. Espera a que termine **Gradle Sync** (barra inferior sin procesos activos).
3. En el panel izquierdo (**Project**), cambia la vista superior a **Project** o **Android**.
4. Navega hasta la carpeta de pruebas unitarias:
   - En vista **Android**: `app` → `java` → `cl.duoc.iberomuseos (test)`.
   - En vista **Project**: `IberoMuseos/app/src/test/java/cl/duoc/iberomuseos`.
5. Haz **clic derecho** sobre la carpeta `cl.duoc.iberomuseos (test)` y selecciona **Run 'Tests in 'cl.duoc.iberomuseos''**.
6. Se abrirá el panel inferior **Run** mostrando el árbol de clases y pruebas en verde (`Tests passed`).

### Opción B: Ejecutar una clase o un test específico
1. Abre cualquier archivo de prueba (por ejemplo, `AuthViewModelTest.kt` o `AdminCatalogViewModelTest.kt`).
2. Haz clic en el ícono verde **▶** en el margen izquierdo (gutter):
   - Junto a `class ...Test` → ejecuta **todas las pruebas de esa clase**.
   - Junto a `@Test fun ...` → ejecuta **solo esa prueba individual**.
3. Si aparece el selector de configuración, elige el ícono de **JUnit** (no Android Instrumented Test).

### Opción C: Ejecutar desde la Terminal de Android Studio (con reporte HTML y JaCoCo)
Abre la pestaña **Terminal** dentro de Android Studio (ubicada en `IberoMuseos/`) y ejecuta:

```powershell
.\gradlew.bat testDebugUnitTest jacocoTestReport
```

Para ejecutar las pruebas instrumentadas de UI (`src/androidTest/`, con emulador encendido):

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

Los reportes generados se pueden abrir directamente en el navegador:
- **Resultados JUnit HTML:** `IberoMuseos/app/build/reports/tests/testDebugUnitTest/index.html`
- **Cobertura JaCoCo HTML:** `IberoMuseos/app/build/reports/jacoco/jacocoTestReport/html/index.html`

---

## 4. Guía Rápida para la Defensa (Evaluación Parcial 5)

- **¿Qué se prueba?** Lógica de negocio en `ViewModel`s, `Repository` (`InMemoryCartRepository`), `ShippingCalculatorService`, mapeo de errores y parseo de QR/JSON.
- **¿Qué se mockea y cómo?** Las interfaces Retrofit (`IberoMuseosApiService`, `ArticMuseumApiService`) se simulan con `mockk()` y `coEvery` / `coVerify` para no depender de Internet ni del backend levantado durante la ejecución de los tests.
- **¿Por qué corren sin emulador?** Porque están en `app/src/test/` (JVM local) y reemplazan `Dispatchers.Main` de Android por `StandardTestDispatcher()` en `@Before` / `@After`.

---

## 5. Proceso Paso a Paso para Crear Nuevas Pruebas (3 Capas MVVM)

Esta guía resume el procedimiento exacto para agregar pruebas a cualquier módulo nuevo (útil tanto para desarrollo como para la modificación en vivo de la defensa).

### Paso 1: Verificar dependencias en Gradle
- **`IberoMuseos/gradle/libs.versions.toml`** y **`IberoMuseos/app/build.gradle.kts`** ya incluyen:
  - Para pruebas unitarias (`src/test/`): `junit`, `kotest-assertions-core`, `kotlinx-coroutines-test` y `mockk` con `testImplementation(...)`.
  - Para pruebas de UI (`src/androidTest/`): `androidx.test.ext:junit`, `androidx.test.espresso:espresso-core`, `androidx.compose.ui:ui-test-junit4` (`androidTestImplementation(...)`) y `androidx.compose.ui:ui-test-manifest` (`debugImplementation(...)`).
- Si agregas una librería nueva, ejecuta **Sync Now** en Android Studio.

### Paso 2: Hacer testeable el código (Inyección por constructor)
- Evita instanciar la API o el repositorio dentro de la clase. Recíbelos por constructor con **valor por defecto** para que la app funcione igual en producción:
  ```kotlin
  class MiViewModel(
      private val api: IberoMuseosApiService = NetworkClient.backendApi,
      private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
  ) : ViewModel()
  ```
- En las pantallas Compose (`Screen`), mantén el Composable **stateless** recibiendo `uiState` y *callbacks* (`onRetry`, `onSubmit`, etc.), lo que permite renderizar cualquier estado en `src/androidTest/` sin necesitar red ni base de datos.

### Paso 3: Crear la prueba según la capa

#### Capa 1 — `Repository` / `DataSource` (`IberoMuseos/app/src/test/...`)
1. Crea `<Nombre>RepositoryTest.kt` en el mismo paquete que el repositorio.
2. Simula la API o fuente con `mockk<IberoMuseosApiService>()`.
3. Escribe al menos 3 casos (**Preparar → Actuar → Verificar**):
   - Caso exitoso (`coEvery { ... } returns ...`, `resultado shouldBe esperado`, `coVerify(exactly = 1) { ... }`).
   - Caso de filtrado / consulta por ID.
   - Caso de error de red (`coEvery { ... } throws IOException(...)`, `shouldThrow<IOException> { ... }`).

#### Capa 2 — `ViewModel` (`IberoMuseos/app/src/test/...`)
1. Crea `<Nombre>ViewModelTest.kt` en el mismo paquete que el `ViewModel`.
2. Configura `@Before prepararCorrutinas()` con `Dispatchers.setMain(testDispatcher)` y `@After restaurarCorrutinas()` con `Dispatchers.resetMain()` usando `StandardTestDispatcher()`.
3. Escribe al menos 3 casos usando `runTest(testDispatcher)`:
   - Carga exitosa (`advanceUntilIdle()`, `uiState.value.shouldBeInstanceOf<UiState.Success>()`).
   - Estado intermedio de carga (`coAnswers { delay(1_000); datos }` + `runCurrent()` para verificar `Loading`, luego `advanceUntilIdle()`).
   - Manejo de error (`throws ...`, verificar estado `Error` y que la app no se caiga).

#### Capa 3 — `Screen` / UI Compose (`IberoMuseos/app/src/androidTest/...`)
1. Crea `<Nombre>ScreenTest.kt` bajo `IberoMuseos/app/src/androidTest/java/cl/duoc/iberomuseos/...`.
2. Declara `@get:Rule val composeRule = createComposeRule()`.
3. Crea un helper `mostrarPantalla(uiState)` que envuelva el Composable en `IberoMuseosTheme { ... }`.
4. Escribe al menos 3 casos verificando nodos visibles en pantalla:
   - Estado `Loading`: `composeRule.onNodeWithText("...").assertIsDisplayed()`.
   - Estado `Success`: textos o tarjetas esperadas visibles.
   - Estado `Error`: mensaje de error y botón de reintento/caché visibles.

### Paso 4: Compilar y verificar
- **Unitarias (sin emulador):**
  ```powershell
  .\gradlew.bat testDebugUnitTest jacocoTestReport
  ```
- **Instrumentadas de UI (solo compilación sin emulador):**
  ```powershell
  .\gradlew.bat compileDebugAndroidTestKotlin
  ```
- **Instrumentadas de UI (ejecución en emulador conectado):**
  ```powershell
  .\gradlew.bat connectedDebugAndroidTest
  ```
