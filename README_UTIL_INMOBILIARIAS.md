# Util – Inmobiliarias
## Documento maestro de arquitectura, funcionamiento y refactorización

**Fecha de referencia:** 30/11/2026  
**Estado:** diagnóstico inicial y diseño de la arquitectura objetivo.  
**Alcance:** aplicación de escritorio existente; prioridad en contratos de alquiler, importes, deuda y comprobantes.

> Este documento distingue comportamiento observado, defectos detectados y propuestas. No certifica el estado de la base instalada. `Create Schema.sql` puede estar desactualizado y es un script de instalación inicial, no una migración.

## 1. Objetivos

- Modernizar progresivamente la aplicación sin perder funcionalidades ni información histórica.
- Permitir editar y reabrir contratos vigentes, rescindidos y finalizados, con validaciones de integridad y advertencias explícitas ante consecuencias contables.
- Separar interfaz gráfica, persistencia, datos transportados y reglas de negocio mediante DAO, DTO y Service.
- Preservar recibos, liquidaciones, pagos, servicios, saldos y períodos cobrados.
- Mantener los formularios de NetBeans y sus archivos `.form` durante la migración funcional.
- Evitar una reescritura integral de una sola vez; migrar por casos de uso comprobables.

## 2. Tecnología y arquitectura actual

| Elemento | Tecnología observada |
|---|---|
| Aplicación | Java de escritorio, Swing (`JFrame`, `JDialog`, `JTable`) |
| Diseñador | NetBeans, `GroupLayout`, código generado `initComponents()` |
| Componentes | Edisoncor GUI, JCalendar/JDateChooser, SwingX/JXDatePicker |
| Base | PostgreSQL, esquema `inmobiliaria` |
| Acceso | JDBC, `Conexion`, `SqlMetodo` |
| Impresión | iText (`com.itextpdf.text`), PDF A4 |
| Modelos existentes | `Objetos.Tripla`, `Objetos.Comprobante`, modelos de tabla Swing |
| Estado compartido | `Datos.Instancias`, `Datos.Macros`, utilidades `Datos.Procedimientos` |

No se ha verificado en esta revisión la versión de Java, PostgreSQL, driver JDBC, bibliotecas ni configuración completa de compilación. No se presupone Maven, Quarkus ni una API remota para este proyecto.

### 2.1 Estructura identificada

Árbol lógico de paquetes/clases observados o referenciados por el código. No es un inventario exhaustivo del repositorio. Los elementos marcados con `(*)` están referenciados pero su implementación completa no fue entregada en esta revisión.

```text
src/
├── Principal/
│   └── PantallaPrincipal.java
├── ABM/
│   ├── ABMContratoA.java
│   ├── ABMContratoV.java (*)
│   ├── ABMInmuebles.java
│   ├── AltaPersona.java (*)
│   ├── FechaProximoCobro.java
│   └── SeleccionarTipoReajuste.java
├── Consulta/
│   ├── ElegirAlquiler.java
│   ├── ElegirInmueble.java
│   └── ElegirCliente.java (*)
├── Listados/
│   ├── ListaContratos.java
│   ├── ColoresTablaContratoA.java (*)
│   ├── PresentacionServicios.java (*)
│   ├── MisComprobantes.java
│   └── Anulados.java (*)
├── Contabilidad/
│   ├── CuentaCorriente.java
│   └── ColoresTablaCuentaCorriente.java (*)
├── Facturacion/
│   ├── Facturacion.java
│   ├── LogicaFactura.java
│   └── Impresion/
│       ├── ImpresionComprobante.java
│       └── imágenes de cabecera
├── Reportes/
│   ├── Estadisticas.java (*)
│   └── CuentaCorrienteReport.java (*)
├── Objetos/
│   ├── Tripla.java
│   ├── Comprobante.java
│   └── Inmueble.java
├── Datos/
│   ├── Instancias.java (*)
│   ├── Macros.java (*)
│   └── Procedimientos.java (*)
├── ProcedimientosSQL/
│   ├── Conexion.java
│   ├── ConexionManual.java (*)
│   ├── ConexionRemota.java (*)
│   └── SqlMetodo.java
└── Recursos/
    └── Imagenes/ y otros recursos gráficos
```

Los formularios visuales tienen sus correspondientes `.form` cuando fueron construidos con el diseñador. También existe un `Create Schema.sql` de referencia y un `ip.txt` de configuración de conexiones. Su ubicación física exacta en el repositorio no se ha confirmado.

### 2.2 Dependencias actuales

```mermaid
flowchart TD
    UI[PantallaPrincipal y ventanas Swing] --> ABM[ABM y selectores]
    UI --> FAC[Facturacion]
    UI --> LIST[Listados y CuentaCorriente]
    FAC --> AJ[ABMContratoA.ajustarImporteAlquiler]
    FAC --> LF[LogicaFactura]
    FAC --> IMP[ImpresionComprobante]
    ABM --> SQL[SqlMetodo]
    LIST --> SQL
    IMP --> SQL
    SQL --> CON[Conexion JDBC compartida]
    CON --> DB[(PostgreSQL)]
```

Las ventanas mezclan eventos, validaciones, SQL, cálculo de importes y persistencia. `Datos.Instancias` reutiliza ventanas; por eso es indispensable reiniciar correctamente su estado interno al abrir un contrato nuevo o existente.

## 3. Módulos y responsabilidades actuales

