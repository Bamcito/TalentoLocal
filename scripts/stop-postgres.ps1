# Detiene el clúster PostgreSQL local del proyecto.
# Uso: .\scripts\stop-postgres.ps1
$ErrorActionPreference = "Stop"

$raiz = Split-Path -Parent $PSScriptRoot
$pgBin = if ($env:PG_BIN) { $env:PG_BIN } else { "C:\Program Files\PostgreSQL\18\bin" }
$pgCtl = Join-Path $pgBin "pg_ctl.exe"
$data = Join-Path $raiz ".local\postgres-data"

if (-not (Test-Path $pgCtl)) {
    throw "No se encontró pg_ctl.exe en '$pgBin'. Defina PG_BIN con la carpeta bin de PostgreSQL."
}

if (-not (Test-Path (Join-Path $data "PG_VERSION"))) {
    Write-Host "No existe un clúster local en $data. Nada que detener."
    exit 0
}

& $pgCtl -D $data status 2>$null | Out-Null
if ($LASTEXITCODE -ne 0) {
    Write-Host "PostgreSQL local no está en ejecución."
    exit 0
}

Write-Host "Deteniendo PostgreSQL local ..."
& $pgCtl -D $data stop -m fast
if ($LASTEXITCODE -ne 0) { throw "No se pudo detener PostgreSQL." }
Write-Host "PostgreSQL detenido."
