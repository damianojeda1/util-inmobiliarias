# Instalar Util Inmobiliaria en una PC nueva

## Preparar el paquete

En la PC de desarrollo, generar una distribución nueva con **Clean and Build** en NetBeans o con `ant jar` desde la raíz después de limpiar el proyecto. Luego ejecutar en PowerShell:

```powershell
.\instalacion\Crear-Paquete.ps1
```

Se genera `dist\Util-Inmobiliaria-Instalador.zip`. El ZIP lleva la aplicación, las bibliotecas y los SQL de instalación. Para instalar sin Internet, agregar al comando `-DriverPath "C:\ruta\postgresql-42.7.15.jar"` con el [driver oficial de pgJDBC](https://jdbc.postgresql.org/changelogs/2026-11-23-42.7.15-release/). El instalador verifica su SHA-256. Si el ZIP ya existe, elegir otro nombre con `-Salida`.

## Instalar en la PC del cliente

1. Instalar [PostgreSQL para Windows](https://www.postgresql.org/download/windows/) con su servicio local y las herramientas de línea de comandos. Conservar la contraseña que se asigna al administrador de PostgreSQL. Usar el puerto 5432 o anotar el puerto elegido.
2. Instalar Java 8 o superior y verificar en PowerShell que `java -version` funciona.
3. Descomprimir el ZIP. Desde la carpeta extraída, abrir `instalacion\Instalar.cmd` con la cuenta de Windows que usará la aplicación. Si Windows bloquea los scripts del paquete, abrir las propiedades del ZIP de origen, marcar **Desbloquear** si aparece y volver a extraerlo.
4. Ingresar los datos del titular, su usuario y una clave inicial de 12 a 50 caracteres. La clave de administración de PostgreSQL se solicita por separado. Buscar la localidad por nombre y elegir el ID si hay varias coincidencias. Enter en la búsqueda muestra Río Cuarto.
5. Al terminar, abrir `Abrir.cmd` en `%LOCALAPPDATA%\Util Inmobiliaria` e iniciar sesión con el usuario inicial. Para registrar el primer inmueble, crear primero su propietario en el ABM de personas. El sector **Sin clasificar** ya está disponible.

Para otro puerto, nombre de base o carpeta:

```powershell
.\instalacion\Instalar-UtilInmobiliaria.ps1 -Puerto 5433 -Base inmobiliaria_cliente -Destino 'C:\Util Inmobiliaria'
```

El instalador crea una base nueva, un rol de PostgreSQL para la aplicación y el primer titular. Si la base o la carpeta ya existen, se detiene. Si falla durante el alta, intenta retirar solo la base y el rol que llegó a crear en esa ejecución. Al final comprueba la conexión con el mismo Java y driver que usará el acceso `Abrir.cmd`.

La credencial técnica de la conexión queda protegida por Windows para la cuenta que ejecutó la instalación. Si otra cuenta de Windows tiene que usar la aplicación, necesita configurar su propio acceso. La clave para entrar en la aplicación usa el mecanismo de autenticación actual.

## Actualizar una instalación existente

1. Cerrá Util Inmobiliaria.
2. Descomprimí el ZIP de la nueva versión y ejecutá `instalacion\Actualizar.cmd`.
3. Volvé a abrir el programa con `Abrir.cmd`.

El actualizador reemplaza el JAR, conserva el anterior como `Util_inmobiliarias.anterior.jar` y deja intactos la configuración, la base y los adjuntos. Sirve para versiones compatibles con las bibliotecas de la instalación existente. Si instalaste en otra carpeta, ejecutá `Actualizar.cmd -Destino "C:\otra carpeta"`.

## Diagnóstico de arranque

Si necesitás ver los errores de arranque, ejecutá `AbrirDebug.bat`. Mantiene la consola visible durante el uso y al cerrar la aplicación.

## Copias de seguridad

Hacer una primera copia desde **Opciones** y guardar el archivo fuera de la carpeta instalada. Los archivos adjuntos de contratos se guardan en `Documentos\Util Inmobiliaria` y se copian aparte.