| Clase | Responsabilidad observada |
|---|---|
| `PantallaPrincipal` | Listados de inmuebles, clientes, alquileres pendientes/todos, caja diaria, administración; acciones de abonar/deshacer y refresco de listas. |
| `ABMContratoA` | Alta, consulta y modificación de alquileres, vínculos a inmueble/personas, condiciones, historial de reajustes. |
| `ABMInmuebles` | Alta y edición de inmuebles, propietario, ubicación, servicios, valores y características por tipo; navegación al contrato vigente. |
| `ListaContratos` | Listado de alquileres/ventas, búsqueda, inclusión de cerrados, movimientos, presentación de servicios y eliminación. |
| `ElegirInmueble` | Selección por domicilio/tipo y disponibilidad; devuelve `Tripla(id, dirección, tipo)`. |
| `ElegirAlquiler` | Selección para recibos o liquidaciones; incluye titulares adicionales en la búsqueda de alquileres. |
| `FechaProximoCobro` | Diálogo modal para elegir mes/año de próximo cobro, devuelve `ok` y fecha. |
| `SeleccionarTipoReajuste` | Sugiere un nuevo importe y permite ingresarlo manualmente; devuelve `ok` e importe. |
| `Facturacion` | Talonario de alquiler, recibo simple y liquidación; carga conceptos, medios de pago, validación, delegación de persistencia e impresión. |
| `LogicaFactura` | Recibe `Comprobante` y expone `guardarFactura`, `guardarRecibo`, `guardarLiquidacion`; implementación revisada; persistencia legacy sin transacción común. |
| `ImpresionComprobante` | Generación/reimpresión de PDF y lectura de datos de comprobantes y pagos. |
| `CuentaCorriente` | Consulta de ítems de comprobantes aprobados por contrato, filtro de fechas, impresión y anulación del último comprobante según la tabla. |
| `MisComprobantes` | Listado unificado de recibos simples, de alquiler y liquidaciones; búsqueda, impresión y anulación según tipo. |
| `Conexion` / `SqlMetodo` | Conexiones y ejecución SQL; actualmente sin contrato de errores ni transacciones adecuadas para operaciones compuestas. |

## 4. Modelo de datos de referencia

El DDL entregado define 27 tablas. Los nombres sin comillas en PostgreSQL se normalizan a minúsculas. Verificar columnas, restricciones, índices, funciones y triggers reales antes de modificar datos.

| Grupo | Tablas del DDL |
|---|---|
| Ubicación | `provincia`, `ciudad`, `sector` |
| Personas y acceso | `persona`, `usuario` |
| Inmuebles | `inmueble`, `casa`, `departamento`, `local`, `campo`, `cochera`, `galpon`, `imagen` |
| Contratos | `contratoalquiler`, `contratoventa`, `garantea`, `garantev`, `inquilinosadicionales`, `importealquiler` |
| Comprobantes | `comprobante`, `pago`, `comprobantealquiler`, `item`, `pagoalquiler` |
| Servicios y caja | `servicio`, `serviciocomprobante`, `movimiento` |

```mermaid
erDiagram
    PERSONA ||--o{ INMUEBLE : propietario
    INMUEBLE ||--o{ CONTRATOALQUILER : inmueble
    PERSONA ||--o{ CONTRATOALQUILER : titular
    CONTRATOALQUILER ||--o{ GARANTEA : garantes
    PERSONA ||--o{ GARANTEA : persona
    CONTRATOALQUILER ||--o{ INQUILINOSADICIONALES : adicionales
    PERSONA ||--o{ INQUILINOSADICIONALES : persona
    CONTRATOALQUILER ||--o{ IMPORTEALQUILER : historial
    CONTRATOALQUILER ||--o{ COMPROBANTEALQUILER : comprobantes
    COMPROBANTEALQUILER ||--o{ ITEM : conceptos
    COMPROBANTEALQUILER ||--o{ PAGOALQUILER : pagos
    COMPROBANTEALQUILER ||--o{ SERVICIOCOMPROBANTE : servicios
    SERVICIO ||--o{ SERVICIOCOMPROBANTE : tipo
    PERSONA ||--o{ COMPROBANTE : cliente
    COMPROBANTE ||--o{ PAGO : pagos
```

### 4.1 Contrato de alquiler

| Campo (sufijo `_contratoalquiler`) | Significado |
|---|---|
| `id` | PK interna, SERIAL en DDL. Identidad estable. |
| `nro` | Número comercial, no equivale necesariamente al ID. |
| `estado` | Vigente, Rescindido, Finalizado. |
| `fecha`, `fin` | Inicio y finalización. |
| `monto`, `montoactual` | Importe inicial e importe actual usado por facturación. |
| `diavencimiento` | Día del mes para vencimiento. |
| `recargo`, `tipo_recargo` | Recargo diario; 1 porcentaje, 2 importe fijo. |
| `reajuste`, `tiemporeajuste` | Porcentaje e intervalo en meses. |
| `proximoajuste` | Próxima fecha de reajuste almacenada en contrato. |
| `proximocobro` | Mes a cobrar; cursor operativo, no prueba autónoma de pago. |
| `comision`, `tipo_comision` | Honorarios; 1 porcentaje, 2 importe fijo. |
| `deposito` | Depósito. |
| `saldo` | Saldo; valor positivo se usa como bonificación en facturación. |
| `id_inmueble`, `id_inquilino` | Los nombres físicos son `id_inmueble_contratoalquiler`, `id_inquilino_contratoalquiler`. |
| `observacion`, `path` | Observaciones y ruta asociada. |

El DDL declara dinero mayormente como `decimal(20,2)`, pero el saldo es `float`. No modificar su tipo sin verificar la versión real y los datos.

### 4.2 Historial de importes

`importealquiler` contiene ID, importe, fecha de vigencia, próximo ajuste y FK al contrato. El DDL de referencia no declara unicidad por contrato y fecha efectiva. No equivale a una tabla de cuotas mensuales.

### 4.3 Comprobantes

- `comprobante` + `pago`: recibos simples (`Recibo X`).
- `comprobantealquiler` + `item` + `pagoalquiler`: alquileres y liquidaciones.
- Tipos observados: `Recibo de Alquiler`, `Liquidacion`, `Recibo X`.
- Estados observados: `Aprobado`, `Anulado`.
- `id_comprobante_liquidacion = 0` identifica recibos aún no vinculados a liquidación según selector. Confirmar tratamiento de NULL y relaciones en producción.
- `item` guarda fecha, descripción e importe. No se observa tipo estructurado de concepto en el DDL aportado.
- `serviciocomprobante` relaciona comprobante y servicio, estado 0 pendiente / 1 abonado. IDs asumidos por facturación: Municipal 1, EMOS 2, Expensas 3; verificar datos reales.

## 5. Circuitos funcionales actuales

### 5.1 Alta de contrato

1. `ABMContratoA.mostrar()` limpia y deshabilita parte de la pantalla.
2. `ElegirInmueble.mostrar("Alquiler")` lista inmuebles sin contrato vigente y con estados admitidos.
3. El inmueble elegido aporta descripción y valor inicial; se propone número comercial mediante `MAX(nro)+1`.
4. Se agregan inquilino principal, adicionales y garantes. La primera fila de inquilinos es el titular.
5. Se cargan inicio, fin, importe, depósito, vencimiento, honorarios, recargos y reajustes.
6. `controles()` valida y pide próximo cobro en un diálogo modal.
7. `almacenar()` inserta contrato, modifica estado del inmueble, busca último ID, inserta relaciones y llama a `ajustarImporteAlquiler()`.
8. Se refrescan listados y se informa éxito.

