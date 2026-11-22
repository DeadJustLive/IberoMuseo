# IberoMuseos Backend - Panel Interactivo, Docker Compose, Instaladores y Movil
param(
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$CliArgs
)

$ErrorActionPreference = "Continue"
$BackendDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$ToolsDir = Join-Path $BackendDir ".tools"
Set-Location $BackendDir

$script:DbMode = "auto"
$script:NoBuild = $false
$script:RunMode = "docker"
$script:HasCliArgs = ($CliArgs -and $CliArgs.Count -gt 0)

foreach ($arg in $CliArgs) {
    switch ($arg.ToLowerInvariant()) {
        "docker"     { $script:RunMode = "docker" }
        "local"      { $script:RunMode = "local" }
        "h2"         { $script:DbMode = "h2" }
        "mysql"      { $script:DbMode = "mysql" }
        "--no-build" { $script:NoBuild = $true }
    }
}

function Refresh-SessionPath {
    $machinePath = [Environment]::GetEnvironmentVariable("Path", "Machine")
    $userPath = [Environment]::GetEnvironmentVariable("Path", "User")
    $env:PATH = "$machinePath;$userPath;$env:PATH"
}

function Find-JavaCommand {
    $cmd = Get-Command java -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    if ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\java.exe")) { return "$env:JAVA_HOME\bin\java.exe" }
    if (Test-Path $ToolsDir) {
        $localJava = Get-ChildItem -Path $ToolsDir -Filter "java.exe" -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($localJava) { return $localJava.FullName }
    }
    return $null
}

function Get-JavaMajor([string]$JavaExe) {
    if (-not $JavaExe) { return 0 }
    $verLine = (& $JavaExe -version 2>&1 | Select-String "version" | Select-Object -First 1).ToString()
    if ($verLine -match '"(\d+)(?:\.(\d+))?') {
        if ($matches[1] -eq "1") { return [int]$matches[2] }
        return [int]$matches[1]
    }
    return 0
}

function Find-MvnCommand {
    $cmd = Get-Command mvn -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    if ($env:MAVEN_HOME -and (Test-Path "$env:MAVEN_HOME\bin\mvn.cmd")) { return "$env:MAVEN_HOME\bin\mvn.cmd" }
    if ($env:M2_HOME -and (Test-Path "$env:M2_HOME\bin\mvn.cmd")) { return "$env:M2_HOME\bin\mvn.cmd" }
    if (Test-Path $ToolsDir) {
        $localMvn = Get-ChildItem -Path $ToolsDir -Filter "mvn.cmd" -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($localMvn) { return $localMvn.FullName }
    }
    return $null
}

function Find-AdbCommand {
    $cmd = Get-Command adb -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    $sdkAdb = Join-Path $env:LOCALAPPDATA "Android\Sdk\platform-tools\adb.exe"
    if (Test-Path $sdkAdb) { return $sdkAdb }
    $localAdb = Join-Path $ToolsDir "platform-tools\adb.exe"
    if (Test-Path $localAdb) { return $localAdb }
    return $null
}

function Test-DockerReady {
    $dockerCmd = Get-Command docker -ErrorAction SilentlyContinue
    if (-not $dockerCmd) { return @{ Installed = $false; Running = $false; ComposeV2 = $false } }
    & docker info >$null 2>&1
    $running = ($LASTEXITCODE -eq 0)
    & docker compose version >$null 2>&1
    $composeV2 = ($LASTEXITCODE -eq 0)
    return @{ Installed = $true; Running = $running; ComposeV2 = $composeV2 }
}

