# Registro de Cicatrices de Guerra (Learning Loop)

> **Instrucción para la IA:** Si el proyecto falla, debes consultar este archivo para ver si cometiste este error en el pasado. Si resolvemos un bug complejo, debes agregar el error aquí siguiendo el formato estricto.

## Errores Registrados

```markdown
// @learn-error id='EJEMPLO-001'
// input='Intentar hacer un fetch a Supabase sin el token JWT en las Edge Functions'
// expected='Que la base de datos rechace la solicitud'
// actual='Error silencioso 500 sin mensaje descriptivo'
// fix='Siempre inyectar el Authorization Header con el Bearer Token extraído del contexto de Deno.'
```

*(El alumno y la IA añadirán más errores debajo de esta línea durante el desarrollo del Taller 4)*

```markdown
// @learn-error id='KB-001'
// input='Usar KSP (Room) con el Kotlin built-in de AGP 9 en el módulo :app'
// expected='compileDebugKotlin compila sin errores'
// actual='Error: "Using kotlin.sourceSets DSL to add Kotlin sources is not allowed with built-in Kotlin" (KSP agrega app/build/generated/ksp/** al source set [debug])'
// fix='Agregar android.disallowKotlinSourceSets=false en gradle.properties (ruta oficial de AGP). Alternativa deprecada y eliminada en AGP 10: android.builtInKotlin=false + android.newDsl=false.'
```

```markdown
// @learn-error id='KB-002'
// input='Interpretar los colores de mockups/_tokens.css (azul/plano) como la identidad visual real'
// expected='Una sola fuente de verdad cromática'
// actual='Contradicción entre _tokens.css (placeholder azul) y mockups/design.md (identidad dorada/oscura)'
// fix='Los mockups definen ESTRUCTURA; los colores reales son mockups/design.md. El tema es dark-only global.'
```

```markdown
// @learn-error id='KB-003'
// input='Fijar el @limit de un archivo nuevo justo en su tamaño estimado (p. ej. 160 líneas)'
// expected='Un freno de tamaño útil que no condicione el estilo del código'
// actual='El subagente comprimió varias llamadas en líneas de 183 y 243 columnas para caber exactamente en 160'
// fix='Fijar el @limit con ~10% de holgura y ajustarlo tras la primera compilación; un límite exacto empuja a comprimir en lugar de a extraer componentes o refactorizar.'
```

```markdown
// @learn-error id='KB-004'
// input='Confiar en el grafo sin verificar: pca_annotator._assign sobrescribía meta["relates"] en cada línea @relates(...) repetida'
// expected='Varias líneas @relates(a) @relates(b) acumulan ambas relaciones (lo que documenta docs/sistema_anotaciones.md)'
// actual='Solo sobrevivía la última relación de cada bloque: el grafo mostraba 67 aristas en lugar de 167 y `impact <id>` devolvía vacío para nodos con dependientes reales'
// fix='Acumular en _assign (append + dedupe preservando orden). Lección: tras cambiar el parser del anotador, comparar el conteo de nodos/aristas del grafo y probar `impact` sobre un nodo conocido.'
```

```markdown
// @learn-error id='KB-005'
// input='Marcar T09-01/T09-02 como "Hecho" sin ejecutar compileDebugKotlin'
// expected='Todo ticket "Hecho" compila y pasa pca_annotator check (Definition of Done)'
// actual='El código nunca compiló: (1) CatalogUiState redeclarado (sealed interface en CatalogUiState.kt vs data class en CatalogScreen.kt), (2) tokens de espaciado inexistentes (spacing.medium/small/extraSmall cuando Spacing solo expone xxs/xs/sm/md/lg/xl/xxl), (3) stub duplicado en CatalogRoute.kt, (4) estructura plana inconsistente con el patrón ui/viewmodel/data/model/ de home/splash/settings/map'
// fix='Nunca marcar "Hecho" sin compilar. Verificar los tokens reales del tema (core/theme/Spacing.kt) antes de usarlos. Mantener la estructura por subcarpetas (ui/, viewmodel/, data/, model/, ui/components/) coherente entre features.'
```

```markdown
// @learn-error id='KB-006'
// input='Importar Dialog y DialogProperties desde androidx.compose.material3 en FilterFullScreenDialog'
// expected='Compilar: Dialog y DialogProperties se importan de androidx.compose.ui.window (material3 solo ofrece AlertDialog)'
// actual='Error de compilación: unresolved reference Dialog / DialogProperties'
// fix='Importar Dialog y DialogProperties desde androidx.compose.ui.window.'
```

```markdown
// @learn-error id='KB-007'
// input='Verificar dao.count() == 0 en attachDao() para sembrar datos de muestra en Carrito y Favoritos'
// expected='Al vaciar el carrito o desmarcar todos los favoritos, deben mantenerse vacíos permanentemente entre reinicios'
// actual='Al vaciar la tabla Room y reiniciar la app, dao.count() volvía a ser 0 y re-sembraba automáticamente los productos de ejemplo, impidiendo dejar el carrito o favoritos en 0'
// fix='Adoptar Room como única fuente de verdad (SSOT): no resembrar artificialmente al vaciar, arrancar con listas limpias reales, usar ORDER BY explícito para evitar desorden de filas y limitar cantidades según el tipo (Cursos: máx 1, Físicos: máx 20).'
```
// actual='Unresolved reference Dialog / DialogProperties y cascada de "@Composable invocations can only happen from the context of a @Composable function"'
// fix='Usar import androidx.compose.ui.window.Dialog y import androidx.compose.ui.window.DialogProperties. El patrón CMP-PAT-01 de docs/reglas_ui.md omite los imports: verificarlos contra el material3 real del proyecto (1.4.0) antes de copiar el snippet.'
```

```markdown
// @learn-error id='KB-008'
// input='Usar org.json.JSONObject en modelos o parsers de dominio que se ejecutan en testDebugUnitTest (JVM local)'
// expected='JSONObject parsea el texto JSON y extrae campos normalmente en pruebas unitarias'
// actual='Runtime stub de android.jar en la JVM: JSONObject retorna stubs vacíos o falla silenciosamente en tests locales sin emulador'
// fix='Utilizar com.google.gson.JsonParser para parsing de JSON en capas de utilidades/dominio compartidas con tests unitarios JUnit puros.'
```

```markdown
// @learn-error id='KB-009'
// input='Usar Box(Modifier.weight(1f).fillMaxHeight()) dentro de NavigationBar en el slot bottomBar de Scaffold'
// expected='El botón central ocupa el alto estándar de 80dp de la barra'
// actual='Scaffold mide bottomBar con constraints de altura no acotada (0..screenHeight); fillMaxHeight() expande la NavigationBar a pantalla completa, bloqueando la vista y dejándola centrada'
// fix='Usar NavigationBarItem estándar para el botón central (con Surface circular en el slot icon) o fijar altura finita sin fillMaxHeight().'
```