**Defecto:** pasos 7–8 no garantizan atomicidad; `obtenerUltimo()` no garantiza identificar el INSERT propio en concurrencia. Debe usarse `INSERT ... RETURNING id_contratoalquiler`.

### 5.2 Edición y estados

`ListaContratos` muestra número comercial y lo pasa a `ABMContratoA.editar(int)`. `ABMInmuebles.btnVerContratoMousePressed()` también llama a ese método; `tieneContrato()` devuelve la PK, por lo que este llamado es incompatible con la búsqueda por número comercial del ABM. El ABM busca por número, pero reutiliza el argumento como PK en diversas operaciones.

Estados del combo: `Vigente `, `Rescindido ` y `Finalizado` (espacios reales en los dos primeros). El código habilita estado y fecha de fin solo bajo una condición de Vigente, y reutiliza ventanas con habilitación residual. `editable()` borra las tablas de personas, mezclando dos responsabilidades.

`ElegirInmueble` excluye inmuebles con contrato vigente, incluso el propio si se utiliza para editar sin contextualizar la selección. `estado_inmueble` mezcla disponibilidad/destino y ocupación (`Alquiler`, `Venta`, `Alquiler-Venta`, `Vigente`, `Finalizado`, entre otros por auditar). No imponer una equivalencia definitiva sin verificar estados reales y reglas de venta.

### 5.3 Reajustes

`ajustarImporteAlquiler(Frame, int)` consulta importe inicial, porcentaje, intervalo, próximo cobro e inicio/fin. Si no hay ajuste previo crea el importe inicial y actualiza `montoactual`. Luego recorre fechas de ajuste hasta el próximo cobro y abre `SeleccionarTipoReajuste` por cada una. El usuario confirma o modifica la sugerencia.

Fórmula de sugerencia actual: importe anterior × (1 + porcentaje / 100). Problemas: parte del importe inicial incluso cuando ya existe historial, guarda fechas efectivas repetidas usando la fecha inicial, ignora `ok` al cancelar, no usa el fin como límite, no garantiza transacción y no sincroniza explícitamente el campo próximo ajuste del contrato en este método. El botón Definir y el cambio de fecha inicial borran todo el historial antes de regenerarlo.

### 5.4 Deuda y próximo cobro

El sistema actual gira alrededor de `proximocobro`, no de cuotas independientes con estado de pago. El listado de pendientes de `PantallaPrincipal` filtra contratos vigentes cuyo próximo cobro es anterior a la fecha actual; esto no equivale necesariamente a mora después del día de vencimiento. `ListaContratos` muestra el período en la columna Debe. Debe distinguirse período pendiente, vencido, saldo monetario y servicios pendientes.

`PantallaPrincipal` tiene acciones manuales de avanzar/retroceder próximo cobro en un mes mediante UPDATE directo. `CuentaCorriente` retrocede un mes cuando anula un recibo. `LogicaFactura.actualizarProximoCobro()` confirma el avance de un mes por recibo y la finalización automática cuando el próximo cobro supera el fin contractual. No verifica cuántos períodos están incluidos ni garantiza que el comprobante se haya guardado íntegramente.

### 5.5 Talonario – recibo de alquiler

```mermaid
flowchart TD
  A[ElegirAlquiler: contrato vigente] --> B[cargarContrato]
  B --> C[ajustarImporteAlquiler: actualmente escribe BD]
  C --> D[cargarItems]
  D --> E[Alquiler + recargo + servicios - bonificación]
  E --> F[Editar conceptos y medios de pago]
  F --> G[controlGeneral y cargarObjetoComprobante]
  G --> H[LogicaFactura.guardarFactura]
  H --> I[Imprimir y refrescar]
```

`cargarItems()` obtiene el importe actual y fecha del próximo cobro, calcula número de período y total de meses mediante `age`, agrega recargo positivo, expensas, municipal, EMOS según valores actuales del inmueble y bonificación por saldo positivo. El usuario puede modificar conceptos/importes. Recargo actual: días entre hoy y próximo cobro más día de vencimiento menos uno; por día se aplica porcentaje sobre monto actual o importe fijo. Si próximo cobro no está normalizado al primero, o el vencimiento excede los días del mes, el cálculo puede desplazarse. La fecha de evaluación usa `current_date`, no necesariamente la fecha seleccionada del recibo.

Los conceptos, pagos y servicios se trasladan mediante `Comprobante` y listas de `Tripla`; existen conversiones a float. Los campos actuales de pago son efectivo y cheque, sin las antiguas tablas de pago. No cambiar el significado del saldo ni la admisión de pagos parciales sin revisar la persistencia.

### 5.6 Recibo simple

`Facturacion` permite seleccionar/validar cliente, ingresar importe y concepto, efectivo/cheque y observaciones; genera `Recibo X` mediante `LogicaFactura.guardarRecibo()`. Tanto `facturarRecibo()` como `cargarObjetoComprobanteRecibo()` usan `comp`, pese a existir `compR`; revisar reutilización y limpieza de objetos para evitar estado residual. El cliente genérico usa ID 1 cuando el nombre está vacío.

### 5.7 Liquidación al propietario

`ElegirAlquiler.listarLiquidaciones()` admite contratos con recibos aprobados sin liquidar, sin exigir estado Vigente. Es importante conservar esta capacidad después de rescindir o finalizar. `Facturacion` carga propietario, conceptos y honorarios; delega a `guardarLiquidacion(id_alquilerliquidacion, id_comprobantealquiler_asociado)`. La persistencia vincula un recibo mediante `id_comprobante_liquidacion`; el parámetro `idCompAlquiler` no se utiliza. Falta validar pertenencia al contrato, estado aprobado y ausencia de liquidación previa.

### 5.8 Cuenta corriente, anulaciones y caja

