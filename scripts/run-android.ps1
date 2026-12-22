# Compila el APK debug e intenta instalarlo en el emulador/dispositivo conectado.
# Uso:
#   .\scripts\run-android.ps1
#   .\scripts\run-android.ps1 -ApiBaseUrl "http://192.168.1.50:8080/api/v1/"
param(
    [string]$ApiBaseUrl = "",
    [switch]$NoInstalar
)
$ErrorActionPreference = "Stop"

$raiz = Split-Path -Parent $PSScriptRoot
$android = Join-Path $raiz "android"

if (-not $env:ANDROID_HOME) {
    $env:ANDROID_HOME = Join-Path $env:LOCALAPPDATA "Android\Sdk"
}
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME

Push-Location $android
try {
    if ($ApiBaseUrl) {
        Write-Host "Compilando APK con API_BASE_URL=$ApiBaseUrl ..."
    } else {
        Write-Host "Compilando APK con deteccion automatica de servidor (emulador/celular) ..."
    }
    $argumentos = @("assembleDebug", "--no-daemon", "--console=plain")
    if ($ApiBaseUrl) { $argumentos += "-PAPI_BASE_URL=$ApiBaseUrl" }
    & .\gradlew.bat @argumentos
    if ($LASTEXITCODE -ne 0) { throw "La compilación de Android falló." }
} finally {
    Pop-Location
}

$apk = Join-Path $android "app\build\outputs\apk\debug\app-debug.apk"
Write-Host "APK generado: $apk"

if ($NoInstalar) { exit 0 }

$adb = Join-Path $env:ANDROID_HOME "platform-tools\adb.exe"
if (-not (Test-Path $adb)) {
    Write-Host "No se encontró adb; instale el APK manualmente."
    exit 0
}

$dispositivos = & $adb devices | Select-String "device$"
if (-not $dispositivos) {
    Write-Host "No hay emulador/dispositivo conectado. Inicie uno y ejecute: adb install -r `"$apk`""
    exit 0
}

& $adb install -r $apk
if ($LASTEXITCODE -ne 0) { throw "No se pudo instalar el APK." }

& $adb shell am force-stop com.talentolocal.app
& $adb shell am start -n com.talentolocal.app/.MainActivity
Write-Host "Aplicación instalada y abierta."
