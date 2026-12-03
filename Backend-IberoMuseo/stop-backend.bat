@echo off
setlocal EnableExtensions

echo ============================================================================
echo   IberoMuseos Backend - Detencion Limpia (Docker + Procesos Locales Java)
echo ============================================================================

pushd "%~dp0" >nul
if exist "docker-compose.yml" (
    where docker >nul 2>&1
    if not errorlevel 1 (
        docker compose down --remove-orphans >nul 2>&1
        if errorlevel 1 docker-compose down --remove-orphans >nul 2>&1
        echo [OK] Contenedores Docker Compose detenidos.
        timeout /t 2 /nobreak >nul
    )
)
popd >nul

powershell -NoProfile -ExecutionPolicy Bypass -Command ^
  "$ports = @(8080, 8081, 8082, 8083, 8084);" ^
  "$conns = Get-NetTCPConnection -LocalPort $ports -State Listen -ErrorAction SilentlyContinue;" ^
  "$pids = $conns | Select-Object -ExpandProperty OwningProcess -Unique;" ^
  "foreach ($procId in $pids) {" ^
  "  if ($procId -le 4) { continue };" ^
  "  $proc = Get-Process -Id $procId -ErrorAction SilentlyContinue;" ^
  "  if (-not $proc) { continue };" ^
  "  if ($proc.ProcessName -in @('java', 'javaw')) {" ^
  "    Write-Host \"[INFO] Deteniendo proceso Java $($proc.ProcessName) (PID $procId)...\";" ^
  "    Stop-Process -Id $procId -Force -ErrorAction SilentlyContinue;" ^
  "  } else {" ^
  "    Write-Host \"[WARN] Puerto en uso por '$($proc.ProcessName)' (PID $procId). No se detiene por seguridad.\";" ^
  "  }" ^
  "}"

where adb >nul 2>&1
if not errorlevel 1 (
    adb reverse --remove tcp:8080 >nul 2>&1
) else if exist "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" (
    "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" reverse --remove tcp:8080 >nul 2>&1
)

echo [OK] Limpieza segura de puertos 8080-8084 finalizada.
exit /b 0