- `CuentaCorriente` recibe el número comercial (variable llamada `inmueble`), muestra ítems aprobados y permite filtrar por fecha de comprobante. Es una vista de operaciones, no un libro completo de obligaciones y créditos.
- `anularUltimoComp()` toma la última fila visible sin ORDER BY; puede anular un comprobante distinto al último real. Un recibo anulado retrocede próximo cobro un mes sin verificar liquidación asociada ni reconciliar saldo. Una liquidación anulada libera los recibos relacionados.
- `MisComprobantes` combina recibos simples, alquileres y liquidaciones. Anula recibo simple y liquidación; deriva la anulación de alquiler a CuentaCorriente. Utiliza un sorter y un filtro de expresiones regulares.
- `PantallaPrincipal.llenarTablasCaja()` consulta comprobantes/pagos y movimientos; revisar exclusión de anulados y conciliación por fecha de pago frente a fecha de comprobante.
- La anulación debe conservar el comprobante y dejar trazabilidad; no borrar documentos emitidos como mecanismo normal de corrección.

### 5.9 Impresión y riesgo histórico confirmado

`ImpresionComprobante.imprimirDB()` consulta cabecera, ítems y pagos persistidos, pero obtiene titular, propietario, dirección y tipo de inmueble mediante JOIN al contrato y personas actuales. Reimprimir después de cambiar esos datos puede generar un documento distinto del original. También arma nombres de PDF usando `numeroComp` antes de cargarlo en algunos caminos; revisar nombres válidos en Windows, recursos bajo `src/` en ejecución empaquetada y excepciones absorbidas.

Los archivos se generan bajo `user.home/Reportes/Comprobantes/MM-yyyy`. El PDF de alquiler/liquidación contiene original y duplicado. No se ha confirmado que todos los PDFs emitidos se conserven como archivo inmutable.

## 6. Arquitectura objetivo

Mantener Swing y el esquema existente durante las primeras etapas. Propuesta de organización por módulo (nombres nuevos, no existentes):

```text
src/
├── Contratos/
│   ├── DAO/ContratoAlquilerDAO.java
│   ├── DAO/ImporteAlquilerDAO.java
│   ├── DTO/ContratoAlquilerDTO.java
│   ├── DTO/ContratoAlquilerGuardarDTO.java
│   ├── DTO/ContratoAlquilerResumenDTO.java
│   ├── DTO/ImporteAlquilerDTO.java
│   ├── DTO/ImpactoEdicionContratoDTO.java
│   └── Service/ContratoAlquilerService.java
│   └── Service/ReajusteAlquilerService.java
├── Inmuebles/
│   ├── DAO/InmuebleDAO.java
│   ├── DTO/InmuebleDTO.java
│   ├── DTO/InmuebleResumenDTO.java
│   └── Service/InmuebleService.java
├── Personas/
│   ├── DAO/PersonaDAO.java
│   └── DTO/PersonaResumenDTO.java
├── Facturacion/
│   ├── DAO/ComprobanteAlquilerDAO.java
│   ├── DAO/ComprobanteDAO.java
│   ├── DTO/ComprobanteAlquilerDTO.java
│   ├── DTO/ItemComprobanteDTO.java
│   ├── DTO/PagoDTO.java
│   ├── DTO/ServicioComprobanteDTO.java
│   ├── DTO/LiquidacionDTO.java
│   └── Service/FacturacionService.java
│   └── Service/AnulacionComprobanteService.java
├── Contabilidad/
│   ├── DAO/CuentaCorrienteDAO.java
│   ├── DTO/PeriodoPendienteDTO.java
│   ├── DTO/MovimientoContratoDTO.java
│   └── Service/DeudaAlquilerService.java
├── ProcedimientosSQL/
│   ├── Conexion.java
│   ├── SqlMetodo.java (legado durante transición)
│   └── Transacciones.java (propuesto)
└── UI/Estilos/EstiloTablas.java (propuesto)
```

Los nombres respetan el estilo de paquetes existente; se podrán normalizar posteriormente si se acuerda. No crear todos los paquetes por adelantado: introducirlos cuando se migra el caso de uso correspondiente.

```mermaid
flowchart LR
 UI[Ventana Swing] --> S[Service]
 UI -. DTO .-> S
 S --> D[DAO]
 D --> DB[(PostgreSQL)]
 S --> T[Gestor transaccional]
 T --> D
```

### 6.1 Responsabilidades

- **UI:** leer campos, validar formato básico, presentar advertencias, recoger decisiones, mostrar DTO; sin SQL ni cálculos contables duplicados.
- **DTO:** datos tipados sin componentes Swing, ResultSet ni consultas. `BigDecimal` para dinero y porcentajes; `LocalDate` y `YearMonth` si Java/driver lo permiten. Diferenciar ID y número comercial.
- **DAO:** SQL parametrizado, mapeo de filas, cierre de recursos, métodos que propagan SQLException. No JOptionPane, no commit propio cuando participa en transacción de servicio.
- **Service:** validaciones de negocio, transiciones, impacto, cálculo, coordinación entre DAO, transacción única, manejo de concurrencia.
- **Impresión:** recibe datos consolidados del comprobante; no modifica contratos ni vuelve a calcular valores emitidos.

### 6.2 Contratos iniciales de API interna (propuestos)

```java
// DTOs Java convencionales; ajustar a versión de compilación.
ContratoAlquilerDTO buscarPorId(Connection c, int id) throws SQLException;
ContratoAlquilerDTO buscarPorNumero(Connection c, int numero) throws SQLException;
int insertar(Connection c, ContratoAlquilerGuardarDTO dto) throws SQLException;
int actualizar(Connection c, ContratoAlquilerGuardarDTO dto) throws SQLException;
List<ImporteAlquilerDTO> listarPorContrato(Connection c, int id) throws SQLException;
```

Servicios a implementar: `obtenerContrato`, `analizarImpactoEdicion`, `guardarContrato`, `prepararReajustes`, `confirmarReajustes`, `calcularPeriodoPendiente`, `emitirReciboAlquiler`, `emitirLiquidacion`, `anularComprobante`. Los métodos de consulta no deben escribir. Los diálogos de confirmación se realizan antes de iniciar una transacción larga; revalidar el estado bajo bloqueo al confirmar.

### 6.3 Conexión y transacciones

`Conexion` mantiene una conexión estática y lee endpoints desde `ip.txt`. Agregar una fábrica de conexión independiente a la misma base para operaciones compuestas. Usar try-with-resources, `setAutoCommit(false)`, commit único y rollback ante excepción. Nunca cerrar inadvertidamente la conexión global desde un DAO legado.

