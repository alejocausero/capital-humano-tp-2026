# Levanta Capit@l Humano en esta PC. Cada integrante lo corre en su propia maquina:
# "localhost" es la PC de cada uno, asi que varias personas pueden tenerlo abierto a la vez sin pisarse.
#
# El script no instala nada: verifica los requisitos y, si falta algo, avisa por consola que hacer.
#   - Si el sistema ya esta corriendo en esta PC, avisa y abre el navegador.
#   - Requiere Java 21 o superior y PostgreSQL escuchando en localhost:5432 con usuario postgres / clave postgres
#     (los datos de api/src/main/resources/application.properties).
#   - Si la base capital_humano no existe, la crea y carga db\esquema_capital.sql y db\seed_datos.sql.
#   - Arranca la API, que sirve las pantallas en http://localhost:8080, y abre el navegador.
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
$appUrl = 'http://localhost:8080'

function Write-Paso($t)  { Write-Host "`n>> $t" -ForegroundColor Cyan }
function Write-Ok($t)    { Write-Host "   OK  $t" -ForegroundColor Green }
function Stop-ConAviso($titulo, $pasos) {
    Write-Host "`n   FALTA  $titulo" -ForegroundColor Yellow
    $pasos | ForEach-Object { Write-Host "          $_" }
    Write-Host ''
    exit 1
}
function Test-Puerto($p) { [bool](Get-NetTCPConnection -LocalPort $p -State Listen -ErrorAction SilentlyContinue) }

# 0. Ya esta corriendo en esta PC?
if (Test-Puerto 8080) {
    $esNuestra = $false
    try { $esNuestra = (Invoke-WebRequest -UseBasicParsing -TimeoutSec 5 "$appUrl/api/catalogos/empresas").StatusCode -eq 200 } catch {}
    if ($esNuestra) {
        Write-Host "El sistema ya esta corriendo en esta PC. Abriendo $appUrl ..." -ForegroundColor Green
        Start-Process $appUrl
        exit 0
    }
    Stop-ConAviso 'El puerto 8080 esta ocupado por otro programa.' @('Cerrar ese programa y volver a ejecutar este script.')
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
$existe = & $psql -h localhost -U postgres -tAc "SELECT 1 FROM pg_database WHERE datname = 'capital_humano'" 2>$null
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

# 4. API + pantallas. Cuando responda, se abre el navegador.
Write-Paso 'Iniciando el sistema'
Write-Host '   La primera vez Maven descarga dependencias y puede tardar unos minutos.'
Write-Host "   Cuando este listo se abre $appUrl. Para detenerlo: Ctrl+C en esta ventana."
$abrir = "for (`$i = 0; `$i -lt 600; `$i++) { try { Invoke-WebRequest -UseBasicParsing -TimeoutSec 2 '$appUrl/api/catalogos/empresas' | Out-Null; Start-Process '$appUrl'; break } catch { Start-Sleep -Seconds 1 } }"
Start-Process powershell -ArgumentList @('-NoProfile', '-WindowStyle', 'Hidden', '-Command', $abrir) -WindowStyle Hidden
Push-Location (Join-Path $repo 'api')
try { .\mvnw.cmd -q spring-boot:run } finally { Pop-Location }
