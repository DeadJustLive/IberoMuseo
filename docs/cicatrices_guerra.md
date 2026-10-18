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
