<!-- @pca:start
@id(docs.auditoria_rendimiento)
@kind(doc)
@relates(home.artpanel)
@relates(home.featuredcoursecard)
@relates(home.screen)
@relates(feature.shell)
@relates(app.root)
@relates(splash.screen)
@relates(app.build.gradle)
@desc(Auditoría de rendimiento de movimiento y transiciones: hallazgos, causa raíz y plan de optimización)
@pca:end -->
# Auditoría de Rendimiento — Movimiento y Transiciones

**Fecha:** 18 de octubre de 2026 · **Fase:** F3 (Ejecución por tickets) · **Solicitante:** alumno (percepción de movimiento lento)

> **Conclusión ejecutiva:** no hay configuración errónea ni arquitectura dañada. La app está en su
> estado natural "sin optimizar": tiene poco movimiento propio, se ejecuta casi siempre en
> **build debug** (el más lento de Compose) y carga imágenes de red sin acotar tamaño. Este
> documento registra **todos** los hallazgos identificados, su ubicación exacta, su radio de efecto
> en el grafo PCA y la corrección propuesta. Ninguna corrección está aplicada todavía.

---

## 0. Cómo usar este documento

Cada hallazgo indica su **`@id`** (la ruta en el grafo de impacto). Antes de tocar el archivo
asociado, ejecuta el radio de efecto:

```bash
python tools/pca_annotator.py impact home.artpanel --transitive   # quién depende de ese nodo
python tools/pca_annotator.py impact docs.auditoria_rendimiento   # qué cubre esta auditoría
```

**Prioridad de acción:** mide primero (sección 4); solo corrige los hallazgos que la medición
confirme. El objetivo es evitar "Vibe Coding" también en optimización.

---

## 1. Tablero de hallazgos

| ID | Hallazgo | Archivo (nodo) | Gravedad | ¿Duele en movimiento? |
| :--- | :--- | :--- | :--- | :--- |
| PERF-01 | Medición sobre build **debug** (Compose sin optimizar) | `app.build.gradle` | **Alta** | Sí — es la causa más probable de lo percibido |
| PERF-02 | Interceptor de logging OkHttp declarado en `implementation` (va a release) | `app.build.gradle` | Media | Indirecta (CPU + logcat en cada petición) |
| PERF-03 | `AsyncImage` sin acotar tamaño: obras de Wikimedia a resolución completa en paneles de 145–190 dp | `home.artpanel` · `home.featuredcoursecard` | **Alta** | Sí — picos de memoria → GC → tirones al scroll y al cambiar de pestaña |
| PERF-04 | Coil sin crossfade ni política de cache explícita: la imagen "aparece de golpe" | `home.artpanel` · `home.featuredcoursecard` | Media | Percepción de brusqueza (no pierde frames, pero se siente tosco) |
| PERF-05 | NavHost del Shell sin transiciones explícitas: fade cruzado por defecto (~700 ms) que mantiene ambas pantallas compuestas | `feature.shell` | Media | Sí — el momento más pesado de la app ocurre al tocar una pestaña |
| PERF-06 | `CircularProgressIndicator` (animación infinita por frame) en Splash y en Home Loading | `splash.screen` · `home.screen` | Baja–Media | Sí en emuladores/gama baja mientras el spinner es visible |
| PERF-07 | `logo_museo.png` (768 px / 408 KB) decodificado en un badge de 90 dp | `splash.screen` | Baja | Menor: decodificación desperdiciada en el Splash |
| PERF-08 | `fondo_splash.jpg` (564×846) estirado con `Crop` a pantalla completa | `splash.screen` | Baja | No es jank: es calidad visual blanda en pantallas grandes (ya documentado en T-SPLASH-01) |
| PERF-09 | Release sin R8 (`isMinifyEnabled = false`) y sin Baseline Profile | `app.build.gradle` | Media | Sí en release instalado: arranque y primeros frames más lentos; no existe build "rápido" con qué comparar |
| PERF-10 | Entorno de prueba: emulador sin aceleración / animación de escala del sistema | (entorno, no código) | **Alta** | Sí — puede duplicar o triplicar el frame time percibido |

