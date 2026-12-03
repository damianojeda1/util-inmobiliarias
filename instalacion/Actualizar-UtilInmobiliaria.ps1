#requires -Version 5.1
param([string]$Destino = (Join-Path $env:LOCALAPPDATA 'Util Inmobiliaria'))

$ErrorActionPreference = 'Stop'
$origen = Join-Path (Split-Path -Parent $PSScriptRoot) 'dist/Util_inmobiliarias.jar'
$destino = (Resolve-Path -LiteralPath $Destino).Path
$jar = Join-Path $destino 'Util_inmobiliarias.jar'
if (!(Test-Path -LiteralPath (Join-Path $destino 'conexion.json') -PathType Leaf) -or
    !(Test-Path -LiteralPath $jar -PathType Leaf)) {
    throw 'No se encontro una instalacion de Util Inmobiliaria en esa carpeta.'
}

Add-Type -AssemblyName System.IO.Compression.FileSystem
$paquete = [IO.Compression.ZipFile]::OpenRead($origen)
try {
    if (!$paquete.GetEntry('Recursos/instalador-version.txt') -or
        !$paquete.GetEntry('Principal/Inmobiliaria.class')) {
        throw 'Use el JAR de un paquete de Util Inmobiliaria actualizado.'
    }
} finally {
    $paquete.Dispose()
}

if ((Get-FileHash -LiteralPath $origen).Hash -eq (Get-FileHash -LiteralPath $jar).Hash) {
    Write-Host 'La aplicacion ya tiene esta version.'
    exit 0
}

$temporal = Join-Path $destino ("Util_inmobiliarias-$([guid]::NewGuid().ToString('N')).tmp")
$respaldo = Join-Path $destino 'Util_inmobiliarias.anterior.jar'
try {
    try {
        $enUso = [IO.File]::Open($jar, 'Open', 'Read', 'None')
        $enUso.Dispose()
    } catch [IO.IOException] {
        throw 'Cerra Util Inmobiliaria y volve a ejecutar Actualizar.cmd.'
    }
    Copy-Item -LiteralPath $origen -Destination $temporal
    [IO.File]::Replace($temporal, $jar, $respaldo)
} finally {
    if (Test-Path -LiteralPath $temporal) { Remove-Item -LiteralPath $temporal -Force }
}
Write-Host 'Programa actualizado. Volve a abrirlo con Abrir.cmd.'
