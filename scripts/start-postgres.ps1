# Inicia el clúster PostgreSQL local del proyecto (puerto 5433).
# Uso: .\scripts\start-postgres.ps1
$ErrorActionPreference = "Stop"

$raiz = Split-Path -Parent $PSScriptRoot
$pgBin = if ($env:PG_BIN) { $env:PG_BIN } else { "C:\Program Files\PostgreSQL\18\bin" }
$pgCtl = Join-Path $pgBin "pg_ctl.exe"
$psql = Join-Path $pgBin "psql.exe"
$createdb = Join-Path $pgBin "createdb.exe"
$data = Join-Path $raiz ".local\postgres-data"
$log = Join-Path $raiz ".local\postgres.log"
$puerto = if ($env:PG_PORT) { $env:PG_PORT } else { "5433" }
$usuario = "talentolocal"
$password = if ($env:DB_PASSWORD) { $env:DB_PASSWORD } else { "TalentoLocal_2026*" }

if (-not (Test-Path $pgCtl)) {
    throw "No se encontró pg_ctl.exe en '$pgBin'. Defina PG_BIN con la carpeta bin de PostgreSQL."
}

New-Item -ItemType Directory -Force -Path (Split-Path $data) | Out-Null

if (-not (Test-Path (Join-Path $data "PG_VERSION"))) {
    Write-Host "Inicializando clúster PostgreSQL en $data ..."
    $pwFile = Join-Path $env:TEMP "talentolocal-pg-pw.txt"
    Set-Content -Path $pwFile -Value $password -NoNewline -Encoding ascii
    try {
        & (Join-Path $pgBin "initdb.exe") -D $data -U $usuario --auth=scram-sha-256 --pwfile=$pwFile --encoding=UTF8 | Out-Null
        if ($LASTEXITCODE -ne 0) { throw "initdb falló con código $LASTEXITCODE" }
    } finally {
        Remove-Item $pwFile -Force -ErrorAction SilentlyContinue
    }
}

& $pgCtl -D $data status 2>$null | Out-Null
if ($LASTEXITCODE -eq 0) {
    Write-Host "PostgreSQL ya está en ejecución (puerto $puerto)."
} else {
    Write-Host "Iniciando PostgreSQL en el puerto $puerto ..."
    & $pgCtl -D $data -l $log -o "-p $puerto -c timezone=UTC" start
    if ($LASTEXITCODE -ne 0) { throw "No se pudo iniciar PostgreSQL. Revise $log" }
}

$env:PGPASSWORD = $password
for ($i = 0; $i -lt 30; $i++) {
    & (Join-Path $pgBin "pg_isready.exe") -h localhost -p $puerto -U $usuario 2>$null | Out-Null
    if ($LASTEXITCODE -eq 0) { break }
    Start-Sleep -Milliseconds 500
}

foreach ($db in @("talentolocal", "talentolocal_test")) {
    $existe = & $psql -h localhost -p $puerto -U $usuario -d postgres -tAc "SELECT 1 FROM pg_database WHERE datname='$db'"
    if ($existe -ne "1") {
        Write-Host "Creando base de datos $db ..."
        & $createdb -h localhost -p $puerto -U $usuario $db
    }
}

Write-Host "PostgreSQL listo: localhost:$puerto (usuario $usuario, bases talentolocal y talentolocal_test)."