---

## 2. Detalle por hallazgo

### PERF-01 — Medición sobre build debug
- **Ubicación:** `IberoMuseos/app/build.gradle.kts` (nodo `app.build.gradle`); se manifiesta al
  ejecutar la variante `debug`.
- **Qué pasa:** Compose en debug desactiva optimizaciones del compilador y suma verificaciones
  extra; además el plugin de Compose no tiene métricas/estadísticas configuradas.
- **Por qué duele:** un build debug de Compose puede perder entre 30 % y 50 % de frames frente al
  mismo release. Cualquier medición de "movimiento" tomada sobre debug está contaminada.
- **Corrección:** medir siempre en `assembleRelease` instalado (o `profileable`/`benchmark`), y
  usar debug solo para desarrollar.
- **Radio de efecto:** `python tools/pca_annotator.py impact app.build.gradle --transitive`.

### PERF-02 — Logging de OkHttp fuera de debug
- **Ubicación:** `IberoMuseos/app/build.gradle.kts`, dependencia `libs.okhttp.logging.interceptor`
  declarada como `implementation` (nodo `app.build.gradle`).
- **Qué pasa:** el interceptor de logs viajará al build release y registrará cada petición y
  respuesta en logcat cuando T08 conecte Retrofit.
- **Corrección:** moverla a `debugImplementation` y montar el `OkHttp` con logging solo cuando
  `BuildConfig.DEBUG`.
- **Radio de efecto:** idéntico al anterior (`app.build.gradle`); lo tocará T08.

### PERF-03 — Imágenes de red sin acotar tamaño (hallazgo de código más importante)
- **Ubicación:** `features/home/ui/components/ArtPanel.kt:69` (nodo `home.artpanel`) y
  `features/home/ui/components/FeaturedCourseCard.kt:53` (nodo `home.featuredcoursecard`).
- **Qué pasa:** `AsyncImage(model = panel.imageUrl)` no impone tamaño de decodificación. Coil
  decodificará la obra de Wikimedia a su resolución original (potencialmente miles de píxeles y
  varios MB) solo para pintarla en un panel de 145–190 dp.
- **Por qué duele:** bitmaps gigantes provocan presión sobre la memoria Java/Nativa, ciclos de
  recolección de basura visibles como tirones durante el scroll del Home y durante el fundido de
  cambio de pestaña (ahí las 4 imágenes coexisten).
- **Corrección:** pasar el tamaño del panel a la petición, p. ej.
  `AsyncImage(model = ImageRequest.Builder(LocalPlatformContext.current).data(panel.imageUrl).size(panelWidthPx, panelHeightPx).build(...))`
  o usar `Modifier.size()` derivado de `panelHeight`. Mantener el fallback de color actual.
- **Radio de efecto:** `python tools/pca_annotator.py impact home.artpanel --transitive` (llega a
  `home.screen`, `home.route`, `home.previews`).

### PERF-04 — Coil sin crossfade ni política de cache
- **Ubicación:** mismos nodos que PERF-03.
- **Qué pasa:** no hay `ImageLoader` configurado: se usa el por defecto de Coil 3, sin crossfade y
  sin reglas de cache visibles en el código.
- **Por qué duele:** la imagen entra de forma abrupta al terminar la descarga; en la primera carga
  del Home (justo después del fundido del Splash) se percibe como un "parpadeo" de contenido.
- **Corrección:** definir un `ImageLoader` único (en la `Application` o vía `Singleton`) con
  `crossfade(true)` (≈200 ms) y cache en disco/memoria por defecto documentada.
- **Radio de efecto:** igual que PERF-03.

