@echo off
setlocal EnableExtensions

echo ============================================================================
echo   IberoMuseos - Ejecucion y Validacion de Pruebas Unitarias (JUnit + Maven)
echo ============================================================================
echo.

pushd "%~dp0IberoMuseos" >nul
echo [1/2] Ejecutando pruebas unitarias Android (testDebugUnitTest)...
call gradlew.bat testDebugUnitTest --console=plain
set "ANDROID_EXIT=%ERRORLEVEL%"
popd >nul

echo.
echo [2/2] Resumen detallado por suite Android (XML test-results):
powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "$dir = '%~dp0IberoMuseos\app\build\test-results\testDebugUnitTest';" ^
  "if (-not (Test-Path $dir)) { Write-Host '[WARN] No se encontro carpeta de resultados XML.' -ForegroundColor Yellow; exit 0 };" ^
  "$files = Get-ChildItem -Path $dir -Filter 'TEST-*.xml' | Sort-Object Name;" ^
  "$total = 0; $fails = 0; $errs = 0; $skip = 0;" ^
  "foreach ($f in $files) {" ^
  "  [xml]$x = Get-Content $f.FullName;" ^
  "  $ts = $x.testsuite;" ^
  "  $t = [int]$ts.tests; $fa = [int]$ts.failures; $er = [int]$ts.errors; $sk = [int]$ts.skipped;" ^
  "  $total += $t; $fails += $fa; $errs += $er; $skip += $sk;" ^
  "  $short = $ts.name -replace '^cl\.duoc\.iberomuseos\.','';" ^
  "  $status = if ($fa -eq 0 -and $er -eq 0) { '[PASS]' } else { '[FAIL]' };" ^
  "  $color = if ($fa -eq 0 -and $er -eq 0) { 'Green' } else { 'Red' };" ^
  "  Write-Host ('  {0} {1,-55} tests={2} fail={3} err={4} ({5}s)' -f $status, $short, $t, $fa, $er, $ts.time) -ForegroundColor $color;" ^
  "}" ^
  "Write-Host '----------------------------------------------------------------------------';" ^
  "Write-Host ('  TOTAL ANDROID: {0} suites | {1} tests | {2} fallos | {3} errores | {4} omitidos' -f $files.Count, $total, $fails, $errs, $skip) -ForegroundColor Cyan;"

echo.
where mvn >nul 2>&1
if not errorlevel 1 (
    echo [EXTRA] Maven detectado. Ejecutando pruebas backend service-identity y service-payment-flow...
    call mvn -f "%~dp0backend\service-identity\pom.xml" test -q
    call mvn -f "%~dp0backend\service-payment-flow\pom.xml" test -q
) else (
    echo [INFO] Maven no detectado en PATH global ^(omitido; usa backend\start-backend.bat si necesitas compilar backend^).
)

echo.
if "%ANDROID_EXIT%"=="0" (
    echo [OK] TODAS LAS PRUEBAS UNITARIAS ANDROID PASARON AL 100%%.
    echo      Reporte HTML: IberoMuseos\app\build\reports\tests\testDebugUnitTest\index.html
) else (
    echo [ERROR] Fallaron pruebas unitarias Android ^(codigo %ANDROID_EXIT%^). Revisa el detalle arriba.
)
echo ============================================================================
pause
exit /b %ANDROID_EXIT%
