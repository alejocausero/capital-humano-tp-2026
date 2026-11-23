# Levanta Capit@l Humano en esta PC. Cada integrante lo corre en su propia maquina:
# "localhost" es la PC de cada uno, asi que varias personas pueden tenerlo abierto a la vez sin pisarse.
#
# El script no instala nada: verifica los requisitos y, si falta algo, avisa por consola que hacer.
#   - Si el sistema ya esta corriendo en esta PC, avisa y abre el navegador.
#   - Requiere Java 21 o superior, Node.js 20 o superior y PostgreSQL escuchando en localhost:5432
#     con usuario postgres / clave postgres (los datos de api/src/main/resources/application.properties).
#   - Si la base capital_humano no existe, la crea y carga db\esquema_capital.sql y db\seed_datos.sql.
#   - Arranca la API REST (Spring Boot, http://localhost:8080/api) en otra ventana y el frontend
#     (Next.js, http://localhost:3000) en esta, y abre el navegador.
#
# Uso (desde la raiz del repo):
#   powershell -ExecutionPolicy Bypass -File scripts\iniciar-entorno.ps1            # levanta el sistema
#   powershell -ExecutionPolicy Bypass -File scripts\iniciar-entorno.ps1 -ResetDb   # ademas vuelve a cargar los datos de prueba
param(
    [switch]$ResetDb,
    [string]$PgHome = (Join-Path $env:USERPROFILE 'pg16')
)

$ProgressPreference = 'SilentlyContinue'
$repo   = Split-Path -Parent $PSScriptRoot
$apiUrl = 'http://localhost:8080'
$appUrl = 'http://localhost:3000'

function Write-Paso($t)  { Write-Host "`n>> $t" -ForegroundColor Cyan }
function Write-Ok($t)    { Write-Host "   OK  $t" -ForegroundColor Green }
function Stop-ConAviso($titulo, $pasos) {
    Write-Host "`n   FALTA  $titulo" -ForegroundColor Yellow
    $pasos | ForEach-Object { Write-Host "          $_" }
    Write-Host ''
    exit 1
}
function Test-Puerto($p) { [bool](Get-NetTCPConnection -LocalPort $p -State Listen -ErrorAction SilentlyContinue) }

function Test-Api { try { return (Invoke-WebRequest -UseBasicParsing -TimeoutSec 3 "$apiUrl/api/catalogos/empresas").StatusCode -eq 200 } catch { return $false } }

# 0. Ya esta corriendo en esta PC?
$apiCorriendo = $false
if (Test-Puerto 8080) {
    if (-not (Test-Api)) { Stop-ConAviso 'El puerto 8080 esta ocupado por otro programa.' @('Cerrar ese programa y volver a ejecutar este script.') }
    $apiCorriendo = $true
}
if (Test-Puerto 3000) {
    if ($apiCorriendo) {
        Write-Host "El sistema ya esta corriendo en esta PC. Abriendo $appUrl ..." -ForegroundColor Green
        Start-Process $appUrl
        exit 0
    }
    Stop-ConAviso 'El puerto 3000 (frontend) esta ocupado por otro programa.' @('Cerrar ese programa y volver a ejecutar este script.')
}

# 1. Java 21 o superior
Write-Paso 'Verificando Java'
$verTxt = ''
if (Get-Command java -ErrorAction SilentlyContinue) { $verTxt = (cmd /c 'java -version 2>&1' | Select-Object -First 1) }
if (-not $verTxt) {
    Stop-ConAviso 'No se encontro Java.' @('Instalar Java 21 o superior: https://adoptium.net', 'Despues cerrar y volver a abrir la consola y ejecutar este script.')
}
$verMayor = 0
if ($verTxt -match '"(\d+)') { $verMayor = [int]$Matches[1] }
if ($verMayor -lt 21) {
    Stop-ConAviso "Se encontro $verTxt y el proyecto necesita Java 21 o superior." @('Instalar Java 21 o superior: https://adoptium.net')
}
Write-Ok $verTxt