### PERF-05 — Transiciones por defecto en el NavHost del Shell
- **Ubicación:** `features/shell/ui/MuseoShell.kt:115` (nodo `feature.shell`).
- **Qué pasa:** el `NavHost` de pestañas no declara `enterTransition`/`exitTransition`, por lo que
  usa los defaults de `navigation-compose` (~700 ms de fade cruzado). Durante la transición,
  pantalla saliente y entrante permanecen compuestas a la vez.
- **Por qué duele:** al tocar "Catálogo" o "Mapa", el frame budget carga Home (con sus imágenes de
  red) + la pantalla destino simultáneamente durante 0,7 s. Es el momento más pesado actual.
- **Corrección:** declarar transiciones explícitas y más cortas p. ej.
  `fadeIn(tween(220)) / fadeOut(tween(180))` (o `EnterTransition.None` para un cambio de pestaña
  instantáneo tipo Material 3 "top-level destinations"): Material 3 recomienda transiciones
  sutiles o nulas entre pestañas de primer nivel.
- **Radio de efecto:** `python tools/pca_annotator.py impact feature.shell --transitive`
  (llega a `home.route`, `settings.route` y las pantallas montadas en ese NavHost).
- **Nota:** el NavHost raíz (`app.root`, fundido de 400 ms Splash→Shell) está bien dimensionado;
  no forma parte del problema.

### PERF-06 — Spinners de animación infinita
- **Ubicación:** `features/splash/ui/SplashScreen.kt:152` (nodo `splash.screen`) y
  `features/home/ui/HomeScreen.kt:65` (nodo `home.screen`).
- **Qué pasa:** `CircularProgressIndicator` anima cada frame mientras está en pantalla (es su
  comportamiento estándar, no un error).
- **Por qué duele:** en emulador o gama baja, una animación infinita sobre fondos complejos (el
  Splash dibuja imagen + degradado) consume frame budget de forma continua.
- **Corrección:** no hay que quitarlo; si la medición lo confirma, se puede bajar la frecuencia
  con `LinearProgressIndicator` indeterminado o dejarlo como está y desactivar animaciones en el
  emulador. Es el hallazgo de menor prioridad.
- **Radio de efecto:** `impact splash.screen --transitive` / `impact home.screen --transitive`.

### PERF-07 — Logo sobredimensionado para su badge
- **Ubicación:** `features/splash/ui/SplashScreen.kt:113` (nodo `splash.screen`), recurso
  `res/drawable/logo_museo.png` (768 px, 408 KB).
- **Qué pasa:** se decodifica un bitmap de 768 px para renderizarlo dentro de un badge de 90 dp.
- **Por qué duele:** decodificación y memoria desperdiciadas en el arranque (una sola vez).
- **Corrección:** generar una variante `logo_museo` a densidad `xxhdpi`/`xxxhdpi` razonable
  (~270–360 px) sin tocar el original usado por el Splash si el alumno quiere conservarlo íntegro.
- **Radio de efecto:** `impact splash.screen --transitive`.

### PERF-08 — Fondo del Splash blando (calidad, no rendimiento)
- **Ubicación:** `features/splash/ui/SplashScreen.kt:69-74` (nodo `splash.screen`), recurso
  `res/drawable/fondo_splash.jpg` (564×846).
- **Qué pasa:** ya documentado en `T-SPLASH-01`: se usa tal cual con `ContentScale.Crop` y se verá
  blando en pantallas grandes. **No provoca tirones**; se lista aquí para cerrar el diagnóstico
  completo del "movimiento" del Splash.
- **Corrección opcional:** reemplazar por una imagen de mayor resolución cuando el alumno decida.

### PERF-09 — Release sin optimizar y sin Baseline Profile
- **Ubicación:** `IberoMuseos/app/build.gradle.kts`, bloque `buildTypes.release` (nodo
  `app.build.gradle`).
