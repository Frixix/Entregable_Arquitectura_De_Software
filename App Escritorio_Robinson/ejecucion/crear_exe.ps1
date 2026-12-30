# Genera Ejecutables\SIRCD-Escritorio.exe (no necesita Python en el PC donde se use).
# La contraseña de la base NO va dentro del .exe: se lee de un archivo ".env" puesto a su lado.
$ErrorActionPreference = "Stop"
$AppRoot = Split-Path -Parent $PSScriptRoot
$Salida = Join-Path (Split-Path -Parent $AppRoot) "Ejecutables"
$Temporal = Join-Path $env:TEMP "sircd-exe"

Push-Location $AppRoot
try {
    $ErrorActionPreference = "Continue"
    python -m pip install --quiet -r requirements.txt pyinstaller
    python -m PyInstaller --noconfirm --clean --onefile --windowed --name "SIRCD-Escritorio" `
        --paths . --collect-all customtkinter --collect-all psycopg_binary `
        --hidden-import psycopg --hidden-import bcrypt --collect-submodules mysql.connector `
        --distpath $Salida --workpath $Temporal --specpath $Temporal escritorio/main_app.py
    if ($LASTEXITCODE -ne 0) { throw "PyInstaller falló (código $LASTEXITCODE)." }
    Write-Host "Listo: $Salida\SIRCD-Escritorio.exe" -ForegroundColor Green
}
finally {
    Pop-Location
}
