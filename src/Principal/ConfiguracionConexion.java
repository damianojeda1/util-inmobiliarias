package Principal;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

final class ConfiguracionConexion {
    final String url;
    final String usuario;
    final String clave;

    private ConfiguracionConexion(String url, String usuario, String clave) {
        this.url = url;
        this.usuario = usuario;
        this.clave = clave;
    }

    static ConfiguracionConexion cargar() throws IOException {
        String url = System.getenv("UTIL_INMOBILIARIA_JDBC_URL");
        if (url != null && !url.isEmpty()) {
            return new ConfiguracionConexion(url, System.getenv("UTIL_INMOBILIARIA_DB_USER"),
                    System.getenv("UTIL_INMOBILIARIA_DB_PASSWORD"));
        }

        String ruta = System.getProperty("util.inmobiliaria.config");
        String appData = System.getenv("LOCALAPPDATA");
        if (ruta == null && (appData == null || appData.isEmpty())) {
            return null;
        }
        Path archivo = ruta == null
                ? Paths.get(appData, "Util Inmobiliaria", "conexion.json")
                : Paths.get(ruta);
        if (ruta == null && Files.notExists(archivo)) {
            return null;
        }
        if (!Files.isRegularFile(archivo)) {
            throw new IOException("No se encontró el archivo de conexión de la instalación.");
        }
        return leerInstalacion(archivo.toAbsolutePath());
    }

    private static ConfiguracionConexion leerInstalacion(Path archivo) throws IOException {
        // PowerShell descifra la credencial DPAPI con la misma cuenta usada para instalar.
        String comando = "$ErrorActionPreference='Stop'; $ProgressPreference='SilentlyContinue'; try {"
                + "Import-Module (Join-Path $PSHOME 'Modules/Microsoft.PowerShell.Security/Microsoft.PowerShell.Security.psd1');"
                + "$c=Get-Content -LiteralPath $env:UTIL_INMOBILIARIA_CONFIG_ARCHIVO -Raw | ConvertFrom-Json;"
                + "$p=[Net.NetworkCredential]::new('', (ConvertTo-SecureString $c.ClaveProtegida)).Password;"
                + "$url='jdbc:postgresql://127.0.0.1:' + $c.Puerto + '/' + $c.Base;"
                + "foreach ($v in @($url, $c.Usuario, $p, $c.PgDump)) {"
                + "Write-Output ([Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes([string]$v)));"
                + "}; } catch { Write-Output ($_.Exception.GetType().Name + ' ' + $_.Exception.CommandName); exit 1 }";
        String comandoCodificado = Base64.getEncoder().encodeToString(
                comando.getBytes(StandardCharsets.UTF_16LE));
        ProcessBuilder proceso = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive",
                "-WindowStyle", "Hidden", "-EncodedCommand", comandoCodificado);
        proceso.environment().put("UTIL_INMOBILIARIA_CONFIG_ARCHIVO", archivo.toString());
        Process lector = proceso.start();
        try {
            if (!lector.waitFor(15, TimeUnit.SECONDS)) {
                throw new IOException("No se pudo leer la conexión guardada para esta cuenta de Windows.");
            }
            try (BufferedReader salida = new BufferedReader(
                    new InputStreamReader(lector.getInputStream(), StandardCharsets.US_ASCII))) {
                if (lector.exitValue() != 0) {
                    String detalle = salida.readLine();
                    throw new IOException("No se pudo leer la conexión guardada para esta cuenta de Windows."
                            + (detalle != null && detalle.matches("[A-Za-z]+Exception [A-Za-z-]*")
                                    ? " " + detalle.trim() : ""));
                }
                ConfiguracionConexion configuracion = new ConfiguracionConexion(
                        decodificar(salida.readLine()), decodificar(salida.readLine()),
                        decodificar(salida.readLine()));
                String pgDump = decodificar(salida.readLine());
                if (!pgDump.isEmpty()) {
                    System.setProperty("util.inmobiliaria.pgDump", pgDump);
                }
                return configuracion;
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IOException("Se interrumpió la lectura de la conexión.", ex);
        } finally {
            if (lector.isAlive()) {
                lector.destroy();
            }
        }
    }

    private static String decodificar(String linea) throws IOException {
        if (linea == null) {
            throw new IOException("La configuración de conexión está incompleta.");
        }
        try {
            return new String(Base64.getDecoder().decode(linea), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            throw new IOException("La configuración de conexión está dañada.", ex);
        }
    }
}