`SqlMetodo.runQuery()` ejecuta `executeQuery()` incluso para escrituras y devuelve una fila artificial con SQLState ante error. No utilizarlo en el código nuevo. Mantenerlo provisionalmente para módulos no migrados; agregar métodos parametrizados que propaguen excepciones. No modificar todos sus consumidores de golpe.

Bloquear el contrato (`SELECT ... FOR UPDATE`) al guardar/emitir/anular, y coordinar bloqueo de inmueble para evitar contratos vigentes incompatibles. Las rutas legadas que escriben los mismos datos deberán migrarse también; un bloqueo aislado no soluciona carreras con escritores no coordinados. Usar `RETURNING` para IDs, numeración comercial con estrategia y restricción verificadas, control de filas afectadas y confirmación de éxito después del commit.

## 7. Reglas de negocio objetivo (pendientes de aceptación)

| Cambio | Propuesta segura |
|---|---|
| Estado | Cualquier transición entre los tres estados. Reabrir sin destruir historial ni mover próximo cobro. |
| Fecha inicio/fin | Editable. Validar coherencia, advertir sobre períodos fuera del nuevo rango; no eliminar comprobantes ni historial automáticamente. |
| Próximo cobro | Corrección explícita con fecha anterior/nueva, motivo y advertencia de períodos repetidos u omitidos. |
| Importe inicial | Permitir corregir; separar dato contractual de reajuste efectivo y períodos cobrados. |
| Importe actual | Ajuste explícito con fecha efectiva, no UPDATE silencioso del histórico. |
| Reajuste/intervalo | Afectar planificación futura por defecto; decidir qué hacer con períodos pendientes anteriores. |
| Recargo | Distinguir importe fijo/porcentual, días de mora y fecha de evaluación; decidir efecto sobre deuda ya vencida. |
| Honorarios | Afectar liquidaciones futuras por defecto; definir si se toma condición del recibo o de la liquidación. |
| Depósito/observación | Guardar sin alterar deuda automáticamente. |
| Titular/garantes | Editables; sincronizar relaciones al confirmar, no al eliminar fila. |
| Inmueble | Editable con verificación de otros contratos y advertencia histórica; sincronizar inmueble anterior y nuevo. |
| Número comercial | Editable si se acuerda; no duplicar, no cambiar la PK. |
| Comprobantes existentes | Mantener importes y datos originales; corregir mediante operaciones explícitas y auditables. |

**Decisiones todavía abiertas:** inclusión del mes final, prorrateo, vencimientos 29–31 en meses cortos, fecha de corte de recargos, tratamiento de pagos parciales/adelantados, saldo, cobro de deuda de contratos cerrados, períodos salteados y reanudación, garantes opcionales, disponibilidad de venta simultánea, política de anulación con liquidación asociada. No imponer esas reglas mediante una migración silenciosa.

## 8. Lista de reparaciones priorizadas

Estado inicial: todas pendientes de implementación/verificación en el repositorio salvo los estilos ya realizados según el código entregado. Fragmentos sugeridos anteriormente no se consideran aplicados sin confirmación.

### P0 – Integridad y contabilidad

- [ ] P0-01 Resolver ID vs número comercial en ABMContratoA; mantener adaptador `editar(int numero)` para llamados legados por número y crear `editarPorId(int id)` para ABMInmuebles; usar PK en DAO y operaciones.
- [ ] P0-02 Crear conexiones transaccionales independientes y DAO con SQL parametrizado; no retornar SQLState como fila válida.
- [ ] P0-03 Reescribir alta/edición: contrato, relaciones e inmueble atómicos; `INSERT RETURNING`, comprobar errores y filas afectadas.
- [ ] P0-04 Eliminar borrado automático de `importealquiler` por cambio de fecha y botón Definir. Reconstrucción solo como operación explícita, respaldada y validada.
- [ ] P0-05 Rehacer reajustes: partir de último importe válido, fecha efectiva correcta, cancelación sin cambios, sin duplicados y límite contractual acordado.
- [ ] P0-06 Revisar `LogicaFactura`: atomicidad de cabecera, ítems, pagos, servicios, saldo, próximo cobro y liquidaciones. No emitir/limpiar si el guardado falla.
- [ ] P0-07 Centralizar anulaciones. Buscar último recibo real por criterio contable definido, no por última fila visible. Controlar estado, liquidación, saldo, período y doble anulación.
- [ ] P0-08 Proteger impresión histórica: usar PDF archivado o instantánea inmutable de partes/inmueble. Definir migración para comprobantes antiguos sin instantánea (no inventar datos).
- [ ] P0-09 Auditar datos reales, respaldar y probar en copia antes de migrar. No ejecutar correcciones masivas automáticas.

### P1 – Libertad de edición y exactitud funcional

- [ ] P1-01 Normalizar estados de combo y persistencia; permitir cualquier transición y edición de cerrados.
- [ ] P1-02 Separar `limpiar()` de `editable()`; reiniciar ID, fechas originales y banderas al abrir/cerrar. No perder datos de tablas al habilitar.
- [ ] P1-03 Cargar titular/adicionales como DTO o Tripla con ID (actualmente algunas filas son String). Eliminar restricción `!editado` de borrado de inquilino solo después de guardar relaciones correctamente.
- [ ] P1-04 Sincronizar garantes/adicionales al guardar, impedir duplicados y cruce garante/inquilino también al crear persona nueva. No DELETE inmediato desde UI.
- [ ] P1-05 Guardar depósito; revisar campos que faltan en UPDATE. No cambiar número al seleccionar inmueble en edición.
- [ ] P1-06 Selector de inmueble contextualizado, incluir propio inmueble y validar conflictos. Evitar sobrescribir importe inicial por seleccionar inmueble al editar sin decisión explícita.
- [ ] P1-07 Definir disponibilidad del inmueble con contrato anterior/nuevo, estado y destino comercial; no confundir estados del contrato y del inmueble.
- [ ] P1-08 Habilitar corrección de próximo cobro; centralizar botones de avanzar/retroceder de PantallaPrincipal con trazabilidad.
- [ ] P1-09 Normalizar períodos mensuales y distinguir pendiente/vencido; evitar cargos fuera del contrato salvo autorización explícita según política.
- [ ] P1-10 Calcular recargos por vencimiento real, fecha de corte y días no negativos; probar meses cortos y bisiestos.
- [ ] P1-11 Revisar importe por período, saldo/bonificación, valores de servicios y honorarios; no usar importe vigente para todos los meses históricos.
- [ ] P1-12 Permitir liquidar recibos pendientes de contratos cerrados y definir cobro de su deuda remanente.
- [ ] P1-13 Corregir búsqueda de ListaContratos (paréntesis AND/OR), parámetros y estados con espacios. Revisar todos los filtros de vigencia.
- [ ] P1-14 Corregir MisComprobantes: convertir índice vista/modelo antes de eliminar; filtrar texto literal con Pattern.quote; monto no editable salvo caso de uso real.
- [ ] P1-15 Validar fechas nulas, importes finitos, límites de spinners y número único; controlar contrato inexistente o número ambiguo. Confirmar si garante obligatorio es regla de negocio.
- [ ] P1-16 Auditar eliminación de contratos/inmuebles (FK, historial, relaciones, comprobantes), impedir pérdida de registros financieros.
- [ ] P1-17 Migrar importes a BigDecimal de extremo a extremo, incluidos Comprobante, ítems, pagos, saldo y reportes; acordar redondeo a 2 decimales.

