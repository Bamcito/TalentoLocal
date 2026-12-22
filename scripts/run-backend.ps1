# Compila y ejecuta el backend en modo desarrollo.
# Uso: .\scripts\run-backend.ps1
# Requiere PostgreSQL en localhost:5433 (use .\scripts\start-postgres.ps1).
# Funciona con cualquier JDK 17 o superior.
$ErrorActionPreference = "Stop"

$raiz = Split-Path -Parent $PSScriptRoot
$backend = Join-Path $raiz "backend"

function Get-JdkVersion([string]$ruta) {
    $java = Join-Path $ruta "bin\java.exe"
    if (-not (Test-Path $java)) { return 0 }
    $anterior = $ErrorActionPreference
    $ErrorActionPreference = "Continue"
    try {
        $salida = & $java -version 2>&1 | Out-String
    } finally {
        $ErrorActionPreference = $anterior
    }
    if ($salida -match 'version "(\d+)') { return [int]$matches[1] }
    return 0
}

if (-not $env:JAVA_HOME) {
    $candidatos = @()
    $candidatos += Get-ChildItem "C:\Program Files\Java" -Directory -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -match '^jdk' } | Sort-Object Name -Descending |
        Select-Object -ExpandProperty FullName
    $candidatos += Get-ChildItem (Join-Path $env:USERPROFILE ".jdks") -Directory -ErrorAction SilentlyContinue |
        Sort-Object Name -Descending | Select-Object -ExpandProperty FullName
    $candidatos += "C:\Program Files\Android\Android Studio\jbr"

    foreach ($candidato in $candidatos) {
        if ((Get-JdkVersion $candidato) -ge 17) { $env:JAVA_HOME = $candidato; break }
    }
}
if (-not $env:JAVA_HOME) {
    throw "Defina JAVA_HOME con un JDK 17 o superior."
}
if ((Get-JdkVersion $env:JAVA_HOME) -lt 17) {
    throw "El JAVA_HOME actual ($env:JAVA_HOME) no es un JDK 17 o superior."
}

# Carga .env si existe (sin sobrescribir variables ya definidas).
$envFile = Join-Path $raiz ".env"
if (Test-Path $envFile) {
    Get-Content $envFile | ForEach-Object {
        if ($_ -match '^\s*([A-Za-z_][A-Za-z0-9_]*)\s*=\s*(.*)\s*$') {
            $nombre = $matches[1]
            $valor = $matches[2].Trim('"').Trim("'")
            if (-not [Environment]::GetEnvironmentVariable($nombre)) {
                [Environment]::SetEnvironmentVariable($nombre, $valor)
            }
        }
    }
}

Push-Location $backend
try {
    Write-Host "Usando JDK: $env:JAVA_HOME"
    Write-Host "Iniciando backend en http://localhost:8080 ..."
    & .\gradlew.bat bootRun --console=plain
} finally {
    Pop-Location
}
