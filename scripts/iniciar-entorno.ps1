# Levanta el entorno local de Capit@l Humano en esta maquina:
#   1. PostgreSQL 16 (binarios portables en C:\Users\<usuario>\pg16, sin servicio de Windows)
#   2. (opcional) recrea la base capital_humano con esquema + seed
#   3. La API Spring Boot, que tambien sirve las pantallas del sistema en http://localhost:8080 (Swagger: /swagger-ui.html)
#
# Uso (desde la raiz del repo):
#   powershell -ExecutionPolicy Bypass -File scripts\iniciar-entorno.ps1            # levanta todo
#   powershell -ExecutionPolicy Bypass -File scripts\iniciar-entorno.ps1 -ResetDb   # ademas recarga esquema y seed
#   powershell -ExecutionPolicy Bypass -File scripts\iniciar-entorno.ps1 -Detener   # apaga PostgreSQL
param(
    [switch]$ResetDb,
    [switch]$Detener
)

$ErrorActionPreference = 'Stop'
$repo   = Split-Path -Parent $PSScriptRoot
$pgHome = Join-Path $env:USERPROFILE 'pg16'
$pgBin  = Join-Path $pgHome 'pgsql\bin'
$pgData = Join-Path $pgHome 'data'
$pgLog  = Join-Path $pgHome 'postgres.log'

if (-not (Test-Path (Join-Path $pgBin 'pg_ctl.exe'))) {
    Write-Error "No se encontro PostgreSQL en $pgBin. Descomprimir postgresql-16.x-windows-x64-binaries.zip (EnterpriseDB) en $pgHome y crear el cluster con: initdb -D `"$pgData`" -U postgres -W -E UTF8 --locale=C"
}

if ($Detener) {
    & (Join-Path $pgBin 'pg_ctl.exe') -D $pgData stop
    return
}

# 1. PostgreSQL
& (Join-Path $pgBin 'pg_isready.exe') -h localhost -p 5432 | Out-Null
if ($LASTEXITCODE -ne 0) {
    Write-Host 'Iniciando PostgreSQL...'
    Start-Process -FilePath (Join-Path $pgBin 'pg_ctl.exe') -ArgumentList @('-D', "`"$pgData`"", '-l', "`"$pgLog`"", '-o', '"-p 5432"', 'start') -WindowStyle Hidden
    for ($i = 0; $i -lt 30; $i++) {
        Start-Sleep -Seconds 1
        & (Join-Path $pgBin 'pg_isready.exe') -h localhost -p 5432 | Out-Null
        if ($LASTEXITCODE -eq 0) { break }
    }
}
& (Join-Path $pgBin 'pg_isready.exe') -h localhost -p 5432

# 2. Base de datos (credenciales de api/src/main/resources/application.properties)
$env:PGPASSWORD = 'postgres'
$env:PGCLIENTENCODING = 'UTF8'
$psql = Join-Path $pgBin 'psql.exe'
$existe = & $psql -h localhost -U postgres -tAc "SELECT 1 FROM pg_database WHERE datname = 'capital_humano'"
if ($existe -ne '1') {
    & $psql -h localhost -U postgres -c 'CREATE DATABASE capital_humano;'
    $ResetDb = $true
}
if ($ResetDb) {
    Write-Host 'Cargando esquema y datos de prueba...'
    & $psql -h localhost -U postgres -d capital_humano -v ON_ERROR_STOP=1 -q -f (Join-Path $repo 'db\esquema_capital.sql') | Out-Null
    & $psql -h localhost -U postgres -d capital_humano -v ON_ERROR_STOP=1 -q -f (Join-Path $repo 'db\seed_datos.sql') | Out-Null
}

# 3. API Spring Boot (queda corriendo en esta ventana; Ctrl+C para detenerla)
Write-Host 'Iniciando el sistema. Cuando aparezca "Started CapitalHumanoApplication", abrir http://localhost:8080 (Swagger: http://localhost:8080/swagger-ui.html)'
Push-Location (Join-Path $repo 'api')
try { .\mvnw.cmd spring-boot:run } finally { Pop-Location }