### P2 – Mantenibilidad, rendimiento y experiencia de uso

- [ ] P2-01 Migrar consultas y mapeo de PantallaPrincipal, ListaContratos, selectores, CuentaCorriente y MisComprobantes a DAO/DTO.
- [ ] P2-02 Revisar conexión cerrada, recuperación de conexión, cierre de lectores/Statement/ResultSet y manejo de fallos; evitar registrar secretos o datos personales innecesarios.
- [ ] P2-03 Evitar SQL por cada tecla sin debounce; mover consultas costosas fuera del EDT mediante SwingWorker y actualizar UI en EDT.
- [ ] P2-04 Usar `setRowCount(0)`/`addRow` o TableModel tipado en lugar de reinstalar modelo en cada fila; conservar sorter y renderers.
- [ ] P2-05 Mejorar selección de filas y eventos: Enter/doble clic, controles de habilitación y prevención de doble envío; revisar MousePressed frente a ActionListener.
- [ ] P2-06 Reemplazar Tripla en lógica de negocio por DTO explícitos; mantener adaptadores temporales en UI.
- [ ] P2-07 Impresión: nombre de archivo después de leer número, sanitización Windows, recursos en classpath, formato monetario, orden determinista de ítems, cierre y propagación de errores.
- [ ] P2-08 Centralizar estilos Swing sin alterar GroupLayout: Segoe UI, filas alternadas, importes a derecha, cabeceras verde oscuro, botones planos del mismo tamaño que sus campos.
- [ ] P2-09 Documentar configuración, dependencias, build y distribución cuando se disponga del árbol y project.properties actualizados.
- [ ] P2-10 Añadir logs útiles, pruebas automáticas y registro de cambios; eliminar código muerto y eventos vacíos solo después de verificar usos.

## 9. Secuencia de implementación

| Etapa | Entregable | Criterio de salida |
|---|---|---|
| 0 | Inventario y diagnóstico BD, respaldo y entorno de prueba | DDL real y casos representativos disponibles. |
| 1 | Infra JDBC + DTO/DAO de contrato, inmueble y personas | Lecturas correctas por PK/número sin cambios en producción. |
| 2 | ContratoAlquilerService + ABM | Alta/edición atómicas, reabrir y corregir datos sin perder historial; relaciones correctas. |
| 3 | ImporteAlquilerDAO/Service | Reajuste cronológico, cancelación segura, monto por período y trazabilidad. |
| 4 | DeudaAlquilerService | Reglas acordadas, próximo cobro, vencimiento y saldo coherentes. |
| 5 | FacturacionService y DAO | Emisión y liquidación atómicas, números/IDs seguros, errores visibles. |
| 6 | AnulacionComprobanteService e impresión | Reversiones correctas y reimpresión histórica estable. |
| 7 | Resto de pantallas | Listados, caja, consultas, estilos y rendimiento. |

Etapas 2–5 requieren revisar conjuntamente las invariantes de deuda. No desplegar una edición que habilite campos financieros nuevos si los consumidores todavía no saben interpretarlos. Para cada etapa: entregar archivos nuevos completos, métodos exactos a reemplazar, imports, SQL de migración separado si corresponde, pruebas y notas de rollback.

## 10. Consultas de diagnóstico (solo lectura)

Ejecutar primero contra una copia o con permisos de lectura. No ejecutar `Create Schema.sql` sobre la base instalada. Si faltan columnas, registrar la diferencia y adaptar las consultas.

