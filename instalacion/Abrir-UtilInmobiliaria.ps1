param([switch]$ComprobarConexion, [switch]$DebugConsola)

$ErrorActionPreference = 'Stop'
$carpeta = $PSScriptRoot
if (!(Test-Path -LiteralPath (Join-Path $carpeta 'conexion.json') -PathType Leaf)) {
    $carpeta = Join-Path $env:LOCALAPPDATA 'Util Inmobiliaria'
}
$archivoConexion = Join-Path $carpeta 'conexion.json'
if (!(Test-Path -LiteralPath $archivoConexion -PathType Leaf)) {
    throw 'No se encontro una instalacion terminada. Si elegiste otro destino, abri Abrir.cmd desde esa carpeta.'
}
$config = Get-Content -LiteralPath $archivoConexion -Raw | ConvertFrom-Json
$clave = ConvertTo-SecureString $config.ClaveProtegida
$env:UTIL_INMOBILIARIA_JDBC_URL = "jdbc:postgresql://127.0.0.1:$($config.Puerto)/$($config.Base)"
$env:UTIL_INMOBILIARIA_DB_USER = $config.Usuario
$env:UTIL_INMOBILIARIA_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $clave).Password
$env:UTIL_INMOBILIARIA_PG_DUMP = $config.PgDump

Push-Location -LiteralPath $carpeta
try {
    $argumentos = @('-cp', 'postgresql-42.7.15.jar;Util_inmobiliarias.jar;lib/*', 'Principal.Inmobiliaria')
    if ($ComprobarConexion -or $DebugConsola) {
        if ($DebugConsola) {
            Write-Host "Util Inmobiliaria - registro: $carpeta\logExep.txt"
            $argumentos = @('-Dutil.inmobiliaria.debug=true') + $argumentos
        }
        if ($ComprobarConexion) { $argumentos += '--comprobar-conexion' }
        & java.exe @argumentos
        if ($LASTEXITCODE -ne 0) { throw 'La aplicacion no pudo iniciarse.' }
    } else {
        $javaw = (Get-Command javaw.exe).Source
        Start-Process -FilePath $javaw -ArgumentList $argumentos -WorkingDirectory $carpeta
    }
} finally {
    Pop-Location
    Remove-Item Env:UTIL_INMOBILIARIA_JDBC_URL, Env:UTIL_INMOBILIARIA_DB_USER,
                Env:UTIL_INMOBILIARIA_DB_PASSWORD, Env:UTIL_INMOBILIARIA_PG_DUMP -ErrorAction SilentlyContinue
}
