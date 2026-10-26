$ruta = Join-Path (Get-Location) "IberoMuseos\app\src\test\java\cl\duoc\iberomuseos\core\format\ClpFormatTest.kt"
$txt = @'
// @pca:start
// @id(test.format.clp)
// @kind(test)
// @limit(lines: 40)
// @contract(tests: miles, cero, negativos, simbolo)
// @relates(core.format.clp)
// @desc(Pruebas JVM del formateo de montos CLP)
// @pca:end
package cl.duoc.iberomuseos.core.format

import org.junit.Assert.assertEquals
import org.junit.Test

class ClpFormatTest {
    @Test fun agrupaMilesConPunto() = assertEquals("1.234.567", formatThousands(1_234_567))
    @Test fun numeroCortoNoLlevaPunto() = assertEquals("999", formatThousands(999))
    @Test fun cero() = assertEquals("0", formatThousands(0))
    @Test fun negativoConservaSigno() = assertEquals("-1.234", formatThousands(-1_234))
    @Test fun negativoCortoNoGeneraPuntoSuelto() = assertEquals("-123", formatThousands(-123))
    @Test fun anteponeSimboloPeso() = assertEquals("\$45.000", formatClpAmount(45_000))
}
'@
[System.IO.File]::WriteAllText($ruta, $txt, (New-Object System.Text.UTF8Encoding($false)))