```sql
-- Inventario real de tablas y columnas
SELECT table_name, ordinal_position, column_name, data_type,
       numeric_precision, numeric_scale, is_nullable, column_default
FROM information_schema.columns
WHERE table_schema = 'inmobiliaria'
ORDER BY table_name, ordinal_position;

-- Restricciones reales
SELECT t.relname AS tabla, c.conname, pg_get_constraintdef(c.oid)
FROM pg_constraint c JOIN pg_class t ON t.oid = c.conrelid
JOIN pg_namespace n ON n.oid = t.relnamespace
WHERE n.nspname = 'inmobiliaria' ORDER BY 1,2;

-- Índices y triggers
SELECT tablename, indexname, indexdef FROM pg_indexes
WHERE schemaname = 'inmobiliaria' ORDER BY 1,2;
SELECT c.relname AS tabla, t.tgname, pg_get_triggerdef(t.oid),
       pg_get_functiondef(t.tgfoid)
FROM pg_trigger t JOIN pg_class c ON c.oid = t.tgrelid
JOIN pg_namespace n ON n.oid = c.relnamespace
WHERE n.nspname = 'inmobiliaria' AND NOT t.tgisinternal;

-- Diferencias de identidad (indicio, no prueba de corrupción)
SELECT id_contratoalquiler, nro_contratoalquiler, estado_contratoalquiler
FROM inmobiliaria.contratoalquiler
WHERE id_contratoalquiler <> nro_contratoalquiler;
SELECT nro_contratoalquiler, COUNT(*) FROM inmobiliaria.contratoalquiler
GROUP BY 1 HAVING COUNT(*) > 1;

-- Estados y conflictos de ocupación
SELECT estado_contratoalquiler, COUNT(*) FROM inmobiliaria.contratoalquiler GROUP BY 1;
SELECT estado_inmueble, COUNT(*) FROM inmobiliaria.inmueble GROUP BY 1;
SELECT id_inmueble_contratoalquiler, COUNT(*) FROM inmobiliaria.contratoalquiler
WHERE TRIM(estado_contratoalquiler) = 'Vigente' GROUP BY 1 HAVING COUNT(*) > 1;

-- Historial sospechoso
SELECT id_contratoalquiler_importealquiler, fecha_importealquiler, COUNT(*)
FROM inmobiliaria.importealquiler GROUP BY 1,2 HAVING COUNT(*) > 1;
SELECT * FROM inmobiliaria.importealquiler WHERE importe_importealquiler <= 0
OR proximoajuste_importealquiler <= fecha_importealquiler;

-- Fechas a revisar (no son necesariamente errores de negocio)
SELECT id_contratoalquiler, fecha_contratoalquiler, fin_contratoalquiler,
       proximocobro_contratoalquiler, proximoajuste_contratoalquiler
FROM inmobiliaria.contratoalquiler
WHERE proximocobro_contratoalquiler IS NULL
OR EXTRACT(DAY FROM proximocobro_contratoalquiler) <> 1
OR fin_contratoalquiler < fecha_contratoalquiler;

-- Total de ítems vs total de comprobante
SELECT c.id_comprobantealquiler, c.total_comprobantealquiler,
       COALESCE(SUM(i.monto_item),0) AS total_items
FROM inmobiliaria.comprobantealquiler c
LEFT JOIN inmobiliaria.item i ON i.id_comprobantealquiler_item = c.id_comprobantealquiler
GROUP BY c.id_comprobantealquiler, c.total_comprobantealquiler
HAVING ABS(c.total_comprobantealquiler - COALESCE(SUM(i.monto_item),0)) > 0.01;

-- Recibos vinculados a liquidaciones no aprobadas o inexistentes
SELECT r.id_comprobantealquiler, r.id_comprobante_liquidacion
FROM inmobiliaria.comprobantealquiler r
LEFT JOIN inmobiliaria.comprobantealquiler l ON l.id_comprobantealquiler = r.id_comprobante_liquidacion
WHERE r.id_comprobante_liquidacion <> 0
AND (l.id_comprobantealquiler IS NULL OR l.estado_comprobantealquiler IS DISTINCT FROM 'Aprobado');
```

Preferible obtener además `pg_dump --schema-only --schema=inmobiliaria` con un cliente compatible, sin datos ni contraseñas en el documento. Verificar funciones/vistas y triggers antes de diseñar migraciones numeradas.

## 11. Pruebas de aceptación

| Caso | Resultado esperado |
|---|---|
| ID interno distinto de número | Solo se modifica el contrato seleccionado. |
| Vigente → Rescindido → Vigente | Se conserva historial, saldo, comprobantes y próximo cobro. |
| Finalizado → Vigente | Reapertura controlada sin duplicar períodos, con verificación de ocupación. |
| Cambiar fechas con recibos existentes | Advertencia y ninguna eliminación implícita. |
| Cambiar depósito o observación con apóstrofe | Persistencia correcta sin tocar deuda. |
| Quitar garante y cancelar ventana | BD intacta. |
| Cambiar titular o inmueble | Impacto informado, identidad histórica de recibos preservada según mecanismo definido. |
| Crear contrato y provocar fallo en relación | Rollback integral, sin éxito falso. |
| Dos altas simultáneas | IDs correctos, sin número duplicado ni ocupación incompatible. |
| Cancelar segundo reajuste de una serie | Ningún cambio parcial. |
| Reajustes sucesivos | Fechas efectivas únicas, cálculo desde importe anterior correcto. |
| Vencimiento 31 en febrero y año bisiesto | Fecha ajustada según política acordada. |
| Pago adelantado, parcial, saldo positivo | Resultado según regla documentada y reconciliación. |
| Anulación de recibo liquidado | No deja asociación inconsistente; flujo de reversión explícito. |
| Anular desde lista filtrada/desordenada | Se afecta el comprobante correcto; doble anulación rechazada. |
| Fallo de impresión después del commit | Comprobante sigue emitido, reimpresión posible, sin emisión duplicada. |
| Reimprimir recibo tras editar titular | Mismos datos históricos, no datos actuales. |
| Importe grande y centavos | Sin notación científica ni pérdida de centavos en cálculos. |

Agregar pruebas unitarias de cálculo independientes de Swing, pruebas de integración PostgreSQL contra copia/fixture y pruebas manuales del formulario. Comparar antes/después los totales, saldo, próximo cobro, historial y comprobantes.

## 12. Fuentes revisadas y pendientes

### Fuentes entregadas

- `PantallaPrincipal` (texto 170521), `ABMContratoA` (182914), `ListaContratos` (184445), `ElegirAlquiler` (184543), `Facturacion` (184624, versión más reciente disponible), `Create Schema.sql` (184701).
- `ImpresionComprobante` (185811), `CuentaCorriente` (185823), `ABMInmuebles` (185850), `MisComprobantes` (185905).
- Código pegado directamente: `Conexion`, `SqlMetodo`, `FechaProximoCobro`, `SeleccionarTipoReajuste`, `ElegirInmueble`, `LogicaFactura`, `Comprobante`, `Tripla`, `Inmueble`.

### Material prioritario que falta

1. DDL real o resultados de diagnóstico de la sección 10, incluyendo triggers, funciones y restricciones.
2. Árbol actualizado del repositorio y `nbproject/project.properties` para inventario completo, versión Java y dependencias.
3. `Datos/Procedimientos.java`, `Datos/Instancias.java`, `PresentacionServicios.java`, `Anulados.java`, reportes y ABM de venta, conforme avancemos por módulo.
4. Casos reales anonimizados: contrato con varios reajustes, uno cerrado con deuda, uno con saldo, uno con recibos liquidados y otro cuyo ID difiere del número.

## 13. Convenciones para el trabajo futuro

- No cambiar `initComponents()` generado ni eliminar archivos `.form` por comodidad.
- No confundir número visible con PK; nombres claros `idContrato`, `numeroContrato`, `idInmueble`.
- No introducir SQL concatenado nuevo; parametrizar incluso búsquedas y fechas.
- No usar float para nuevos cálculos monetarios; no convertir valores a String para operar.
- No actualizar historial desde una consulta/listado sin una acción confirmada.
- No considerar una sugerencia previa como modificación aplicada al proyecto.
- Antes de cambios de esquema, generar migración versionada y respaldo verificable. Nunca reinstalar el esquema sobre producción.
- No crear una API, microservicios ni cambiar framework sin requerimiento específico. La separación DAO/DTO/Service se aplica en el escritorio actual.
- Mantener este README actualizado con decisiones confirmadas, tareas completadas y cambios de reglas de negocio.