# 1b. Node.js 20 o superior (frontend Next.js)
Write-Paso 'Verificando Node.js'
$nodeVer = ''
if (Get-Command node -ErrorAction SilentlyContinue) { $nodeVer = (cmd /c 'node --version 2>&1' | Select-Object -First 1) }
if (-not $nodeVer) {
    Stop-ConAviso 'No se encontro Node.js (necesario para el frontend).' @('Instalar Node.js 20 o superior (version LTS): https://nodejs.org', 'Despues cerrar y volver a abrir la consola y ejecutar este script.')
}
$nodeMayor = 0
if ($nodeVer -match 'v(\d+)') { $nodeMayor = [int]$Matches[1] }
if ($nodeMayor -lt 20) {
    Stop-ConAviso "Se encontro Node.js $nodeVer y el frontend necesita la version 20 o superior." @('Instalar Node.js LTS: https://nodejs.org')
}
Write-Ok "Node.js $nodeVer"

# 2. PostgreSQL en localhost:5432
Write-Paso 'Verificando PostgreSQL'
$binDirs = @((Join-Path $PgHome 'pgsql\bin'))
$enPath = Get-Command psql -ErrorAction SilentlyContinue
if ($enPath) { $binDirs += (Split-Path $enPath.Source) }
$binDirs += @(Get-ChildItem 'C:\Program Files\PostgreSQL\*\bin' -Directory -ErrorAction SilentlyContinue | Sort-Object FullName -Descending | ForEach-Object { $_.FullName })
$pgBin = $binDirs | Where-Object { Test-Path (Join-Path $_ 'psql.exe') } | Select-Object -First 1

