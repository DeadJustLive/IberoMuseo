$ruta = Join-Path (Get-Location) "IberoMuseos\app\src\main\java\cl\duoc\iberomuseos\core\format\ClpFormat.kt"
$txt = @'
// @pca:start
// @id(core.format.clp)
// @kind(util)
// @limit(lines: 40)
// @contract(helpers: formatThousands, formatClpAmount)
// @desc(Formateo único de montos en pesos chilenos (separador de miles con punto), compartido por todas las features)
// @pca:end
package cl.duoc.iberomuseos.core.format

import kotlin.math.abs

/** Agrupa miles con punto: `1234567` -> `1.234.567`. Soporta negativos. */
fun formatThousands(value: Long): String {
    val sign = if (value < 0) "-" else ""
    val grouped = abs(value).toString().reversed().chunked(3).joinToString(".").reversed()
    return sign + grouped
}

/** Formatea un monto en CLP con símbolo: `45000` -> `$45.000`. */
fun formatClpAmount(value: Long): String = "\$" + formatThousands(value)
'@
[System.IO.File]::WriteAllText($ruta, $txt, (New-Object System.Text.UTF8Encoding($false)))