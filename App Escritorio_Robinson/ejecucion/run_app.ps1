# Script de ejecución local para App Escritorio_Robinson
# Mantiene toda la ejecución estrictamente dentro de "App Escritorio_Robinson".

$ErrorActionPreference = "Stop"

$AppRoot = Split-Path -Parent $PSScriptRoot
Push-Location $AppRoot

try {
    if (-not (Get-Command python -ErrorAction SilentlyContinue)) {
        Write-Error "Python no está disponible en el PATH del sistema."
    }

    if (-not (Test-Path ".env") -and (Test-Path ".env.example")) {
        Write-Host "Aviso: no se encontró '.env'. Usando configuración por defecto (.env.example como plantilla)." -ForegroundColor Yellow
    }

    python -c "import customtkinter, mysql.connector, bcrypt" 2>$null
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Instalando dependencias (requirements.txt)..." -ForegroundColor Cyan
        python -m pip install -r requirements.txt
    }

    if ($args -contains "--check") {
        python escritorio/main_app.py --check
    } else {
        python escritorio/main_app.py
    }
}
finally {
    Pop-Location
}