## 14. Registro de decisiones

| Fecha | Decisión | Estado |
|---|---|---|
| 30/11/2026 | Libertad de edición de contratos y reapertura | Requerimiento confirmado por usuario |
| 30/11/2026 | Introducir DAO y DTO progresivamente | Requerimiento confirmado por usuario |
| 30/11/2026 | No confiar en Create Schema como DDL instalado | Advertencia confirmada por usuario |
| 30/11/2026 | Capa Service y transacciones por caso de uso | Propuesta arquitectónica |
| 30/11/2026 | Preservar historial y advertir impacto contable | Principio de diseño; reglas detalladas pendientes |

**Próximo paso:** contrastar DDL real y versión Java, iniciar infraestructura JDBC y `ContratoAlquilerDAO`/DTO de lectura; luego migrar el guardado del contrato con pruebas antes de habilitar edición completa en producción.


## 15. Ampliación del diagnóstico: persistencia y objetos legados

Fuentes: código completo pegado por el usuario de `LogicaFactura`, `Objetos.Comprobante`, `Objetos.Inmueble` y `Objetos.Tripla`.

### 15.1 Persistencia de comprobantes

- Recibo de alquiler: cabecera → pagos → ítems → servicios → próximo cobro. Cada operación usa `runQuery` sin transacción común. El identificador se obtiene con `obtenerUltimo`, no con `RETURNING`.
- Total negativo: `guardarComprobanteAlquiler` reemplaza el saldo por el valor absoluto del total; posteriormente cada ítem cuya descripción es exactamente `Bonificacion saldo anterior` suma su importe al saldo. El orden puede producir efectos inesperados si ambas reglas coinciden. No cambiar esta fórmula sin reconciliar casos reales.
- Próximo cobro: avance incondicional de un mes; si supera fin de contrato se marca contrato e inmueble `Finalizado`. No se comprueba otro contrato vigente ni el éxito de los inserts.
- Recibo simple: cabecera en `comprobante` y pagos en `pago`; mismo riesgo de ID y errores ocultos.
- Liquidación: cabecera en `comprobantealquiler`, asociación del recibo mediante `id_comprobante_liquidacion`, pagos e ítems. `idCompAlquiler` no se utiliza. El guardado de ítems comparte la lógica de bonificación con alquileres; verificar si corresponde aplicar saldo en liquidaciones.
- Listas vacías generan INSERT incompleto en ítems/servicios; listas nulas pueden causar excepciones. No existe validación integral de total/pagos en esta clase.

### 15.2 Contratos de datos legados

| Objeto | Representación actual | Destino |
|---|---|---|
| Comprobante | ID, número, Date, float total, Integer cliente, String tipo/observación, listas Tripla | DTO específicos para recibo simple, alquiler y liquidación |
| Tripla de ítem | fecha, descripción, importe | ItemComprobanteDTO |
| Tripla de pago | tipo, importe, tercer valor no usado por persistencia | PagoDTO |
| Tripla de servicio | estado, ID servicio, tercer valor no usado por persistencia | ServicioComprobanteDTO |
| Tripla de inmueble | ID, dirección, tipo | InmuebleResumenDTO |
| Tripla de persona | ID, valor auxiliar, nombre | PersonaResumenDTO |

`clienteComprobante` es ID de persona en recibos simples e ID de contrato en alquiler/liquidación. No reutilizar ese nombre ambiguo en nuevos DTO. Las listas no se inicializan por defecto.

`Tripla.equals` realiza cast antes de comprobar tipo y puede fallar con ID nulo; IDs String e Integer no son equivalentes. `toString` hace cast directo a String; `restarSegundo` presupone Integer. Mantener compatibilidad legacy hasta migrar consumidores, sin cambiar globalmente la igualdad.

### 15.3 Inmuebles

`Objetos.Inmueble` combina estado, datos y persistencia. `insertarInmueble` compara máximo anterior y posterior, `actualizarDB` concatena SQL, `acomodarTipos` elimina filas de subtipos ausentes sin transacción común. `setObservacion` concatena en vez de reemplazar (y puede anteponer null si no se inicializa). `estadoActual` puede ser null en objetos creados por constructor vacío. La modalidad comercial y la disponibilidad están mezcladas en `estado_inmueble`: conservar reglas existentes hasta definir modelo explícito y verificar estados reales.

### 15.4 Backlog adicional

- [ ] P0-11 Emisión atómica con ID retornado, bloqueo del contrato y validación del período esperado; no avanzar próximo cobro dos veces.
- [ ] P0-12 Reconciliar saldo negativo, bonificaciones y anulaciones; definir signos e impacto por tipo de comprobante.
- [ ] P0-13 Validar liquidación bajo bloqueo: recibo aprobado, mismo contrato y no liquidado; rollback de asociación si falla cualquier detalle.
- [ ] P1-16 Separar ID de persona de ID de contrato en DTOs de facturación; validar listas, importes y sumas.
- [ ] P1-17 Migrar persistencia de inmueble y subtipos a una transacción; recuperar ID por RETURNING.
- [ ] P2-10 Sustituir Tripla gradualmente, incluyendo adaptadores y pruebas de IDs nulos y tipos mixtos.
- [ ] P1-18 Probar recibo con total negativo y bonificación simultánea, listas vacías, fallo intermedio, doble emisión y liquidación concurrente.

### 15.5 Decisión de organización pendiente

Se propusieron dos variantes de paquetes: módulos con subpaquetes DAO/DTO/Service (sección 6) y una raíz nueva `inmobiliaria` con dominios `infraestructura`, `contrato`, `reajuste`, `inmueble`, `persona`, `facturacion`, `servicio`, `contabilidad`, `ui`. Se recomienda la segunda para aislar código nuevo del legado, pero todavía no fue confirmada ni implementada. En ambas se mantiene Swing y no se crea una API.

Estado: diagnóstico ampliado; ningún cambio de código ni de base ejecutado. Pendientes DDL real, versión Java/driver, pruebas y reglas contables de casos excepcionales.
