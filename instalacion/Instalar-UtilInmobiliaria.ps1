#requires -Version 5.1
param(
    [ValidatePattern('^[a-z][a-z0-9_]{0,39}$')][string]$Base = 'inmobiliaria',
    [ValidateRange(1, 65535)][int]$Puerto = 5432,
    [string]$Psql,
    [string]$AdministradorPostgres = 'postgres',
    [securestring]$ClaveAdministrador,
    [string]$Nombre,
    [string]$Documento,
    [string]$Domicilio,
    [string]$Telefono,
    [int]$CiudadId,
    [string]$Login,
    [securestring]$ClaveInicial,
    [string]$Destino = (Join-Path $env:LOCALAPPDATA 'Util Inmobiliaria'),
    [string]$DriverPath
)

$ErrorActionPreference = 'Stop'
$OutputEncoding = [System.Text.UTF8Encoding]::new($false)
$raiz = Split-Path -Parent $PSScriptRoot
$jar = Join-Path $raiz 'dist/Util_inmobiliarias.jar'
$bibliotecas = Join-Path $raiz 'dist/lib'
$sql = Join-Path $raiz 'src/ScriptSql'
$rol = "ui_$Base"
$Destino = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($Destino).TrimEnd('\', '/')

if (!$Psql) {
    $Psql = (Get-Command psql.exe -ErrorAction SilentlyContinue).Source
    if (!$Psql) {
        $Psql = Get-ChildItem "${env:ProgramFiles}/PostgreSQL/*/bin/psql.exe" |
            Sort-Object { [version]("$($_.Directory.Parent.Name).0") } -Descending |
            Select-Object -First 1 -ExpandProperty FullName
    }
}
if (!$Psql -or !(Test-Path -LiteralPath $Psql -PathType Leaf)) {
    throw 'No se encontro psql.exe. Instale PostgreSQL o indique -Psql.'
}
if (!(Get-Command java.exe -ErrorAction SilentlyContinue)) { throw 'No se encontro Java en PATH.' }
foreach ($archivo in @($jar, $bibliotecas, (Join-Path $sql 'Create_Schema.sql'),
        (Join-Path $sql 'IniciarLocalidades.sql'))) {
    if (!(Test-Path -LiteralPath $archivo)) {
        throw "Falta $archivo. Use el paquete de instalacion completo."
    }
}
if (Test-Path -LiteralPath $Destino) { throw "Ya existe la carpeta $Destino. Elija otro destino." }
Add-Type -AssemblyName System.IO.Compression.FileSystem
$distribucion = [IO.Compression.ZipFile]::OpenRead($jar)
try {
    if (!$distribucion.GetEntry('Recursos/instalador-version.txt')) {
        throw 'El JAR de dist es anterior al instalador. Use el ZIP actualizado o recompile el proyecto.'
    }
} finally {
    $distribucion.Dispose()
}

if (!$Nombre) { $Nombre = Read-Host 'Nombre o razon social del titular' }
if (!$Documento) { $Documento = Read-Host 'CUIT del titular' }
if (!$PSBoundParameters.ContainsKey('Domicilio')) { $Domicilio = Read-Host 'Domicilio' }
if (!$PSBoundParameters.ContainsKey('Telefono')) { $Telefono = Read-Host 'Telefono' }
if (!$Login) { $Login = Read-Host 'Usuario inicial de la aplicacion' }
if (!$ClaveInicial) { $ClaveInicial = Read-Host 'Clave inicial de la aplicacion' -AsSecureString }
if (!$ClaveAdministrador) { $ClaveAdministrador = Read-Host 'Clave de administracion de PostgreSQL' -AsSecureString }

$Nombre = $Nombre.Trim()
$Documento = $Documento.Trim()
$Login = $Login.Trim()
if (!$Nombre -or $Nombre.Length -gt 100 -or !$Documento -or $Documento.Length -gt 20 -or
    $Domicilio.Length -gt 100 -or $Telefono.Length -gt 50 -or !$Login -or $Login.Length -gt 50 -or
    $ClaveInicial.Length -lt 3 -or $ClaveInicial.Length -gt 50) {
    throw 'Revise los campos obligatorios y use una clave inicial de 12 a 50 caracteres.'
}

function Invoke-Base {
    param([string]$Usuario, [string]$NombreBase, [string]$Texto, [string]$Archivo)
    $opciones = @('-X', '-w', '-q', '-A', '-t', '-v', 'ON_ERROR_STOP=1', '-h', '127.0.0.1',
                  '-p', $Puerto, '-U', $Usuario, '-d', $NombreBase)
    if ($Archivo) { & $Psql @opciones -f $Archivo }
    else { $Texto | & $Psql @opciones }
    if ($LASTEXITCODE -ne 0) { throw "Fallo psql en la base $NombreBase." }
}

# psql de Windows lee las variables de entorno con la pagina de codigos local.
function ConvertTo-Base64Utf8([string]$Valor) {
    [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes($Valor))
}

$admin = [System.Net.NetworkCredential]::new('', $ClaveAdministrador).Password
$claveDb = [guid]::NewGuid().ToString('N') + [guid]::NewGuid().ToString('N')
$temporal = "$Destino.preparando-$([guid]::NewGuid().ToString('N'))"
$baseCreada = $false
$rolCreado = $false
$instalado = $false
$variables = @{
    PGCLIENTENCODING = 'UTF8'
    PGPASSWORD = $admin
    UTIL_ALTA_BASE = $Base
    UTIL_ALTA_ROL = $rol
    UTIL_ALTA_CLAVE_BD = $claveDb
    UTIL_ALTA_NOMBRE = ConvertTo-Base64Utf8 $Nombre
    UTIL_ALTA_DOCUMENTO = ConvertTo-Base64Utf8 $Documento
    UTIL_ALTA_DOMICILIO = ConvertTo-Base64Utf8 $Domicilio
    UTIL_ALTA_TELEFONO = ConvertTo-Base64Utf8 $Telefono
    UTIL_ALTA_LOGIN = ConvertTo-Base64Utf8 $Login
    UTIL_ALTA_CLAVE = ConvertTo-Base64Utf8 ([System.Net.NetworkCredential]::new('', $ClaveInicial).Password)
    UTIL_ALTA_CIUDAD = ''
    UTIL_ALTA_BUSQUEDA = ''
}
$anteriores = @{}
$encodingConsola = [Console]::OutputEncoding
foreach ($variable in $variables.Keys) {
    $anteriores[$variable] = [Environment]::GetEnvironmentVariable($variable, 'Process')
    [Environment]::SetEnvironmentVariable($variable, $variables[$variable], 'Process')
}

try {
    [Console]::OutputEncoding = $OutputEncoding
    $existe = Invoke-Base $AdministradorPostgres postgres @'
\getenv base UTIL_ALTA_BASE
SELECT count(*) FROM pg_database WHERE datname = :'base';
'@
    if ($existe -ne '0') { throw "La base $Base ya existe. Use otro nombre." }

    New-Item -ItemType Directory -Path $temporal | Out-Null
    $archivos = @($jar, $bibliotecas, (Join-Path $PSScriptRoot 'Abrir-UtilInmobiliaria.ps1'),
                  (Join-Path $PSScriptRoot 'Abrir.cmd'), (Join-Path $PSScriptRoot 'AbrirDebug.bat'))
    Copy-Item -LiteralPath $archivos -Destination $temporal -Recurse
    $driver = Join-Path $temporal 'postgresql-42.7.15.jar'
    if (!$DriverPath) { $DriverPath = Join-Path $PSScriptRoot 'postgresql-42.7.15.jar' }
    if (Test-Path -LiteralPath $DriverPath -PathType Leaf) {
        Copy-Item -LiteralPath $DriverPath -Destination $driver
    } else {
        $urlDriver = 'https://repo.maven.apache.org/maven2/org/postgresql/postgresql/42.7.15/postgresql-42.7.15.jar'
        Invoke-WebRequest -UseBasicParsing -Uri $urlDriver -OutFile $driver
    }
    if ((Get-FileHash -LiteralPath $driver -Algorithm SHA256).Hash -ne
        '9776FCA62DFC84F312D5C1AFF9791F6F3CF56D518A8ECA4A3A8DCA7A95EF8881') {
        throw 'La suma SHA-256 del driver PostgreSQL no coincide.'
    }

    Invoke-Base $AdministradorPostgres postgres @'
\getenv rol UTIL_ALTA_ROL
\getenv clave UTIL_ALTA_CLAVE_BD
SET password_encryption = 'scram-sha-256';
CREATE ROLE :"rol" LOGIN PASSWORD :'clave';
'@
    $rolCreado = $true
    Invoke-Base $AdministradorPostgres postgres @'
\getenv base UTIL_ALTA_BASE
\getenv rol UTIL_ALTA_ROL
CREATE DATABASE :"base" WITH OWNER = :"rol" TEMPLATE = template0 ENCODING = 'UTF8';
'@
    $baseCreada = $true
    $env:PGPASSWORD = $claveDb

    Write-Host 'Cargando esquema y catalogos...'
    Invoke-Base $rol $Base -Archivo (Join-Path $sql 'Create_Schema.sql')
    Invoke-Base $rol $Base -Archivo (Join-Path $sql 'IniciarLocalidades.sql')

    if (!$CiudadId) {
        $busqueda = Read-Host 'Nombre o comienzo de la localidad (Enter para Rio Cuarto)'
        if (!$busqueda.Trim()) { $busqueda = 'Rio Cuarto' }
        $env:UTIL_ALTA_BUSQUEDA = ConvertTo-Base64Utf8 ($busqueda.Trim())
        $coincidencias = @(Invoke-Base $rol $Base @'
\getenv busqueda UTIL_ALTA_BUSQUEDA
WITH termino AS (SELECT lower(convert_from(decode(:'busqueda', 'base64'), 'UTF8')) AS nombre)
SELECT c.id_ciudad, c.nombre_ciudad, p.nombre_provincia
FROM inmobiliaria.ciudad c JOIN inmobiliaria.provincia p ON p.id_provincia = c.id_provincia_ciudad
CROSS JOIN termino
WHERE strpos(lower(c.nombre_ciudad), termino.nombre) = 1
ORDER BY (lower(c.nombre_ciudad) = termino.nombre) DESC, c.nombre_ciudad, p.nombre_provincia
LIMIT 50;
'@)
        if ($coincidencias.Count -eq 0) {
            throw 'No se encontraron localidades. Pruebe con la grafia del catalogo.'
        }
        $coincidencias | ForEach-Object { Write-Host ($_ -replace '\|', '  |  ') }
        if ($coincidencias.Count -eq 1) { $CiudadId = [int]($coincidencias[0].Split('|')[0]) }
        else {
            $CiudadId = [int](Read-Host 'ID de la localidad del titular')
            if (!($coincidencias | Where-Object { $_.StartsWith("$CiudadId|") })) {
                throw 'Seleccione un ID mostrado en la lista.'
            }
        }
    }
    $env:UTIL_ALTA_CIUDAD = "$CiudadId"
    Invoke-Base $rol $Base -Archivo (Join-Path $PSScriptRoot 'InicializarCliente.sql') | Out-Null

    @{
        Base = $Base
        Puerto = $Puerto
        Usuario = $rol
        PgDump = (Join-Path (Split-Path -Parent (Resolve-Path -LiteralPath $Psql).Path) 'pg_dump.exe')
        ClaveProtegida = (ConvertTo-SecureString $claveDb -AsPlainText -Force | ConvertFrom-SecureString)
    } | ConvertTo-Json | Set-Content -LiteralPath (Join-Path $temporal 'conexion.json') -Encoding UTF8

    & (Join-Path $temporal 'Abrir-UtilInmobiliaria.ps1') -ComprobarConexion
    [IO.Directory]::Move($temporal, $Destino)
    $instalado = $true
    Write-Host "Instalacion completa. Abra $Destino\Abrir.cmd"
} finally {
    if (!$instalado) {
        $env:PGPASSWORD = $admin
        try {
            if ($baseCreada) {
                Invoke-Base $AdministradorPostgres postgres @'
\getenv base UTIL_ALTA_BASE
DROP DATABASE :"base";
'@
            }
            if ($rolCreado) {
                Invoke-Base $AdministradorPostgres postgres @'
\getenv rol UTIL_ALTA_ROL
DROP ROLE :"rol";
'@
            }
        } catch {
            Write-Warning "No se pudo revertir por completo la instalacion de $Base. $_"
        }
        $carpeta = Get-Item -LiteralPath $temporal -ErrorAction SilentlyContinue
        if ($carpeta -and $carpeta.FullName -eq $temporal -and
            !($carpeta.Attributes -band [IO.FileAttributes]::ReparsePoint)) {
            Remove-Item -LiteralPath $carpeta.FullName -Recurse -Force
        }
    }
    foreach ($variable in $anteriores.Keys) {
        [Environment]::SetEnvironmentVariable($variable, $anteriores[$variable], 'Process')
    }
    [Console]::OutputEncoding = $encodingConsola
}
