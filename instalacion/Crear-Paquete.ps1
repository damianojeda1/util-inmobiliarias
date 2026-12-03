#requires -Version 5.1
param(
    [string]$Distribucion = (Join-Path (Split-Path -Parent $PSScriptRoot) 'dist'),
    [string]$Salida = (Join-Path (Split-Path -Parent $PSScriptRoot) 'dist/Util-Inmobiliaria-Instalador.zip'),
    [string]$DriverPath
)

$ErrorActionPreference = 'Stop'
$raiz = Split-Path -Parent $PSScriptRoot
$jar = Get-Item -LiteralPath (Join-Path $Distribucion 'Util_inmobiliarias.jar')
$libs = Get-Item -LiteralPath (Join-Path $Distribucion 'lib')
$Salida = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($Salida)
$archivos = @{
    'dist/Util_inmobiliarias.jar' = $jar.FullName
    'INSTALACION.md' = (Join-Path $PSScriptRoot 'INSTALACION.md')
}
foreach ($archivo in @('Instalar.cmd', 'Instalar-UtilInmobiliaria.ps1', 'Abrir.cmd', 'AbrirDebug.bat',
        'Abrir-UtilInmobiliaria.ps1', 'InicializarCliente.sql', 'Actualizar.cmd',
        'Actualizar-UtilInmobiliaria.ps1')) {
    $archivos["instalacion/$archivo"] = Join-Path $PSScriptRoot $archivo
}
foreach ($archivo in @('Create_Schema.sql', 'IniciarLocalidades.sql')) {
    $archivos["src/ScriptSql/$archivo"] = Join-Path $raiz "src/ScriptSql/$archivo"
}
foreach ($lib in (Get-ChildItem -LiteralPath $libs.FullName -Filter '*.jar' -File)) {
    if ($lib.Name -notlike 'postgresql-*.jar') {
        $archivos["dist/lib/$($lib.Name)"] = $lib.FullName
    }
}
if ($DriverPath) {
    $archivos['instalacion/postgresql-42.7.15.jar'] = (Resolve-Path -LiteralPath $DriverPath).Path
}

Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
$archivoZip = [IO.File]::Open($Salida, [IO.FileMode]::CreateNew)
$zip = $null
try {
    $zip = [IO.Compression.ZipArchive]::new($archivoZip, [IO.Compression.ZipArchiveMode]::Create)
    foreach ($entrada in ($archivos.Keys | Sort-Object)) {
        [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $archivos[$entrada], $entrada) | Out-Null
    }
} finally {
    if ($zip) { $zip.Dispose() }
    $archivoZip.Dispose()
}
Write-Output $Salida