- **Qué pasa:** `isMinifyEnabled = false` (sin R8 ni shrink de recursos) y no existe módulo de
  Baseline Profile (`androidx.profileinstaller`).
- **Por qué duele:** R8 y los Baseline Profiles son justo lo que acelera el primer arranque y los
  primeros frames de una app Compose en dispositivos reales; sin ellos, el release instalado no
  rinde como podría.
- **Corrección (T21 — Auditoría de Calidad):** activar `isMinifyEnabled = true` +
  `isShrinkResources = true` con proguard conservando Gson/Retrofit, y agregar
  `androidx.profileinstaller` (+ macrobenchmark si hay tiempo).
- **Radio de efecto:** `impact app.build.gradle --transitive`.

### PERF-10 — Entorno de medición (no es código)
- **Qué pasa:** un emulador sin GPU/VTx o con "escala de animación" del sistema en 0,5× o 2×
  distorsiona por completo la percepción de suavidad.
- **Corrección:** medir en dispositivo físico real o emulador con aceleración de GPU; mantener la
  escala de animación en 1×. Es la primera causa a descartar antes de tocar una sola línea.

---

## 3. Lo que NO es un problema (revisado y descartado)

Para no perseguir fantasmas, esto se auditó y está **correcto**:

- **Arquitectura:** MVVM + UDF + `StateFlow` + stateless composables; sin estado mutable global.
- **Recomposición:** no hay efectos sin `key`, ni bucles de recomposición, ni asignaciones por
  frame dentro de `composition`.
- **Home:** `LazyColumn` con `key` por ítem y `contentPadding` propio — correcto.
- **Corrutinas:** los ViewModels usan `viewModelScope` con `delay` simulado; nada gira en el hilo
  principal.
- **Arranque:** `themes.xml` con `windowBackground` oscuro ya evita el destello blanco entre el
  arranque y el primer frame de Compose (buena práctica ya aplicada).
- **Splash→Shell:** el fundido raíz de 400 ms en `app.root` está bien dimensionado.

---

## 4. Protocolo de medición (obligatorio antes de corregir)

1. **Entorno:** dispositivo físico o emulador con GPU; escala de animación 1× (ajustes del
   emulador o `adb shell settings put global transition_animation_scale 1`).
2. **Build:** `./gradlew :app:assembleRelease` e instalar el APK (o comparar debug vs release para
   confirmar PERF-01).
3. **Captura de frames:**
   ```bash
   adb shell dumpsys gfxinfo cl.duoc.iberomuseos framestats   # buscar frames > 16,7 ms
   ```
4. **Recomposición:** Android Studio → Layout Inspector → activar "Recomposition counts" y recorrer
   Home + cambio de pestañas + Splash.
5. **Objetivo numérico:** < 1 % de frames perdidos en la navegación normal (Janky frames = 0 en
   navegación de pestañas).

---

## 5. Plan sugerido (requiere aprobación del alumno antes de ejecutar)

> Propuesta de ticket nuevo **`T-PERF-01`** — Optimización de Movimiento y Transiciones (Sprint 4,
> junto a T21 Auditoría de Calidad), con estas micro-tareas en orden:

1. Medir con el protocolo de la sección 4 y registrar la línea base en este documento.
2. PERF-03: acotar el tamaño de decodificación de `AsyncImage` en `ArtPanel` y `FeaturedCourseCard`.
3. PERF-04: `ImageLoader` único con crossfade.
4. PERF-05: transiciones explícitas y cortas en el NavHost del Shell.
5. PERF-02/PERF-09: mover logging a `debugImplementation` y activar R8 + profileinstaller en release.
6. PERF-07: variante de baja resolución del logo (opcional, sujeto a aprobación visual).
7. Re-medir y cerrar la auditoría con los números antes/después en la sección 4.

**Fuera de alcance por ahora:** PERF-06 (dejar como está salvo que la medición lo condene) y
PERF-08 (decisión visual del alumno).
