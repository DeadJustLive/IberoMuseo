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