if (-not (Test-Puerto 5432)) {
    # Si esta la instalacion portable de %USERPROFILE%\pg16, se puede arrancar desde aca.
    $pgCtl = Join-Path $PgHome 'pgsql\bin\pg_ctl.exe'
    $pgData = Join-Path $PgHome 'data'
    if ((Test-Path $pgCtl) -and (Test-Path (Join-Path $pgData 'PG_VERSION'))) {
        Write-Host '   PostgreSQL portable apagado: iniciandolo...'
        Start-Process -FilePath $pgCtl -ArgumentList @('-D', "`"$pgData`"", '-l', "`"$(Join-Path $PgHome 'postgres.log')`"", '-o', '"-p 5432"', 'start') -WindowStyle Hidden
        for ($i = 0; $i -lt 40 -and -not (Test-Puerto 5432); $i++) { Start-Sleep -Milliseconds 500 }
    }
}
if (-not (Test-Puerto 5432)) {
    Stop-ConAviso 'No hay un PostgreSQL escuchando en localhost:5432.' @(
        'Opcion A: instalar PostgreSQL 16 (https://www.postgresql.org/download/windows/) con clave "postgres" para el usuario postgres.',
        'Opcion B: si ya esta instalado, iniciar el servicio "postgresql" desde services.msc.',
        'Si usa otro usuario, clave o puerto, ajustarlos en api\src\main\resources\application.properties.')
}
if (-not $pgBin) {
    Stop-ConAviso 'PostgreSQL esta corriendo pero no se encontro psql.exe para cargar la base.' @(
        'Agregar la carpeta bin de PostgreSQL al PATH, o crear la base capital_humano a mano',
        'y ejecutar db\esquema_capital.sql y db\seed_datos.sql (ver README).')
}
Write-Ok "PostgreSQL en localhost:5432 (psql: $pgBin)"

# 3. Base capital_humano
Write-Paso 'Verificando la base capital_humano'
$env:PGPASSWORD = 'postgres'
$env:PGCLIENTENCODING = 'UTF8'
$psql = Join-Path $pgBin 'psql.exe'
# Recien iniciado (o despues de un apagado brusco) PostgreSQL puede tardar unos segundos en aceptar conexiones.
for ($i = 0; $i -lt 30; $i++) {
    $existe = & $psql -h localhost -U postgres -tAc "SELECT 1 FROM pg_database WHERE datname = 'capital_humano'" 2>$null
    if ($LASTEXITCODE -eq 0) { break }
    Start-Sleep -Seconds 1
}
if ($LASTEXITCODE -ne 0) {
    Stop-ConAviso 'No se pudo conectar a PostgreSQL con usuario postgres / clave postgres.' @(
        'Revisar la clave del usuario postgres o ajustarla en api\src\main\resources\application.properties.')
}
if ($existe -ne '1') {
    & $psql -h localhost -U postgres -q -c 'CREATE DATABASE capital_humano;' 2>$null | Out-Null
    $ResetDb = $true
    Write-Ok 'Base capital_humano creada'
}
if ($ResetDb) {
    & $psql -h localhost -U postgres -d capital_humano -v ON_ERROR_STOP=1 -q -f (Join-Path $repo 'db\esquema_capital.sql') 2>$null | Out-Null
    & $psql -h localhost -U postgres -d capital_humano -v ON_ERROR_STOP=1 -q -f (Join-Path $repo 'db\seed_datos.sql') 2>$null | Out-Null
    if ($LASTEXITCODE -ne 0) { Stop-ConAviso 'No se pudieron cargar los scripts de la base.' @('Ejecutar a mano db\esquema_capital.sql y db\seed_datos.sql.') }
    Write-Ok 'Esquema y datos de prueba cargados'
} else {
    Write-Ok 'La base ya existe (para recargar los datos de prueba usar -ResetDb)'
}

# 4. API REST (Spring Boot) en otra ventana
if ($apiCorriendo) {
    Write-Paso 'La API ya esta corriendo en esta PC'
} else {
    Write-Paso 'Iniciando la API en otra ventana (http://localhost:8080/api)'
    Write-Host '   La primera vez Maven descarga dependencias y puede tardar unos minutos.'
    $api = Join-Path $repo 'api'
    Start-Process powershell -WorkingDirectory $api -ArgumentList @('-NoProfile', '-NoExit', '-Command', "`$host.UI.RawUI.WindowTitle = 'Capital Humano - API'; .\mvnw.cmd -q spring-boot:run")
    for ($i = 0; $i -lt 300 -and -not (Test-Api); $i++) { Start-Sleep -Seconds 1 }
    if (-not (Test-Api)) { Stop-ConAviso 'La API no respondio.' @('Revisar los mensajes de la ventana "Capital Humano - API".') }
}
Write-Ok 'API lista'

# 5. Frontend (Next.js) en esta ventana. Cuando responda, se abre el navegador.
$front = Join-Path $repo 'frontend'
if (-not (Test-Path (Join-Path $front 'node_modules'))) {
    Write-Paso 'Instalando las dependencias del frontend (solo la primera vez)'
    Push-Location $front
    try { cmd /c 'npm install --no-fund --no-audit' } finally { Pop-Location }
    if ($LASTEXITCODE -ne 0) { Stop-ConAviso 'No se pudieron instalar las dependencias del frontend.' @('Ejecutar "npm install" dentro de la carpeta frontend y revisar el error.') }
}
Write-Paso "Iniciando el frontend ($appUrl)"
Write-Host "   Cuando este listo se abre el navegador. Para detenerlo: Ctrl+C en esta ventana y cerrar la ventana de la API."
$abrir = "for (`$i = 0; `$i -lt 300; `$i++) { try { Invoke-WebRequest -UseBasicParsing -TimeoutSec 2 '$appUrl' | Out-Null; Start-Process '$appUrl'; break } catch { Start-Sleep -Seconds 1 } }"
Start-Process powershell -ArgumentList @('-NoProfile', '-WindowStyle', 'Hidden', '-Command', $abrir) -WindowStyle Hidden
$env:NEXT_TELEMETRY_DISABLED = '1'
Push-Location $front
try { cmd /c 'npm run dev' } finally { Pop-Location }