function Install-PortableZip([string]$Label, [string]$Url, [string]$DestSubDir = "") {
    if (-not (Test-Path $ToolsDir)) { New-Item -ItemType Directory -Path $ToolsDir | Out-Null }
    $zipPath = Join-Path $ToolsDir ("download_" + [Guid]::NewGuid().ToString("N").Substring(0, 8) + ".zip")
    $extractPath = if ($DestSubDir) { Join-Path $ToolsDir $DestSubDir } else { $ToolsDir }
    Write-Host "[INFO] Descargando $Label..." -ForegroundColor Yellow
    try {
        [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
        Invoke-WebRequest -UseBasicParsing -Uri $Url -OutFile $zipPath -TimeoutSec 180
        Write-Host "[INFO] Descomprimiendo $Label en $extractPath..."
        if (-not (Test-Path $extractPath)) { New-Item -ItemType Directory -Path $extractPath | Out-Null }
        Expand-Archive -Path $zipPath -DestinationPath $extractPath -Force
        Remove-Item $zipPath -Force -ErrorAction SilentlyContinue
        Write-Host "[OK] $Label instalado en modo portable." -ForegroundColor Green
        return $true
    } catch {
        Remove-Item $zipPath -Force -ErrorAction SilentlyContinue
        Write-Host "[ERROR] No se pudo descargar/instalar ${Label}: $($_.Exception.Message)" -ForegroundColor Red
        return $false
    }
}

function Install-Jdk17 {
    $winget = Get-Command winget -ErrorAction SilentlyContinue
    if ($winget) {
        Write-Host "[INFO] Instalando Eclipse Temurin JDK 17 via winget..." -ForegroundColor Yellow
        & winget install --id EclipseAdoptium.Temurin.17.JDK -e --accept-package-agreements --accept-source-agreements
        Refresh-SessionPath
        if ((Get-JavaMajor (Find-JavaCommand)) -ge 17) {
            Write-Host "[OK] JDK 17 instalado via winget." -ForegroundColor Green
            return $true
        }
    }
    $ok = Install-PortableZip "Eclipse Temurin JDK 17 (Portable)" "https://api.adoptium.net/v3/binary/latest/17/ga/windows/x64/jdk/hotspot/normal/eclipse?project=jdk" "jdk-17"
    if ($ok) {
        $j = Find-JavaCommand
        if ($j) {
            $binDir = Split-Path -Parent $j
            $env:JAVA_HOME = Split-Path -Parent $binDir
            $env:PATH = "$binDir;$env:PATH"
        }
    }
    return $ok
}

function Install-Maven {
    $ok = Install-PortableZip "Apache Maven 3.9.9 (Portable)" "https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip"
    if ($ok) {
        $m = Find-MvnCommand
        if ($m) {
            $binDir = Split-Path -Parent $m
            $env:MAVEN_HOME = Split-Path -Parent $binDir
            $env:PATH = "$binDir;$env:PATH"
            return $true
        }
    }
    $winget = Get-Command winget -ErrorAction SilentlyContinue
    if ($winget) {
        & winget install --id Apache.Maven -e --accept-package-agreements --accept-source-agreements
        Refresh-SessionPath
        return [bool](Find-MvnCommand)
    }
    return $false
}

function Install-PlatformTools {
    $ok = Install-PortableZip "Android Platform Tools (adb.exe)" "https://dl.google.com/android/repository/platform-tools-latest-windows.zip"
    if ($ok) {
        $a = Find-AdbCommand
        if ($a) {
            $env:PATH = (Split-Path -Parent $a) + ";" + $env:PATH
            return $true
        }
    }
    return $false
}

function Install-DockerDesktop {
    $winget = Get-Command winget -ErrorAction SilentlyContinue
    if ($winget) {
        Write-Host "[INFO] Instalando Docker Desktop via winget..." -ForegroundColor Yellow
        & winget install --id Docker.DockerDesktop -e --accept-package-agreements --accept-source-agreements
        Refresh-SessionPath
        return [bool](Get-Command docker -ErrorAction SilentlyContinue)
    }
    Write-Host "[WARN] winget no disponible. Descarga Docker Desktop desde https://www.docker.com/products/docker-desktop/" -ForegroundColor Yellow
    return $false
}

function Show-InstallerMenu {
    while ($true) {
        Clear-Host
        $javaExe = Find-JavaCommand
        $javaMajor = Get-JavaMajor $javaExe
        $mvnCmd = Find-MvnCommand
        $adbCmd = Find-AdbCommand
        $dk = Test-DockerReady

        Write-Host ""
        Write-Host "============================================================================" -ForegroundColor Cyan
        Write-Host "  IberoMuseos - Instalador de Dependencias Faltantes (Portable / Winget)" -ForegroundColor Cyan
        Write-Host "============================================================================" -ForegroundColor Cyan
        Write-Host ("  Docker        : " + $(if ($dk.Running) { "INSTALADO Y ACTIVO" } elseif ($dk.Installed) { "INSTALADO (Daemon apagado)" } else { "FALTA" }))
        Write-Host ("  JDK 17+       : " + $(if ($javaMajor -ge 17) { "INSTALADO (JDK $javaMajor)" } else { "FALTA" }))
        Write-Host ("  Apache Maven  : " + $(if ($mvnCmd) { "INSTALADO ($mvnCmd)" } else { "FALTA" }))
        Write-Host ("  Android ADB   : " + $(if ($adbCmd) { "INSTALADO ($adbCmd)" } else { "NO DETECTADO (opcional para USB)" }))
        Write-Host "----------------------------------------------------------------------------"
        Write-Host "  [1] Instalar TODO lo que falte (JDK 17 + Maven + ADB)"
        Write-Host "  [2] Instalar / Descargar JDK 17"
        Write-Host "  [3] Instalar / Descargar Apache Maven 3.9.9 (en backend\.tools\)"
        Write-Host "  [4] Instalar / Descargar Android Platform Tools (adb.exe)"
        Write-Host "  [5] Instalar Docker Desktop (via winget)"
        Write-Host "  [0] Volver al menu principal"
        Write-Host "============================================================================" -ForegroundColor Cyan
        $sub = Read-Host "Selecciona una opcion [0-5]"

        switch ($sub) {
            "1" {
                if ($javaMajor -lt 17) { Install-Jdk17 | Out-Null }
                if (-not $mvnCmd) { Install-Maven | Out-Null }
                if (-not $adbCmd) { Install-PlatformTools | Out-Null }
                Read-Host "Presiona Enter para continuar"
            }
            "2" { Install-Jdk17 | Out-Null; Read-Host "Presiona Enter para continuar" }
            "3" { Install-Maven | Out-Null; Read-Host "Presiona Enter para continuar" }
            "4" { Install-PlatformTools | Out-Null; Read-Host "Presiona Enter para continuar" }
            "5" { Install-DockerDesktop | Out-Null; Read-Host "Presiona Enter para continuar" }
            "0" { return }
        }
    }
}

function Get-ListeningPid([int]$Port) {
    $conn = Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($conn) { return $conn.OwningProcess }
    return $null
}

function Test-Preflight([bool]$AllowAutoInstall = $false, [bool]$ForDocker = $true) {
    if (-not (Test-Path (Join-Path $BackendDir "pom.xml"))) {
        Write-Host "[ERROR] No se encontro pom.xml en $BackendDir" -ForegroundColor Red
        return $null
    }

    if ($ForDocker) {
        $dk = Test-DockerReady
        if (-not $dk.Installed) {
            Write-Host "[ERROR] Docker no esta instalado. Usa opcion [5] del instalador o modo Local [3]." -ForegroundColor Red
            return $null
        }
        if (-not $dk.Running) {
            Write-Host "[ERROR] Docker esta instalado pero el daemon no responde. Abre Docker Desktop y reintenta." -ForegroundColor Red
            return $null
        }
        Write-Host "[OK] Docker Desktop activo." -ForegroundColor Green
    }

    $javaExe = Find-JavaCommand
    $javaMajor = Get-JavaMajor $javaExe
    if ($javaMajor -lt 17) {
        Write-Host "[WARN] JDK 17+ no detectado (actual: $javaMajor)." -ForegroundColor Yellow
        if ($AllowAutoInstall) {
            if (-not (Install-Jdk17)) { return $null }
            $javaExe = Find-JavaCommand
            $javaMajor = Get-JavaMajor $javaExe
        } else {
            Write-Host "[ERROR] Se requiere JDK 17+. Usa la opcion [5] Instalador o [1] Iniciar TODO." -ForegroundColor Red
            return $null
        }
    }
    $javaBin = Split-Path -Parent $javaExe
    if ($env:PATH -notlike "*$javaBin*") { $env:PATH = "$javaBin;$env:PATH" }
    Write-Host "[OK] Java detectado: JDK $javaMajor ($javaExe)" -ForegroundColor Green

    $mvnCmd = Find-MvnCommand
    if (-not $mvnCmd) {
        Write-Host "[WARN] Apache Maven ('mvn') no detectado." -ForegroundColor Yellow
        if ($AllowAutoInstall) {
            if (-not (Install-Maven)) { return $null }
            $mvnCmd = Find-MvnCommand
        } else {
            Write-Host "[ERROR] Falta Apache Maven. Usa la opcion [5] Instalador o [1] Iniciar TODO." -ForegroundColor Red
            return $null
        }
    }
    Write-Host "[OK] Maven detectado: $mvnCmd" -ForegroundColor Green

    $busy = $false
    foreach ($p in @(8080, 8081, 8082, 8083, 8084)) {
        $pidVal = Get-ListeningPid $p
        if ($pidVal) {
            $proc = Get-Process -Id $pidVal -ErrorAction SilentlyContinue
            $procName = if ($proc) { $proc.ProcessName } else { "desconocido" }
            Write-Host "[WARN] Puerto $p ocupado por $procName (PID $pidVal)." -ForegroundColor Yellow
            $busy = $true
        }
    }
    if ($busy) {
        if ($AllowAutoInstall) {
            $ans = Read-Host "Hay puertos ocupados (8080-8084). Deseas detener los procesos/contenedores previos? [S/N]"
            if ($ans -match '^[sSyY]') {
                & cmd.exe /c "`"$BackendDir\stop-backend.bat`""
                Start-Sleep -Seconds 2
            } else {
                return $null
            }
        } else {
            Write-Host "[ERROR] Hay puertos requeridos (8080-8084) en uso. Usa opcion [8] o stop-backend.bat." -ForegroundColor Red
            return $null
        }
    }
    Write-Host "[OK] Puertos 8080-8084 disponibles." -ForegroundColor Green

    $envPath = Join-Path $BackendDir ".env"
    $envExample = Join-Path $BackendDir ".env.example"
    if (-not (Test-Path $envPath) -and (Test-Path $envExample)) {
        Copy-Item $envExample $envPath
        Write-Host "[INFO] Se creo .env desde .env.example."
    }

    return @{ MvnCmd = $mvnCmd }
}

function Invoke-AdbAndLanCheck([bool]$AllowAutoInstall = $false) {
    Write-Host "[INFO] Verificando conectividad movil..."
    $adbCmd = Find-AdbCommand
    if (-not $adbCmd -and $AllowAutoInstall) {
        $ans = Read-Host "No se detecto adb.exe. Deseas descargar Android Platform Tools ahora? [S/N]"
        if ($ans -match '^[sSyY]') {
            Install-PlatformTools | Out-Null
            $adbCmd = Find-AdbCommand
        }
    }
    if ($adbCmd) {
        $lines = & $adbCmd devices 2>$null
        foreach ($line in $lines) {
            if ($line -match '^(\S+)\s+device$') {
                $devId = $matches[1]
                & $adbCmd -s $devId reverse tcp:8080 tcp:8080 2>$null | Out-Null
                if ($LASTEXITCODE -eq 0) {
                    Write-Host "[OK] adb reverse tcp:8080 tcp:8080 aplicado en dispositivo: $devId" -ForegroundColor Green
                } else {
                    Write-Host "[WARN] No se pudo aplicar adb reverse en $devId" -ForegroundColor Yellow
                }
            }
        }
    } else {
        Write-Host "[WARN] No se encontro adb.exe (si pruebas en emulador no afecta; para USB usa opcion [5])." -ForegroundColor Yellow
    }

    $lanIp = Get-NetIPAddress -AddressFamily IPv4 -ErrorAction SilentlyContinue |
        Where-Object { $_.InterfaceAlias -notmatch 'Loopback|vEthernet' -and $_.IPAddress -notmatch '^169\.254\.' } |
        Select-Object -First 1 -ExpandProperty IPAddress
    if ($lanIp) {
        Write-Host "[OK] IP LAN detectada: $lanIp" -ForegroundColor Green
    }
    return $lanIp
}

function Wait-HttpService([string]$Name, [string]$Url, [int]$MaxSec) {
    $elapsed = 0
    while ($elapsed -lt $MaxSec) {
        try {
            $resp = Invoke-WebRequest -UseBasicParsing -Uri $Url -TimeoutSec 2
            if ($resp.StatusCode -ge 200 -and $resp.StatusCode -lt 500) {
                Write-Host "[OK] $Name listo ($Url)." -ForegroundColor Green
                return $true
            }
        } catch {}
        Start-Sleep -Seconds 2
        $elapsed += 2
    }
    Write-Host "[ERROR] Timeout esperando a $Name ($Url)." -ForegroundColor Red
    return $false
}

function Test-SmokeEndpoint([string]$Name, [string]$Url) {
    try {
        $resp = Invoke-WebRequest -UseBasicParsing -Uri $Url -TimeoutSec 3
        Write-Host ("[OK]   {0} -> HTTP {1}" -f $Name, $resp.StatusCode) -ForegroundColor Green
    } catch {
        Write-Host ("[FAIL] {0} -> {1}" -f $Name, $_.Exception.Message) -ForegroundColor Red
    }
}

function Build-BackendJars([string]$MvnCmd) {
    $modules = @("service-identity", "service-catalog", "service-order", "service-payment-flow", "api-gateway")
    $needBuild = -not $script:NoBuild
    foreach ($m in $modules) {
        if (-not (Test-Path (Join-Path $BackendDir "$m\target\$m-1.0.0-SNAPSHOT.jar"))) {
            $needBuild = $true
        }
    }
    if ($needBuild) {
        Write-Host ""
        Write-Host "[INFO] Compilando los 5 microservicios (mvn package -DskipTests)..."
        & $MvnCmd package -DskipTests | Out-Host
        if ($LASTEXITCODE -ne 0) {
            Write-Host "[ERROR] Fallo la compilacion Maven." -ForegroundColor Red
            return $false
        }
        Write-Host "[OK] Compilacion Maven completada." -ForegroundColor Green
    } else {
        Write-Host "[OK] JARs existentes reutilizados (--no-build)." -ForegroundColor Green
    }
    return $true
}

function Show-ReadyBanner([string]$ModeLabel, [string]$LanIp) {
    Write-Host ""
    Write-Host "============================================================================" -ForegroundColor Cyan
    Write-Host "  BACKEND LISTO ($ModeLabel) PARA DEMO Y PRUEBAS MOVILES" -ForegroundColor Cyan
    Write-Host "============================================================================" -ForegroundColor Cyan
    Write-Host "  Gateway Local : http://localhost:8080/"
    Write-Host "  Emulador      : http://10.0.2.2:8080/ (o http://127.0.0.1:8080/ con adb reverse)"
    Write-Host "  Movil USB     : http://127.0.0.1:8080/ (compilar con -PbackendUrl=http://127.0.0.1:8080/)"
    if ($LanIp) {
        Write-Host "  IP LAN PC     : http://${LanIp}:8080/ (Wi-Fi; abre puerto 8080 con opcion [7])"
    }
    Write-Host "  Pasarela Flow : Simulador local en /pago/flow-gateway (fallback matiasretamalbarrera.45@gmail.com)"
    Write-Host "  Detener       : stop-backend.bat (u opcion [8])"
    Write-Host ""
    Write-Host "  CUENTAS DEMO (clave base: Ibero2026! | Admin: Admin2026!):"
    Write-Host "    - f.campos@museos.cl          (RESEARCHER  - 15% dcto)"
    Write-Host "    - estudiante@duocuc.cl        (STUDENT     - 20% dcto)"
    Write-Host "    - institucion@iberomuseos.cl  (INSTITUTION - 25% dcto)"
    Write-Host "    - visitante@museos.cl         (GENERAL     -  0% dcto)"
    Write-Host "    - visitante@iberomuseos.cl    (GENERAL     -  0% dcto)"
    Write-Host "    - admin@iberomuseos.cl        (ADMIN       - Supervisión / Roles)"
    Write-Host "============================================================================" -ForegroundColor Cyan
}

function Invoke-DockerCompose([string[]]$ComposeArgs) {
    & docker compose version >$null 2>&1
    if ($LASTEXITCODE -eq 0) {
        & docker compose @ComposeArgs
    } else {
        & docker-compose @ComposeArgs
    }
}

function Start-DockerServices([bool]$AllowAutoInstall = $false) {
    Write-Host ""
    Write-Host "============================================================================"
    Write-Host "  IberoMuseos Backend - Arranque en Docker Compose"
    Write-Host "============================================================================"
    Write-Host ""

    $cfg = Test-Preflight $AllowAutoInstall $true
    if (-not $cfg) { return $false }
    if (-not (Build-BackendJars $cfg.MvnCmd)) { return $false }

    $useMysqlContainer = ($script:DbMode -eq "mysql")
    if ($useMysqlContainer) {
        $env:SPRING_PROFILES_ACTIVE = ""
        Write-Host "[INFO] Levantando contenedores Docker (MySQL + 5 microservicios)..."
        Invoke-DockerCompose @("--profile", "mysql", "up", "-d", "--build")
    } else {
        $env:SPRING_PROFILES_ACTIVE = "h2"
        Write-Host "[INFO] Levantando contenedores Docker (5 microservicios con H2 demo)..."
        Invoke-DockerCompose @("up", "-d", "--build")
    }
    if ($LASTEXITCODE -ne 0) {
        Write-Host "[ERROR] Fallo 'docker compose up'. Revisa Docker Desktop." -ForegroundColor Red
        return $false
    }

    if (-not (Wait-HttpService "service-identity" "http://localhost:8081/api/v1/identity/roles" 90)) { return $false }
    if (-not (Wait-HttpService "service-catalog" "http://localhost:8082/api/v1/catalog/version" 90)) { return $false }
    if (-not (Wait-HttpService "service-order" "http://localhost:8083/v3/api-docs" 90)) { return $false }
    if (-not (Wait-HttpService "service-payment-flow" "http://localhost:8084/api/v1/payments/flow/diagnostics" 90)) { return $false }
    if (-not (Wait-HttpService "api-gateway" "http://localhost:8080/api/v1/catalog/version" 60)) { return $false }

    Write-Host ""
    Write-Host "[INFO] Verificando rutas del API Gateway (http://localhost:8080)..."
    Test-SmokeEndpoint "Identity Roles" "http://localhost:8080/api/v1/identity/roles"
    Test-SmokeEndpoint "Catalog Version" "http://localhost:8080/api/v1/catalog/version"
    Test-SmokeEndpoint "Museums" "http://localhost:8080/api/v1/museums"
    Test-SmokeEndpoint "Payments Diagnostics" "http://localhost:8080/api/v1/payments/flow/diagnostics"

    Write-Host ""
    $lanIp = Invoke-AdbAndLanCheck $AllowAutoInstall
    Show-ReadyBanner "DOCKER COMPOSE" $lanIp
    return $true
}

function Start-LocalServices([bool]$AllowAutoInstall = $false) {
    Write-Host ""
    Write-Host "============================================================================"
    Write-Host "  IberoMuseos Backend - Arranque Local JVM"
    Write-Host "============================================================================"
    Write-Host ""

    $cfg = Test-Preflight $AllowAutoInstall $false
    if (-not $cfg) { return $false }
    if (-not (Build-BackendJars $cfg.MvnCmd)) { return $false }

    $springArgs = "--spring.profiles.active=h2"
    if ($script:DbMode -ne "h2") {
        $mysqlOk = Test-NetConnection -ComputerName "localhost" -Port 3306 -InformationLevel Quiet -WarningAction SilentlyContinue
        if ($mysqlOk) { $springArgs = "" }
        elseif ($script:DbMode -eq "mysql") {
            Write-Host "[ERROR] MySQL no responde en localhost:3306." -ForegroundColor Red
            return $false
        }
    }

    $logsDir = Join-Path $BackendDir "logs"
    if (-not (Test-Path $logsDir)) { New-Item -ItemType Directory -Path $logsDir | Out-Null }

    Write-Host ""
    Write-Host "[INFO] Iniciando microservicios de dominio en JVM local..."
    foreach ($m in @("service-identity", "service-catalog", "service-order", "service-payment-flow")) {
        $jar = Join-Path $BackendDir "$m\target\$m-1.0.0-SNAPSHOT.jar"
        $log = Join-Path $logsDir "$m.log"
        Start-Process -WindowStyle Minimized -FilePath "cmd.exe" -ArgumentList "/c", "title IberoMuseo - $m && java -jar `"$jar`" $springArgs > `"$log`" 2>&1"
    }

    if (-not (Wait-HttpService "service-identity" "http://localhost:8081/api/v1/identity/roles" 90)) { return $false }
    if (-not (Wait-HttpService "service-catalog" "http://localhost:8082/api/v1/catalog/version" 90)) { return $false }
    if (-not (Wait-HttpService "service-order" "http://localhost:8083/v3/api-docs" 90)) { return $false }
    if (-not (Wait-HttpService "service-payment-flow" "http://localhost:8084/api/v1/payments/flow/diagnostics" 90)) { return $false }

    $gwJar = Join-Path $BackendDir "api-gateway\target\api-gateway-1.0.0-SNAPSHOT.jar"
    $gwLog = Join-Path $logsDir "api-gateway.log"
    Start-Process -WindowStyle Minimized -FilePath "cmd.exe" -ArgumentList "/c", "title IberoMuseo - api-gateway && java -jar `"$gwJar`" > `"$gwLog`" 2>&1"
    if (-not (Wait-HttpService "api-gateway" "http://localhost:8080/api/v1/catalog/version" 60)) { return $false }

    Write-Host ""
    $lanIp = Invoke-AdbAndLanCheck $AllowAutoInstall
    Show-ReadyBanner "LOCAL JVM" $lanIp
    return $true
}

if ($script:HasCliArgs) {
    $ok = if ($script:RunMode -eq "local") { Start-LocalServices $false } else { Start-DockerServices $false }
    if (-not $ok) { exit 1 }
    exit 0
}

while ($true) {
    Clear-Host
    Write-Host ""
    Write-Host "============================================================================" -ForegroundColor Cyan
    Write-Host "  IberoMuseos Backend - Panel de Control Docker & Movil (DSY1105)" -ForegroundColor Cyan
    Write-Host "============================================================================" -ForegroundColor Cyan
    Write-Host "  [1] INICIAR TODO EN DOCKER (Compila + Docker Compose H2 + Smoke Tests + ADB)"
    Write-Host "  [2] Iniciar en Docker con MySQL en contenedor (--profile mysql)"
    Write-Host "  [3] Iniciar en Modo Local JVM sin Docker (Auto H2/MySQL)"
    Write-Host "  [4] Iniciar Docker Rapido sin recompilar JARs (--no-build)"
    Write-Host "  [5] Instalador de dependencias faltantes (JDK 17, Maven, ADB, Docker)"
    Write-Host "  [6] Verificar requisitos, Docker, puertos (8080-8084) y movil (adb)"
    Write-Host "  [7] Abrir puerto 8080 en Firewall de Windows (para pruebas por Wi-Fi)"
    Write-Host "  [8] Detener contenedores Docker y procesos locales (stop-backend.bat)"
    Write-Host "  [0] Salir"
    Write-Host "============================================================================" -ForegroundColor Cyan
    $opt = Read-Host "Selecciona una opcion [0-8]"

    switch ($opt) {
        "1" {
            $script:DbMode = "h2"; $script:NoBuild = $false
            Start-DockerServices $true | Out-Null
            Read-Host "Presiona Enter para volver al menu"
        }
        "2" {
            $script:DbMode = "mysql"; $script:NoBuild = $false
            Start-DockerServices $true | Out-Null
            Read-Host "Presiona Enter para volver al menu"
        }
        "3" {
            $script:DbMode = "auto"; $script:NoBuild = $false
            Start-LocalServices $true | Out-Null
            Read-Host "Presiona Enter para volver al menu"
        }
        "4" {
            $script:DbMode = "h2"; $script:NoBuild = $true
            Start-DockerServices $false | Out-Null
            Read-Host "Presiona Enter para volver al menu"
        }
        "5" {
            Show-InstallerMenu
        }
        "6" {
            Write-Host ""
            Test-Preflight $false $true | Out-Null
            Write-Host ""
            Invoke-AdbAndLanCheck $false | Out-Null
            Write-Host ""
            Read-Host "Presiona Enter para volver al menu"
        }
        "7" {
            Write-Host ""
            Write-Host "[INFO] Creando regla de Firewall para TCP 8080 (requiere Administrador)..."
            netsh advfirewall firewall show rule name="IberoMuseo Gateway 8080" >$null 2>&1
            if ($LASTEXITCODE -eq 0) {
                Write-Host "[OK] La regla 'IberoMuseo Gateway 8080' ya existe." -ForegroundColor Green
            } else {
                netsh advfirewall firewall add rule name="IberoMuseo Gateway 8080" dir=in action=allow protocol=TCP localport=8080
                if ($LASTEXITCODE -eq 0) {
                    Write-Host "[OK] Puerto TCP 8080 abierto en Firewall de Windows." -ForegroundColor Green
                } else {
                    Write-Host "[ERROR] No se pudo crear la regla. Ejecuta start-backend.bat como Administrador." -ForegroundColor Red
                }
            }
            Read-Host "Presiona Enter para volver al menu"
        }
        "8" {
            & cmd.exe /c "`"$BackendDir\stop-backend.bat`""
            Read-Host "Presiona Enter para volver al menu"
        }
        "0" { exit 0 }
        default {
            Write-Host "[WARN] Opcion invalida." -ForegroundColor Yellow
            Start-Sleep -Seconds 1
        }
    }
}
