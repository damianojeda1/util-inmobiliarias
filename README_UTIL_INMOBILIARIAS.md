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

## 16. Implementación progresiva iniciada

### 16.1 Inventario y línea base confirmados

Revisión del repositorio local del 30/11/2026:

- Proyecto Ant de NetBeans, `javac.source=1.8` y `javac.target=1.8`.
- 66 clases Java legacy y 45 formularios `.form` antes de esta etapa.
- Driver incluido `postgresql-9.4-1201.jdbc4.jar`; debe actualizarse en una etapa separada y con pruebas de compatibilidad.
- 46 clases acceden directa o indirectamente a `SqlMetodo`, `Conexion`, `Statement` o `PreparedStatement`; se contaron aproximadamente 210 puntos de acceso SQL. La migración debe ser incremental.
- El árbol real también contiene ABM de personas/usuarios, búsquedas por subtipo, configuración, caja, reportes y scripts de inicialización que no estaban completos en el inventario inicial.
- `test/` no contenía pruebas. Se agregó una primera prueba aislada, sin conexión a base.
- La compilación confiable requiere ejecutar Ant con el JDK 8 instalado. Con el JDK 21 usado inicialmente por NetBeans 19 apareció un error interno al cerrar `edisoncorSX.jar`; no es un error del código fuente.

Comando de compilación verificado en este equipo:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk1.8.0_202'
& 'C:\Program Files\NetBeans-19\netbeans\extide\ant\bin\ant.bat' clean compile
```

No se abrió ninguna conexión ni se ejecutó modificación alguna sobre bases de datos durante esta etapa. `Create_Schema.sql` se usó únicamente para contrastar nombres que ya utiliza el código legacy; sigue sin considerarse el DDL real instalado.

### 16.2 Plan de implementación por etapas

| Etapa | Alcance | Criterio para continuar |
|---|---|---|
| 0. Línea base | Inventario, compilación reproducible, mapa de SQL y riesgos | Compilación limpia y cambios preexistentes identificados |
| 1. Infraestructura y alta de alquiler | Proveedor de conexión compatible, transacciones, DTO, DAO y Service; alta atómica | Pruebas unitarias, compilación y prueba de integración en una copia de PostgreSQL |
| 2. Lectura e identidad de contrato | Consultar por PK y por número con métodos distintos; migrar carga del formulario/listados | Caso con `id != nro` probado y formularios `.form` intactos |
| 3. Edición segura | Actualización parametrizada, relaciones reconciliadas en transacción, análisis de impacto | Casos vigente/rescindido/finalizado y cancelación sin cambios parciales |
| 4. Reajustes | Service de cálculo con `BigDecimal`/`LocalDate`, propuesta previa y confirmación atómica | Fechas únicas, cancelación total y casos sucesivos aprobados |
| 5. Facturación y deuda | Emisión atómica, período esperado, saldo, recibos y liquidaciones | Reconciliación contable y concurrencia probadas con datos anonimizados |
| 6. Anulaciones e histórico | Reversión trazable y datos inmutables para reimpresión | Totales antes/después conciliados; ningún borrado histórico |
| 7. Resto de módulos | Inmuebles, personas, caja, reportes y búsquedas | Migración por caso de uso con compilación y pruebas en cada incremento |

No se avanzará a las etapas contables 4–6 sin DDL real, copia de prueba y reglas confirmadas para saldo, pagos parciales, reaperturas y documentos ya liquidados.

### 16.3 Etapa 1 implementada: núcleo de persistencia y alta

Se adoptó la raíz nueva `inmobiliaria` para aislar el código moderno del legacy:

```text
src/inmobiliaria/
├── infraestructura/jdbc/
│   ├── ConnectionProvider.java
│   ├── LegacyConnectionProvider.java
│   ├── JdbcTransactionManager.java
│   └── TransactionalWork.java
└── contrato/
    ├── dto/ContratoAlquilerGuardarDTO.java
    ├── dao/ContratoAlquilerDAO.java
    ├── dao/JdbcContratoAlquilerDAO.java
    └── service/
        ├── ContratoAlquilerService.java
        └── ContratoAlquilerException.java
```

Cambios aplicados:

- `ContratoAlquilerGuardarDTO` usa `BigDecimal` para importes y `LocalDate` para fechas; sus listas son copias inmutables.
- `JdbcContratoAlquilerDAO` usa `PreparedStatement` para todos los valores y `INSERT ... RETURNING id_contratoalquiler`; ya no obtiene el ID mediante `MAX`.
- El alta del contrato, estado del inmueble, garantes, inquilinos adicionales e importe histórico inicial se ejecutan en una sola transacción. Cualquier error provoca rollback y no se muestra éxito.
- Se serializa brevemente la asignación/validación del número durante el alta porque el DDL de referencia no demuestra una restricción única para `nro_contratoalquiler`. Esto no sustituye la verificación del esquema real.
- `ABMContratoA` construye el DTO y delega únicamente el camino de alta al Service. No se tocó `initComponents()` ni `ABMContratoA.form`.
- La edición legacy aún no se migró: sigue teniendo el riesgo conocido de confundir número comercial con PK y de escribir relaciones fuera de una transacción. No debe considerarse resuelta.
- El cálculo interactivo de reajustes posterior al alta sigue temporalmente en el flujo legacy. El registro inicial ya queda incluido en la transacción; la generación de reajustes vencidos será migrada en la etapa 4, después de acordar su comportamiento al cancelar.

### 16.4 Pruebas ejecutadas

`ContratoAlquilerServiceTest` cubre, sin usar una base:

- orden completo de alta y commit;
- rollback ante un fallo simulado al insertar el historial inicial;
- rechazo de importes negativos antes de abrir una transacción;
- copia defensiva e inmutabilidad de las listas del DTO.

Resultados:

```text
clean compile: BUILD SUCCESSFUL (75 clases Java)
compile-test: BUILD SUCCESSFUL
ContratoAlquilerServiceTest: OK
```

Pendiente antes de habilitar esta ruta en un entorno real: prueba de integración contra una copia anonimizada de PostgreSQL y contraste de columnas/restricciones mediante el diagnóstico de la sección 10. No se ejecutarán estas pruebas contra producción.

### 16.5 Diagnóstico del esquema instalado y separación de identidad

Se ejecutó `DiagnosticoEsquemaSoloLectura` contra la instancia configurada en `ip.txt`. El diagnóstico fuerza conexión JDBC de solo lectura y `SET TRANSACTION READ ONLY`; finaliza con rollback. La contraseña no se guardó en código, configuración ni documentación.

Resultados estructurales:

- PostgreSQL 9.5.25, versión fuera de soporte y que debe considerarse un riesgo operativo; su actualización queda fuera de esta etapa.
- 103 contratos de alquiler: 77 vigentes, 13 rescindidos y 13 finalizados.
- 202 filas en `importealquiler` y 2.738 comprobantes de alquiler. Por volumen e historia, la instancia se trata como producción y no se hicieron pruebas de escritura.
- No hay triggers de usuario en el esquema `inmobiliaria`.
- `nro_contratoalquiler` no tiene restricción ni índice único. Actualmente no existen números duplicados, pero la aplicación debe validar concurrencia y una futura migración deberá agregar la restricción solo después de auditar todas las instalaciones.
- En los 103 contratos actuales, `id_contratoalquiler = nro_contratoalquiler`. Esto explica por qué la confusión legacy permaneció oculta, pero no vuelve equivalentes ambos campos.
- `saldo_contratoalquiler` es `double precision` en la instalación, mientras el resto de los principales importes es `numeric`. No se modificó el tipo.
- La estructura efectiva de contratos, garantes, adicionales e importes es compatible con el DAO de alta implementado. Esto no autoriza todavía escrituras sin una copia de prueba.

Se agregó `ContratoAlquilerIdentidadDTO` y consultas DAO parametrizadas distintas para PK y número comercial. Los puntos de entrada ahora son explícitos:

- `ListaContratos` abre mediante `editarPorNumero(...)` porque muestra el número comercial.
- `ABMInmuebles` abre mediante `editarPorId(...)` porque `tieneContrato()` devuelve la PK.
- `editar(int)` se conserva como adaptador legacy y mantiene su significado histórico de número comercial.
- Una vez resuelta la identidad, `ABMContratoA` conserva la PK interna y sus actualizaciones/relaciones usan `id_contratoalquiler`. El número visible se mantiene separado.

La prueba unitaria incluye un caso artificial `id=77`, `nro=900`, inexistente hoy en los datos reales, para impedir que la igualdad accidental vuelva a introducir el defecto. Compilación verificada: 76 clases de producción, dos clases de prueba y `ContratoAlquilerServiceTest: OK`.

### 16.6 Copia local y pruebas de integración de escritura

Con autorización del usuario se creó `inmobiliaria_pruebas` en el mismo servidor local mediante `pg_dump`/`pg_restore` 9.5. La base histórica `inmobiliaria` se usó como origen de un dump consistente y no recibió escrituras. No se guardaron credenciales en el repositorio.

`ContratoAlquilerIntegrationTest` incorpora una defensa obligatoria: rechaza ejecutarse si `current_database()` no termina en `_pruebas`. La prueba:

1. selecciona un inmueble sin contrato vigente y tres personas existentes;
2. conserva el estado original del inmueble;
3. crea un contrato artificial mediante el Service real;
4. verifica cabecera, garante, inquilino adicional e importe inicial;
5. elimina exclusivamente los datos artificiales y restaura el inmueble;
6. repite el alta con una FK inválida en el último detalle;
7. verifica que el rollback haya eliminado la cabecera y relaciones y restaurado implícitamente el estado del inmueble.

Resultado:

```text
ContratoAlquilerIntegrationTest: OK
base histórica: 103 contratos, 0 contratos artificiales
base de prueba: 103 contratos, 0 contratos artificiales después de la limpieza
```

La base `inmobiliaria_pruebas` queda disponible para las próximas etapas. Debe recrearse desde un nuevo dump antes de pruebas que cambien reglas contables o necesiten una línea base exacta.

### 16.7 Edición transaccional conservadora

La edición de contratos de alquiler fue migrada a `ContratoAlquilerService.actualizar` y `JdbcContratoAlquilerDAO`.

Cambios de seguridad:

- La fila del contrato se bloquea con `SELECT ... FOR UPDATE` durante el caso de uso.
- Todos los valores de la actualización usan `PreparedStatement` y los importes continúan como `BigDecimal`.
- La cabecera, garantes y estado del inmueble se actualizan dentro de una única transacción.
- Los garantes se reemplazan como conjunto al guardar. Quitar una fila en Swing ya no ejecuta un `DELETE` inmediato; cancelar o cerrar la ventana deja la BD intacta.
- Se persiste el depósito, que el `UPDATE` legacy omitía.
- La actualización usa siempre `id_contratoalquiler`, no el número comercial.
- Al reabrir como Vigente se rechaza la operación si el inmueble tiene otro contrato vigente.
- Para conservar compatibilidad, un contrato Vigente deja el inmueble en `Vigente`; un contrato Rescindido o Finalizado lo deja en `Alquiler`. La separación completa entre modalidad comercial y ocupación sigue pendiente.
- No se actualiza automáticamente `montoactual`, `proximocobro` ni el historial al cambiar parámetros futuros de reajuste.

Protección histórica:

- Se incorporaron `ContratoAlquilerActualizarDTO`, `ContratoAlquilerPersistidoDTO` e `ImpactoEdicionContratoDTO`.
- Antes de guardar se cuentan filas de `importealquiler` y `comprobantealquiler`.
- Si existe historia contable, cambiar la fecha inicial o el monto inicial se rechaza con rollback.
- Se eliminó el comportamiento que borraba todo `importealquiler` cuando cambiaba la fecha inicial.
- El botón legacy **Definir** quedó deshabilitado durante edición porque todavía borra/regenera historial y será sustituido por el Service de reajustes en una etapa propia.
- Titular, inquilinos adicionales e inmueble permanecen bloqueados durante esta etapa; cambiarlos requiere preservar la identidad histórica de comprobantes y analizar conflictos de ocupación.

El formulario `.form` no fue modificado. La habilitación de controles se realiza fuera de `initComponents()` mediante `editableEdicion()`.

Pruebas agregadas:

- orden y commit de la actualización transaccional;
- rollback y ausencia de `UPDATE` ante cambio de fecha con historia;
- edición real de observación, condiciones y garantes en `inmobiliaria_pruebas`;
- conservación de la fila histórica de importe;
- rechazo real de cambio de fecha inicial y verificación de la fecha original;
- limpieza del contrato artificial y restauración del inmueble.

Resultado: `ContratoAlquilerServiceTest: OK`, `ContratoAlquilerIntegrationTest: OK` y compilación limpia de 79 clases de producción.

### 16.8 Etapa 4: reajustes de alquiler transaccionales

Se sustituyó el cuerpo legacy de `ABMContratoA.ajustarImporteAlquiler` por una capa separada en `inmobiliaria.reajuste`:

- DTO inmutables para estado, propuesta y reajuste confirmado, con `BigDecimal` y `LocalDate`.
- `JdbcReajusteAlquilerDAO`, cuyas lecturas e inserciones usan `PreparedStatement`.
- `ReajusteAlquilerService`, que separa el cálculo sin escritura de la aplicación transaccional.
- bloqueo de la cabecera con `SELECT ... FOR UPDATE` y nueva validación de las fechas antes de escribir, para detectar cambios concurrentes mientras el usuario confirma.

El cálculo parte de la última fila histórica, usa su `proximoajuste` como fecha efectiva siguiente y limita la serie por la menor fecha entre próximo cobro y fin del contrato. Cada sugerencia aplica el porcentaje con escala de dos decimales y `RoundingMode.HALF_UP`. Se fijó además un límite defensivo de 600 reajustes por operación para impedir ciclos anómalos ante datos corruptos.

Comportamiento de interfaz:

- Los diálogos se muestran antes de abrir la transacción de escritura.
- Si el usuario cierra o cancela cualquiera, no se inserta ninguna fila. Facturación tampoco continúa con un importe desactualizado.
- Un importe modificado por el usuario se usa como base de la sugerencia siguiente.
- Solo después de confirmar la serie completa se insertan todas las filas y se actualizan `montoactual_contratoalquiler` y `proximoajuste_contratoalquiler` en un único commit.
- La fecha guardada es la fecha efectiva de cada reajuste; se corrigió el defecto legacy que repetía la fecha inicial del contrato.
- No se actualizan ni eliminan filas históricas. El controlador antiguo del botón **Definir** ya no ejecuta `DELETE`; delega al mismo Service.
- Para compatibilidad con contratos antiguos sin ninguna fila de importe, el Service puede agregar el importe inicial faltante, pero nunca reconstruye automáticamente una historia existente.

La auditoría de solo lectura de la base histórica encontró datos preexistentes que no se corrigieron automáticamente:

- 62 grupos contrato/fecha duplicados, consistentes con el defecto legacy de repetir la fecha inicial;
- 22 filas con importe no positivo; 10 contratos tienen esa condición en su última fila y 8 de ellos están Vigentes;
- ninguna fila con `proximoajuste <= fecha` y ningún contrato sin historial;
- 62 cabeceras no coinciden con el último importe/próxima fecha histórica; 49 corresponden a contratos Vigentes.

Los contratos cuyo último importe no sea positivo se rechazan de forma explícita en vez de generar nuevos importes desde una base inválida. La conciliación de esas anomalías requiere una operación contable separada, respaldada y aprobada; esta etapa no modificó la base histórica.

Pruebas ejecutadas:

- `ReajusteAlquilerServiceTest`: fechas efectivas, redondeo decimal, commit de serie, rollback total ante fallo intermedio y alta del historial inicial faltante.
- `ContratoAlquilerIntegrationTest` en `inmobiliaria_pruebas`: alta artificial, dos reajustes confirmados, tres filas históricas preservadas, monto actual y fecha efectiva final verificados, más limpieza posterior.
- `ContratoAlquilerServiceTest`: regresión de alta y edición.

Resultado: compilación con JDK 8 de 86 clases de producción y 4 clases de prueba; pruebas unitarias e integración JDBC en la base terminada en `_pruebas`: **OK**. No se modificó ningún archivo `.form` y no se ejecutó ninguna escritura sobre `inmobiliaria`.

### 16.9 Etapa 5.1: emisión atómica de recibos de alquiler

Se auditó primero el flujo completo de `LogicaFactura.guardarFactura`. El camino legacy ejecutaba por separado la cabecera, pagos, ítems, servicios y tres actualizaciones de contrato/inmueble; obtenía la identidad con `MAX(id_comprobantealquiler)` y avanzaba el período aunque una operación anterior pudiera haber fallado.

La primera migración de Facturación se limitó deliberadamente a **Recibo de Alquiler**. `Liquidacion`, `Recibo X` y anulaciones conservan temporalmente su implementación anterior hasta analizar sus relaciones y efectos por separado.

Nueva estructura `inmobiliaria.facturacion`:

- DTO inmutables `ReciboAlquilerDTO`, `ItemComprobanteDTO`, `PagoComprobanteDTO` y `ServicioComprobanteDTO`.
- `ReciboAlquilerDAO` y `JdbcReciboAlquilerDAO` con `PreparedStatement` e `INSERT ... RETURNING id_comprobantealquiler`.
- `ReciboAlquilerService`, que valida y escribe el comprobante completo dentro de una única transacción.
- `Facturacion` construye los DTO directamente desde el formulario usando `BigDecimal` y `LocalDate`; el objeto legacy `Comprobante` solo recibe el ID final para mantener compatible la impresión existente.

Reglas preservadas:

- `Bonificacion saldo anterior` sigue ajustando `saldo_contratoalquiler` por el monto del ítem.
- Un comprobante total negativo conserva la regla legacy de establecer el saldo por su valor absoluto y puede emitirse sin pagos.
- Después de emitir se avanza exactamente un mes `proximocobro_contratoalquiler`.
- Si el nuevo período supera el fin, se conservan los estados legacy `Finalizado` para contrato e inmueble.
- Se siguen creando los tres estados de servicios MUNICIPAL, EMOS y EXPENSAS por recibo.

Seguridad agregada:

- La tabla de comprobantes se bloquea brevemente durante la asignación/validación del número y se conserva además la restricción única real `(tipo, nro)`.
- La fila del contrato se bloquea con `FOR UPDATE` antes de escribir.
- Cabecera, ítems, pagos, servicios, saldo, período y estados confirman juntos o hacen rollback juntos.
- Antes de abrir la transacción se exige que la suma de ítems coincida con el total y que la suma de pagos coincida con el total positivo.
- Se rechazan pagos/servicios repetidos, importes de pago no positivos, estados de servicio inválidos y textos que exceden las columnas instaladas.
- Ante conflicto de numeración la interfaz recalcula el próximo número y no imprime ni limpia el formulario como si hubiera tenido éxito.

Auditoría de solo lectura de `inmobiliaria`:

- 1.262 recibos de alquiler Aprobados y 102 Anulados.
- 1.223 liquidaciones Aprobadas y 151 Anuladas.
- Los 1.262 recibos aprobados con total positivo concilian su suma de pagos con el total.
- Cuatro comprobantes históricos no concilian total contra suma de ítems; no se modificaron.
- Existe un comprobante histórico sin ítems; no se modificó.
- Todos los recibos de alquiler tienen tres filas de servicios.
- Los 103 contratos tienen actualmente saldo cero.
- El esquema instalado confirma PK, FK con cascada para detalles, unicidad de pagos por comprobante/fecha/tipo y unicidad de comprobante por tipo/número.

Pruebas:

- `ReciboAlquilerServiceTest`: orden completo y commit, rollback ante fallo en un servicio, rechazo previo de ítems desbalanceados y rechazo previo de pagos que no cubren el total.
- `ContratoAlquilerIntegrationTest`: emisión real en `inmobiliaria_pruebas`, verificación de cabecera, dos ítems, pago, tres servicios y avance mensual; luego provoca una FK inválida en el último servicio y comprueba ausencia de cabecera y conservación del período.
- La limpieza elimina únicamente el comprobante y contrato artificiales y restaura el inmueble utilizado.

Resultado: 94 clases de producción y 5 clases de prueba. Compilación JDK 8, pruebas unitarias e integración: **OK**. Ningún `.form` fue modificado y la base original solo se consultó con `BEGIN READ ONLY`/`ROLLBACK`.

### 16.10 Etapa 5.2: liquidaciones asociadas de forma atómica

La emisión de `Liquidacion` se migró a `LiquidacionDTO`, `LiquidacionDAO`, `JdbcLiquidacionDAO` y `LiquidacionService`. La interfaz construye ítems y pagos con `BigDecimal` y fechas `LocalDate`; la impresión legacy continúa recibiendo únicamente el ID persistido.

La nueva transacción:

1. serializa la validación del número de liquidación y conserva la restricción única `(tipo, nro)`;
2. bloquea con `FOR UPDATE` el recibo de alquiler que actúa como origen;
3. exige que esté Aprobado, pertenezca al mismo contrato y tenga `id_comprobante_liquidacion=0`;
4. inserta la cabecera mediante `INSERT ... RETURNING`;
5. asocia el recibo de origen con una actualización condicionada;
6. inserta todos los ítems y pagos;
7. confirma todo junto o revierte cabecera, asociación y detalles.

Se valida antes de abrir la transacción que el total monetario, redondeado a dos decimales como las columnas `numeric(20,2)`, coincida con la suma de ítems y con los pagos positivos. También se controlan textos, pagos repetidos e importes inválidos. Los cálculos de comisión existentes en el formulario no fueron reinterpretados; esta etapa solo protege su persistencia.

Auditoría de solo lectura previa:

- 1.241 recibos históricos están asociados a una liquidación existente.
- No hay asociaciones hacia otro tipo de comprobante, contratos distintos ni liquidaciones con múltiples recibos de origen.
- Hay 12 recibos Aprobados vinculados a liquidaciones Anuladas.
- Hay 133 liquidaciones sin un recibo que actualmente las referencie, principalmente por el flujo histórico de anulación/desasociación.
- Estas inconsistencias históricas no se corrigieron automáticamente; serán entrada obligatoria para la etapa de anulaciones trazables.

Pruebas agregadas:

- `LiquidacionServiceTest`: orden de escritura y commit, origen no disponible sin cabecera, rollback de asociación/cabecera ante fallo de detalle y validación previa de totales.
- Integración en `inmobiliaria_pruebas`: emisión y asociación reales, verificación de dos ítems y un pago, segundo intento rechazado sin liquidación huérfana y limpieza posterior.

Resultado: 98 clases de producción y 6 clases de prueba. Emisión de Recibo de Alquiler y Liquidación ya no utiliza el camino `LogicaFactura` desde la interfaz; los métodos legacy se mantienen temporalmente para compatibilidad binaria. `Recibo X` y anulaciones continúan pendientes. Ningún `.form` ni dato de la base original fue modificado.

### 16.11 Etapa 5.3: emisión atómica de Recibo X

La tercera ruta de emisión de `Facturacion` fue migrada a `ReciboGeneralDTO`, `ReciboGeneralDAO`, `JdbcReciboGeneralDAO` y `ReciboGeneralService`.

Cambios:

- Cabecera y todos los pagos se insertan en una única transacción.
- La identidad se obtiene mediante `INSERT ... RETURNING id_comprobante`.
- La asignación del número se serializa brevemente y continúa protegida por la unicidad real `(tipo_comprobante,nro_comprobante)`.
- Importes y pagos usan `BigDecimal`; la fecha usa `LocalDate`.
- La suma de pagos debe coincidir con el total monetario positivo a dos decimales.
- Se rechazan concepto vacío, textos fuera de longitud, pagos repetidos y montos no positivos.
- La interfaz recalcula la numeración si la emisión falla y solo imprime después del commit.
- Cuando no se informa un cliente se conserva la convención legacy `id_cliente_comprobante=1`. Si se escribe un nombre, continúa siendo obligatoria la identificación inequívoca de la persona.

Auditoría de solo lectura:

- 632 Recibos X Aprobados y 6 Anulados.
- Todos los aprobados concilian total contra suma de pagos.
- No existen Recibos X sin pagos ni con importe no positivo.
- Tres comprobantes históricos usan la persona ID 1 como cliente genérico.
- El esquema instalado confirma PK, FK de cliente/vendedor, cascada de pagos, unicidad de número por tipo y unicidad de pago por comprobante/fecha/tipo.

Pruebas:

- `ReciboGeneralServiceTest`: commit de cabecera y dos pagos, rollback ante fallo de pago y rechazo previo de pagos desbalanceados.
- Integración en `inmobiliaria_pruebas`: inserción real de cabecera y dos pagos, fallo deliberado de FK de cliente con rollback y eliminación posterior del comprobante artificial.

Resultado: 102 clases de producción y 7 clases de prueba. Las tres rutas de emisión visibles (`Recibo de Alquiler`, `Liquidacion` y `Recibo X`) ya delegan a servicios transaccionales. `LogicaFactura` se conserva por compatibilidad, pero `Facturacion` ya no lo utiliza para emitir. La próxima etapa contable es la anulación trazable, que requiere considerar las 12 asociaciones históricas inconsistentes antes de cambiar comportamiento.

### 16.12 Etapa 6.1: anulaciones atómicas y no destructivas

Se auditaron los dos puntos de entrada existentes: `CuentaCorriente` y `MisComprobantes`. Ambos ejecutaban actualizaciones SQL concatenadas directamente desde Swing. En Recibo de Alquiler, el cambio de estado y el retroceso del próximo cobro eran operaciones independientes; en Liquidación también eran independientes la anulación y la desvinculación del recibo de origen.

Se incorporaron `AnulacionComprobanteDAO`, `JdbcAnulacionComprobanteDAO` y `AnulacionComprobanteService`. Las pantallas conservan sus formularios y confirmaciones, pero ahora delegan las escrituras al Service. Todas las consultas y actualizaciones nuevas usan `PreparedStatement`.

Reglas aplicadas:

- Ningún comprobante ni detalle contable se elimina; la anulación conserva la cabecera histórica y cambia su estado a `Anulado`.
- Cada comprobante se bloquea con `SELECT ... FOR UPDATE` y debe seguir Aprobado al comenzar la operación.
- Un Recibo de Alquiler solo puede anularse si es el último recibo aprobado del contrato y no conserva vínculo con una liquidación. En el mismo commit se anula y se retrocede un mes el próximo cobro usando la PK real del contrato.
- Una Liquidación se anula y su único recibo de origen se desvincula en la misma transacción. Si aparecen múltiples recibos vinculados, la operación se rechaza para no resolver automáticamente una ambigüedad contable.
- Un Recibo X se anula mediante la misma capa transaccional y con control de tipo y estado.
- Reintentos, IDs de otro tipo y comprobantes ya anulados se rechazan sin cambios parciales.
- Las 12 asociaciones históricas de recibos Aprobados con liquidaciones Anuladas no se repararon ni desvincularon automáticamente. Si uno de esos recibos intenta anularse, el vínculo provoca un rechazo explícito y exige conciliación contable separada.

Esta etapa aporta atomicidad y trazabilidad por preservación del comprobante, pero el esquema instalado no posee columnas de fecha, usuario o motivo de anulación. No se agregaron columnas basándose en `Create Schema.sql`, ni se inventó un motivo desde la interfaz. La auditoría completa de actor/motivo queda para una migración de esquema versionada y revisada por negocio.

Pruebas:

- `AnulacionComprobanteServiceTest`: orden transaccional de las tres anulaciones, commit correcto y rollback ante recibo vinculado o liquidación con relaciones ambiguas.
- Regresión completa de las cinco suites de Service anteriores: **OK**.
- `ContratoAlquilerIntegrationTest` en `inmobiliaria_pruebas`: emite recibo, emite y vincula liquidación, anula liquidación, verifica estado y desvinculación, anula recibo y verifica estado y retroceso del período. También emite y anula un Recibo X.

Resultado: 105 clases de producción y 8 clases de prueba. Compilación JDK 8 y todas las pruebas: **OK**. No se modificó ningún `.form`, no se borró historia contable y no se ejecutó ninguna escritura sobre la base original `inmobiliaria`.

### 16.13 Etapa 7.1: aportes y egresos manuales de caja

Se auditaron `AltaAporte`, `AltaEgreso` y las acciones de teclado de la Caja Diaria. Las altas concatenaban textos e importes dentro de un `INSERT`, validaban dinero mediante `Float` y dependían de la fecha por defecto de PostgreSQL. Las acciones llamadas “eliminar” ejecutaban un `DELETE` físico sobre `movimiento`, perdiendo la historia contable.

La inspección de solo lectura del esquema instalado confirmó que `inmobiliaria.movimiento` posee únicamente ID, descripción, tipo, responsable, monto, fecha y usuario. No existen estado, motivo, usuario anulador ni vínculo explícito de reversión. La tabla original contenía 0 movimientos al momento de la auditoría. No se utilizó `Create_Schema.sql` como autoridad ni se modificó el esquema.

Se agregó el módulo `inmobiliaria.contabilidad`:

- `MovimientoCajaDTO`, con importe `BigDecimal` y fecha `LocalDate`.
- `MovimientoCajaDAO` y `JdbcMovimientoCajaDAO`, con `PreparedStatement`, `INSERT ... RETURNING` y bloqueo `FOR UPDATE`.
- `MovimientoCajaService`, que valida textos, usuario, fecha, rango monetario y normaliza importes a dos decimales.
- `AltaAporte` y `AltaEgreso` delegan el alta al Service; ya no construyen SQL ni convierten dinero con `Float`.

Para respetar la prohibición de eliminar información contable, la anulación se implementó sin DDL mediante un **contramovimiento compensatorio**:

- conserva intacto el movimiento original;
- inserta otro movimiento por el mismo importe y fecha contable, con tipo opuesto;
- su descripción referencia el ID original (`Anulacion movimiento #...`);
- el usuario de la operación queda en `id_usuario_movimiento` del contramovimiento;
- bloquea el original y rechaza doble anulación, anulación de otro contramovimiento, tipos desconocidos y datos históricos inválidos;
- el aporte/egreso original y su compensación producen neto cero en la misma Caja Diaria.

Las teclas de eliminación de `PantallaPrincipal` ahora informan que se preservará el original y llaman al Service. Los pagos y liquidaciones mostrados en caja tienen ID manual cero y no ingresan en este flujo.

Pruebas:

- `MovimientoCajaServiceTest`: alta decimal con fecha explícita, redondeo, contramovimiento de egreso, preservación de fecha/monto, rollback de doble anulación y validación antes de abrir conexión.
- Regresión de las seis suites de Service anteriores: **OK**.
- `MovimientoCajaIntegrationTest` en `inmobiliaria_pruebas`: crea aporte y contramovimiento reales, verifica dos registros preservados, neto cero, misma fecha y rechazo de un segundo intento; después elimina únicamente los datos artificiales de prueba.

Resultado: 110 clases de producción y 10 clases de prueba. Compilación JDK 8 y pruebas unitarias/JDBC: **OK**. No se modificó ningún `.form`, no se borró información contable de la aplicación y la base original se consultó exclusivamente dentro de `BEGIN READ ONLY`/`ROLLBACK`.

### 16.14 Etapa 7.2: consulta y conciliación de Caja Diaria

Se extrajo de `PantallaPrincipal.llenarTablasCaja()` el `UNION ALL` que combinaba movimientos manuales, pagos de Recibo X, pagos de alquiler y pagos de liquidaciones. También se extrajo la consulta separada de ítems de administración. La interfaz ya no concatena fechas dentro de SQL ni recorre `ResultSet` para calcular totales.

Nueva estructura dentro de `inmobiliaria.contabilidad`:

- `LineaCajaDTO`, `LineaAdministracionDTO` y `ResumenCajaDTO` como modelos inmutables de lectura.
- `CajaDiariaDAO` y `JdbcCajaDiariaDAO`, con fechas `LocalDate`, parámetros `PreparedStatement` e importes `BigDecimal`.
- `CajaDiariaService`, que consulta ambas fuentes dentro de una misma transacción de lectura lógica, clasifica líneas y calcula ingresos, egresos, caja neta y administración.
- `PantallaPrincipal` se limita a convertir la fecha seleccionada, presentar los DTO y formatear los totales.

Se conservaron deliberadamente las reglas contables existentes:

- Los movimientos manuales se clasifican por `tipo_movimiento`; los contramovimientos de la etapa anterior compensan en la misma fecha.
- Recibo X y Recibo de Alquiler Aprobados se consideran ingresos según la fecha del pago.
- Liquidaciones Aprobadas se consideran egresos según la fecha del pago.
- Comprobantes Anulados quedan excluidos.
- El panel Administración continúa usando la fecha de la liquidación, no la fecha de pago, y solo el ítem cuya descripción coincide exactamente con `Administración`.
- El monto de Administración conserva el signo visual legacy: se muestra y totaliza como el opuesto de `monto_item`.

No se agregó ordenamiento contable nuevo ni se reinterpretaron pagos múltiples: cada fila de pago continúa apareciendo como una línea independiente. Los importes ahora llegan a Swing como `BigDecimal`, eliminando las conversiones a `float` que podían perder precisión.

Pruebas:

- `CajaDiariaServiceTest`: clasificación, totales decimales, neto y total de administración; fecha obligatoria validada antes de abrir conexión.
- `CajaDiariaIntegrationTest`: comparación de solo lectura entre el nuevo DAO y el cálculo legacy para la fecha histórica representativa `2023-12-01` en `inmobiliaria_pruebas`; cantidades y totales de ingresos, egresos y administración coinciden.
- Regresión de las siete suites de Service anteriores: **OK**.

Resultado: 117 clases de producción y 12 clases de prueba. Ningún `.form` fue modificado y esta etapa no ejecutó escrituras sobre ninguna base. La generación del archivo Excel sigue consumiendo las tablas Swing ya conciliadas, por lo que mantiene su formato actual.

### 16.15 Etapa 7.3: lectura de Cuenta Corriente por contrato

Se extrajeron de `Contabilidad.CuentaCorriente` las consultas de cabecera del contrato y de ítems de comprobantes. La pantalla ya no concatena el número comercial del contrato ni las fechas dentro de SQL, no recibe `ResultSet` y no convierte importes a `float`.

Nueva estructura en `inmobiliaria.contabilidad`:

- `CabeceraCuentaContratoDTO`, `MovimientoContratoDTO` y `CuentaContratoDTO`.
- `CuentaContratoDAO` y `JdbcCuentaContratoDAO`, con `PreparedStatement`, `LocalDate` y `BigDecimal`.
- `CuentaContratoService`, que valida número/rango y obtiene cabecera y movimientos dentro de una misma transacción lógica de lectura.
- `CuentaCorriente` presenta los DTO y conserva el `Tripla` requerido por la anulación e impresión legacy.

Reglas preservadas:

- La identificación continúa usando `nro_contratoalquiler`, que la auditoría del esquema instalado confirmó único en los 103 contratos existentes, aunque no se asumió una restricción proveniente de `Create_Schema.sql`.
- Solo se muestran comprobantes de alquiler con estado `Aprobado`.
- Cada ítem sigue siendo una fila; un comprobante con varios ítems aparece varias veces.
- La fecha mostrada sigue siendo `fecha_item`.
- El filtro desde/hasta sigue comparando `fecha_comprobantealquiler`, con extremos incluidos.
- La impresión continúa recibiendo la misma tabla Swing.

Se agregó orden explícito por `fecha_comprobantealquiler`, `id_comprobantealquiler` e `id_item`. La consulta legacy no tenía `ORDER BY`, aunque el botón se denomina **Anular último Comprobante**. El orden nuevo hace determinista la última fila y coincide con el criterio fecha/ID utilizado por la validación del Service de anulaciones.

Auditoría de solo lectura de la base original:

- 103 contratos y 103 números comerciales distintos; ninguno nulo.
- 6.916 ítems pertenecen a comprobantes Aprobados.
- 1.761 ítems poseen una `fecha_item` distinta de la fecha de su comprobante.
- Ningún ítem aprobado posee monto nulo.

La diferencia histórica de fechas no se corrigió ni reinterpretó. La vista mantiene fecha de ítem para presentación y fecha de comprobante para filtrado, evitando un cambio silencioso en reportes y búsquedas.

Pruebas:

- `CuentaContratoServiceTest`: cabecera y movimientos en una transacción, propagación del rango, validación previa y rollback ante contrato inexistente.
- `CuentaContratoIntegrationTest` en `inmobiliaria_pruebas`: comparación de cantidad y suma de todos los ítems, comparación de un filtro por fecha y verificación del último comprobante determinista sobre el contrato histórico con más movimientos.
- Regresión de las ocho suites de Service anteriores: **OK**.

Resultado: 124 clases de producción y 14 clases de prueba. La etapa fue exclusivamente de lectura, no modificó datos ni archivos `.form`, y mantiene integrada la anulación transaccional implementada previamente.

### 16.16 Etapa 7.4: listados unificados de comprobantes

Se migraron las lecturas de `MisComprobantes` y `Anulados` a `ComprobanteListadoDTO`, `ListadoComprobanteDAO`, `JdbcListadoComprobanteDAO` y `ListadoComprobanteService`.

El nuevo DAO combina Recibo X, Recibo de Alquiler y Liquidación usando `PreparedStatement`, fechas `LocalDate` e importes `BigDecimal`. El Service valida rangos y ejecuta cada listado en una transacción lógica de lectura. La identidad continúa incluyendo el tipo porque los IDs pertenecen a dos tablas distintas.

Reglas preservadas:

- `MisComprobantes` incluye estados distintos de `Anulado` dentro del rango seleccionado.
- Recibo X muestra cliente o `-` para la persona genérica ID 1.
- Recibo de Alquiler muestra inquilino.
- Liquidación muestra propietario en el listado activo, igual que el comportamiento anterior.
- `Anulados` conserva persona/documento del cliente para Recibo X y del inquilino para comprobantes de alquiler.
- La impresión y la anulación continúan recibiendo el mismo ID/tipo mediante `Tripla`.

Correcciones de interfaz sin cambio contable:

- `Anulados` ahora aplica realmente las fechas recibidas desde `MisComprobantes`; antes almacenaba `desde/hasta` pero consultaba toda la historia.
- Después de anular se vuelve a consultar la base. Se eliminó el `removeRow(row)` que confundía el índice visible del `TableRowSorter` con el índice del modelo.
- La búsqueda escapa cada término con `Pattern.quote`, evitando que caracteres como `[` o `(` se interpreten como una expresión regular inválida.
- La columna Importe queda sin editor aunque el `.form` legacy la declare editable.
- Fechas con el mismo día se ordenan además por tipo, número e ID para obtener un resultado estable.

Auditoría de solo lectura de la base original:

- Recibo X: 632 Aprobados y 6 Anulados.
- Comprobantes de alquiler: 2.485 Aprobados y 253 Anulados, sumando Recibos de Alquiler y Liquidaciones.
- Ningún comprobante posee total nulo.

Pruebas:

- `ListadoComprobanteServiceTest`: rango activo, listado anulado sin límites y validación previa de fechas.
- `ListadoComprobanteIntegrationTest`: comparación de cantidad y suma de activos y anulados durante todo 2023 contra agregados independientes en `inmobiliaria_pruebas`.
- Regresión de las nueve suites de Service anteriores: **OK**.

Resultado: 129 clases de producción y 16 clases de prueba. No se modificaron `.form`, reglas de emisión ni reglas de anulación. La etapa realizó únicamente lecturas de base de datos.

### 16.17 Etapa 7.5: listado de contratos de alquiler y preservación histórica

La pestaña de alquileres de `ListaContratos` fue migrada a `ContratoAlquilerListadoDTO`, `ListadoContratoAlquilerDAO`, `JdbcListadoContratoAlquilerDAO` y `ListadoContratoAlquilerService`.

El DAO usa `PreparedStatement`, devuelve montos `BigDecimal` y fechas `LocalDate`, y mantiene el indicador de servicios pendientes calculado desde `serviciocomprobante`. La pantalla solo presenta los DTO y conserva las columnas, colores, doble clic de edición, acceso a movimientos y presentación de servicios.

Correcciones aplicadas:

- El filtro de estado `Vigente` ahora afecta tanto coincidencias por dirección como por inquilino. La consulta legacy carecía de paréntesis y permitía mostrar contratos cerrados cuando coincidía la dirección.
- `%`, `_` y `\` ingresados por el usuario se escapan como texto literal en `LIKE`; ya no alteran la estructura lógica de búsqueda.
- El resultado se ordena por inquilino y número de contrato para resolver empates de forma estable.
- Montos inicial y actual llegan a Swing como `BigDecimal`, sin conversiones intermedias a texto o punto flotante.

Preservación histórica:

- Se deshabilitaron los accesos de teclado que ejecutaban `DELETE` físico sobre contratos de alquiler y venta.
- En alquiler, el camino legacy podía borrar cabecera y garantes cuando no encontraba comprobantes, pero no analizaba el historial de importes ni otras consecuencias.
- Los contratos deben conservarse con estados `Rescindido` o `Finalizado`. Una futura depuración de altas erróneas requerirá un caso de uso transaccional y reglas de archivo aprobadas.
- Los métodos privados legacy se mantienen temporalmente sin puntos de entrada para reducir el alcance del cambio; no fueron trasladados a DAO ni ejecutados.

Pruebas:

- `ListadoContratoAlquilerServiceTest`: limpieza del texto, propagación del filtro y validación previa de longitud.
- `ListadoContratoAlquilerIntegrationTest`: mismo total de contratos, mismo total de Vigentes y búsqueda literal de `%` en `inmobiliaria_pruebas`.
- Regresión de las diez suites de Service anteriores: **OK**.

Resultado: 133 clases de producción y 18 clases de prueba. Compilación JDK 8: **OK**. No se modificaron archivos `.form` ni datos de ninguna base durante esta etapa.

### 16.18 Etapa 7.6: presentación transaccional de servicios

`PresentacionServicios` fue migrada al módulo `inmobiliaria.servicio`, compuesto por `EstadoServicioDTO`, `ComprobanteServiciosDTO`, `ServicioComprobanteDAO`, `JdbcServicioComprobanteDAO` y `ServicioComprobanteService`.

Cambios principales:

- La lista de comprobantes y sus tres servicios se obtiene con una única consulta preparada, evitando una consulta adicional por fila.
- La búsqueda se realiza por `nro_contratoalquiler`; el código legacy recibía el número comercial pero lo comparaba con `id_contratoalquiler`.
- Los checkboxes se limpian después de cargar y solo reflejan el comprobante seleccionado. Antes quedaban con el estado del último comprobante recorrido durante la construcción de la tabla.
- MUNICIPAL, EMOS y EXPENSAS se bloquean y validan antes de escribir.
- Las tres actualizaciones usan `PreparedStatement` y una única transacción: confirman juntas o hacen rollback completo.
- Se rechazan comprobantes anulados, conjuntos incompletos, IDs inesperados y cambios concurrentes.
- Después del commit se refrescan tanto la presentación de servicios como el indicador `DEBE/OK` del listado de contratos.

Auditoría de solo lectura de la base original:

- Servicio 1: MUNICIPAL; servicio 2: EMOS; servicio 3: EXPENSAS.
- 1.366 comprobantes poseen servicios y todos tienen exactamente tres filas.
- No existen pares comprobante/servicio duplicados ni filas huérfanas.
- Las 4.098 filas instaladas estaban en estado 1 al momento de la auditoría; no se modificaron.
- Los 103 contratos actuales tienen ID interno igual al número comercial, pero la nueva capa no depende de esa coincidencia accidental.

Pruebas:

- `ServicioComprobanteServiceTest`: actualización ordenada de los tres estados, commit y rollback previo ante cardinalidad incompleta.
- `ServicioComprobanteIntegrationTest`: cambia temporalmente los tres estados de un comprobante en `inmobiliaria_pruebas`, verifica su lectura y restaura los valores originales dentro de un bloque `finally`.
- Regresión de las once suites de Service anteriores: **OK**.

Resultado: 139 clases de producción y 20 clases de prueba. Ningún archivo `.form` fue modificado y no se ejecutaron escrituras sobre la base original.

### 16.19 Etapa 7.7: protección del período de próximo cobro

Se retiraron de los botones **Abonar** y **Deshacer abonado** de `PantallaPrincipal` las actualizaciones directas que sumaban o restaban un mes a `proximocobro_contratoalquiler` sin crear, anular ni vincular un comprobante.

Motivo contable:

- “Abonar” podía mover el período sin Recibo de Alquiler, ítems ni pagos.
- “Deshacer” podía retroceder el período dejando aprobado el comprobante que lo había avanzado.
- El esquema instalado no posee una tabla de correcciones con fecha, usuario y motivo que permita hacer trazable esa operación manual.
- Encapsular esas sentencias en un DAO habría hecho atómica una modificación que seguía siendo contablemente incompleta.

Nuevo comportamiento:

- **Abonar** dirige al usuario a emitir un Recibo de Alquiler desde Facturación. La emisión atómica ya actualiza el próximo cobro en el mismo commit.
- **Deshacer abonado** dirige a Contratos > Ver Movimientos para anular el último recibo. La anulación atómica ya revierte comprobante, vínculo permitido y período juntos.
- Ninguno de los dos botones modifica datos por sí mismo.

Auditoría de solo lectura:

- 99 contratos poseen recibos aprobados.
- 98 coinciden con la aproximación `último período facturado + 1 mes`.
- Existe 1 divergencia histórica, que no se corrigió automáticamente porque requiere revisar conceptos y fechas del contrato.
- Ningún contrato tiene próximo cobro nulo y todos están normalizados al día 1 del mes.

La única sentencia equivalente restante está dentro de `LogicaFactura`, conservada por compatibilidad pero sin instancias ni llamadas desde el código actual. Los flujos visibles de emisión usan `ReciboAlquilerService`.

Resultado: compilación limpia de 139 clases de producción y 20 de prueba; doce suites de regresión: **OK**. No hubo escrituras de base ni cambios en archivos `.form`.

### 16.20 Etapa 7.8: panel de alquileres vigentes y pendientes

Los dos listados de alquileres de `PantallaPrincipal` fueron migrados a
`AlquilerPanelDTO`, `PanelAlquilerDAO`, `JdbcPanelAlquilerDAO` y
`PanelAlquilerService`. La interfaz ya no concatena una fecha dentro del SQL ni
consulta estos contratos mediante `SqlMetodo`.

Características de la migración:

- La consulta usa `PreparedStatement` y recibe la fecha con `setDate`.
- Los importes llegan a Swing como `BigDecimal` y el próximo cobro como
  `LocalDate`.
- Solo se muestran contratos con estado `Vigente`, conservando el alcance del
  listado anterior.
- La pestaña de pendientes conserva deliberadamente la regla histórica
  `proximocobro_contratoalquiler < fecha actual`. No se incorporaron saldo, día
  de vencimiento ni comprobantes porque hacerlo cambiaría el significado
  operativo y requeriría un análisis contable específico.
- El orden queda estabilizado por inquilino e identificador interno para que
  los empates sean reproducibles.
- La tabla Swing se construye desde DTO y mantiene las cuatro columnas, el
  identificador oculto dentro de `Tripla` y la navegación existente.

Pruebas:

- `PanelAlquilerServiceTest`: propagación de fecha, consulta de todos los
  vigentes, commit y rechazo de fecha nula antes de abrir conexión.
- `PanelAlquilerIntegrationTest`: compara los totales de vigentes y pendientes
  contra consultas independientes en `inmobiliaria_pruebas`; posee una guarda
  que rechaza cualquier base cuyo nombre no termine en `_pruebas` y solo
  ejecuta lecturas.
- Regresión de las doce suites de Service anteriores y la nueva suite: **OK**.

Resultado: 143 clases de producción y 22 clases de prueba. Compilación con JDK
8: **OK**. La integración JDBC fue **OK** sobre `inmobiliaria_pruebas`. No se
modificaron archivos `.form`, el esquema ni datos de ninguna base.

### 16.21 Etapa 7.9: selector de alquileres para facturación

El diálogo `ElegirAlquiler`, utilizado al iniciar Recibos de Alquiler y
Liquidaciones, fue migrado a `AlquilerSeleccionDTO`, `SelectorAlquilerDAO`,
`JdbcSelectorAlquilerDAO` y `SelectorAlquilerService`.

Se conservaron las dos reglas funcionales existentes:

- En modo Recibo de Alquiler se muestran contratos `Vigente`, incluyendo una
  fila seleccionable tanto para el titular como para cada inquilino adicional.
- En modo Liquidación se muestran contratos que poseen al menos un Recibo de
  Alquiler `Aprobado` con `id_comprobante_liquidacion = 0`. No se agregó un
  filtro de estado contractual porque el flujo debe permitir liquidar deuda
  pendiente de contratos cerrados.

Mejoras aplicadas:

- Las búsquedas por inquilino o dirección usan `PreparedStatement`.
- `%`, `_` y `\` ingresados por el usuario se interpretan como caracteres
  literales y no como comodines SQL.
- Se reemplazó el subquery `COUNT(*) > 0` por `EXISTS`, sin cambiar la regla.
- El orden queda estabilizado por inquilino e identificador de contrato.
- Swing se limita a transformar los DTO en las mismas dos columnas y conserva
  el objeto `Tripla` esperado por los consumidores existentes.
- La entrada se recorta y se limita a 100 caracteres antes de abrir conexión.

Pruebas:

- `SelectorAlquilerServiceTest`: selección del DAO correcto para cada modo,
  normalización del texto, commit y validación previa de longitud.
- `SelectorAlquilerIntegrationTest`: compara cantidades de contratos vigentes
  con inquilinos adicionales y de contratos liquidables contra consultas
  independientes; también verifica la búsqueda literal de `%`.
- La integración posee guarda `_pruebas`, fue ejecutada solo en
  `inmobiliaria_pruebas` y no realiza escrituras.
- Regresión de las trece suites de Service anteriores y la nueva suite: **OK**.

Resultado: 147 clases de producción y 24 clases de prueba. Compilación JDK 8 e
integración JDBC: **OK**. No se modificaron archivos `.form`, reglas contables,
datos ni esquema.

### 16.22 Etapa 7.10: selectores auxiliares de clientes e inmuebles

Los diálogos `ElegirCliente` y `ElegirInmueble` fueron separados del acceso
directo a datos mediante los módulos `inmobiliaria.persona` e
`inmobiliaria.inmueble`, con DTO, DAO JDBC y Service propios.

Compatibilidad preservada:

- `ElegirCliente` mantiene su método público `mostrar(String)`, la lista Swing
  y el ID como `String` dentro de `Tripla`, requerido por las comparaciones del
  ABM actual.
- `ElegirInmueble` mantiene el ID como `Integer`, la dirección enriquecida de
  departamentos (`Piso:n-unidad`) y los destinos `Alquiler`/`Venta` recibidos
  por el diálogo.
- Se conserva la regla histórica de estados disponibles: `Alquiler-Venta`,
  `Finalizado`, `Alquiler` o el estado solicitado.
- También se mantiene la exclusión de inmuebles que posean un contrato de
  alquiler `Vigente`. La inclusión del propio inmueble durante una edición
  queda pendiente de un selector contextual, porque requiere conocer el
  contrato que se está editando.

Mejoras aplicadas:

- Tipo de persona, estado de inmueble y búsquedas se envían mediante
  `PreparedStatement`.
- `%`, `_` y `\` se tratan como caracteres literales en las búsquedas.
- La exclusión de inmuebles ocupados utiliza `NOT EXISTS`, evitando problemas
  con posibles valores nulos de `NOT IN`.
- Los resultados poseen orden estable por nombre/tipo e identificador.
- Se usan `setRowCount(0)`, `addRow` y `addElement`; ya no se reinstala el
  modelo Swing por cada registro.
- Los Services validan tipo/estado y longitud antes de abrir una conexión.

Pruebas:

- `SelectorPersonaServiceTest`: normalización, delegación, commit y rechazo de
  tipo inválido antes de abrir conexión.
- `SelectorInmuebleServiceTest`: normalización, dirección de departamento,
  commit y rechazo de estado inválido.
- `SelectoresAuxiliaresIntegrationTest`: compara clientes activos, inmuebles
  disponibles para Alquiler y Venta y búsquedas literales de `%` contra
  consultas independientes en `inmobiliaria_pruebas`.
- Regresión de las catorce suites anteriores y las dos nuevas: **OK**.

Resultado: 157 clases de producción y 27 clases de prueba. Compilación JDK 8 e
integración JDBC de solo lectura: **OK**. No se modificaron `.form`, datos,
esquema ni reglas contables.

### 16.23 Etapa 7.11: sincronización de personas del contrato en edición

Esta etapa del avance cronológico completa además una parte pendiente de la
**etapa 2 original** del plan (ContratoAlquilerService + ABM).

La edición de contratos de alquiler ahora sincroniza garantes e inquilinos
adicionales dentro de la misma transacción que actualiza la cabecera y el
estado del inmueble.

Problema corregido:

- La alta ya persistía ambas relaciones, pero la edición solo eliminaba y
  recreaba `garantea`.
- Al abrir un contrato, el titular y los adicionales se cargaban como texto en
  la tabla Swing, perdiendo el ID de persona. Por ese motivo la edición de
  inquilinos estaba deshabilitada.

Nuevo comportamiento:

- Titular y adicionales se cargan como `Tripla` con su identificador real.
- El titular permanece protegido y no puede eliminarse desde esta pantalla.
- Se pueden agregar y quitar inquilinos adicionales durante la edición.
- `ContratoAlquilerActualizarDTO` transporta el titular, garantes y adicionales
  mediante listas defensivas.
- `ContratoAlquilerService` valida IDs positivos, duplicados, repetición del
  titular y cruces entre garante e inquilino antes de abrir una conexión.
- La actualización bloquea el contrato, conserva las validaciones de historia
  contable y luego sincroniza ambas tablas de relación en el mismo commit.
- Si falla cualquier inserción, el `JdbcTransactionManager` revierte cabecera,
  garantes, adicionales y estado del inmueble juntos.
- Los caminos de creación de una persona nueva aplican ahora las mismas
  comprobaciones cruzadas que los selectores existentes.

No se habilitó el cambio del titular ni del inmueble durante una edición. Esas
operaciones tienen consecuencias contractuales y contables distintas y
requieren casos de uso específicos.

Pruebas:

- `ContratoAlquilerServiceTest` verifica el orden de sincronización, commit,
  rechazo previo de roles cruzados y rollback de la transacción.
- `ContratoAlquilerIntegrationTest` crea un contrato temporal en
  `inmobiliaria_pruebas`, actualiza y comprueba los adicionales, preserva el
  historial de importes, fuerza un error de FK para verificar rollback y limpia
  los datos temporales en `finally`.
- Regresión completa de las dieciséis suites unitarias: **OK**.

Resultado: 157 clases de producción y 27 clases de prueba. Compilación JDK 8 e
integración JDBC: **OK**. No se modificaron `.form`, la base original ni el
historial contable.

### 16.24 Etapa 7.12: carga desacoplada de la edición de contratos

Esta etapa del avance cronológico continúa cerrando pendientes de la **etapa 2
original** del plan, sin alterar la numeración consecutiva de la etapa 7.

La apertura de `ABMContratoA` para edición fue migrada desde tres consultas SQL
concatenadas en Swing a `ContratoAlquilerEdicionDTO` y métodos preparados de
`ContratoAlquilerDAO`/`ContratoAlquilerService`.

La lectura incluye:

- cabecera y número comercial;
- condiciones económicas como `BigDecimal`;
- fechas de inicio y fin como `LocalDate`;
- inmueble y titular con sus identificadores internos;
- garantes e inquilinos adicionales como listas de `PersonaContratoDTO`.

El Service resuelve explícitamente número comercial o ID interno y carga el DTO
completo usando una misma conexión transaccional. El formulario conserva los
métodos públicos `editar(int)` y `editarPorId(int)` y solo transforma el DTO a
componentes Swing.

Correcciones asociadas:

- Los importes ya no se leen mediante `getFloat`; se conservan exactamente como
  `BigDecimal` y se presentan con `toPlainString`.
- Las relaciones se ordenan de forma estable por nombre e ID.
- Las tablas se limpian con `setRowCount(0)` y reciben `Tripla` con ID real.
- Un contrato inexistente o un error JDBC se informa mediante
  `ContratoAlquilerException`, sin dejar el formulario parcialmente cargado.

Pruebas:

- `ContratoAlquilerServiceTest` verifica resolución por número, lectura completa
  en una transacción, importes exactos y listas de relaciones.
- `ContratoAlquilerIntegrationTest` verifica el DTO contra un contrato temporal
  real en `inmobiliaria_pruebas`, además de la regresión de alta, edición,
  reajuste, facturación, anulación, rollback y limpieza.
- Las dieciséis suites unitarias continúan en **OK**.

Resultado: 159 clases de producción y 27 clases de prueba. Compilación JDK 8 e
integración JDBC: **OK**. No se modificaron `.form`, datos de producción ni
historial contable.

### 16.25 Etapa 7.13: preparación desacoplada del alta de alquiler

Los últimos accesos mediante `SqlMetodo` del flujo de alta en `ABMContratoA`
fueron migrados a `ContratoAlquilerDAO` y `ContratoAlquilerService`.

Al seleccionar un inmueble, `prepararAlta` obtiene mediante consulta preparada:

- el valor de alquiler actual del inmueble como `BigDecimal`;
- el próximo número comercial sugerido como `MAX(nro_contratoalquiler) + 1`.

La sugerencia mantiene el comportamiento visible anterior, pero no se considera
una reserva de número. Al guardar, `crear` sigue bloqueando la tabla,
revalidando la unicidad y confirmando todo en una única transacción. Por lo
tanto, dos altas concurrentes no dependen del valor sugerido en pantalla.

También se migró el control preliminar de número existente a `existeNumero`,
con `PreparedStatement` y validación del número antes de abrir conexión. La
restricción definitiva continúa dentro del caso de uso de creación.

Correcciones adicionales:

- `id_propietario_inmueble`, que se consultaba pero no se utilizaba, dejó de
  cargarse en este flujo.
- El valor sugerido ya no pasa por `float`; se presenta con `toPlainString`.
- Los errores de inmueble inexistente o lectura JDBC se informan de manera
  uniforme mediante `ContratoAlquilerException`.
- `ABMContratoA` ya no importa ni invoca `SqlMetodo`, `ResultSet` o
  `SQLException`.

Pruebas:

- `ContratoAlquilerServiceTest` verifica importe, número sugerido, validación de
  unicidad y orden de llamadas.
- `ContratoAlquilerIntegrationTest` compara ambos valores con consultas
  independientes en `inmobiliaria_pruebas` y repite la regresión transaccional
  completa del contrato.
- Las dieciséis suites unitarias continúan en **OK**.

Resultado: 160 clases de producción y 27 clases de prueba. Compilación JDK 8 e
integración JDBC: **OK**. No se modificaron `.form`, datos de producción ni
reglas contables.

### 16.26 Etapa 7.14: lectura desacoplada para imprimir alquileres

La ruta pública `ImpresionComprobante.imprimirDB`, usada para Recibos de
Alquiler y Liquidaciones, fue migrada a `ComprobanteAlquilerImpresionDTO`,
`ImpresionComprobanteDAO` e `ImpresionComprobanteService`.

La nueva lectura preparada obtiene en una misma transacción:

- cabecera, número, tipo, fecha, observación y total;
- inmueble, inquilino y propietario;
- ítems ordenados por fecha e ID;
- pagos ordenados por ID.

Los importes se conservan como `BigDecimal` hasta su presentación en el PDF.
También se corrigió el nombre del archivo, que antes se construía usando
`numeroComp` antes de asignarle el número leído de la base.

La generación activa usa el DTO y ya no ejecuta consultas por cada copia del
comprobante. Original y duplicado se construyen con el mismo objeto inmutable,
evitando diferencias si los datos cambian entre ambas páginas. El método
anterior se conserva privado y sin consumidores durante la transición.

Limitación histórica explícita:

- El esquema instalado no guarda una instantánea de personas e inmueble en el
  momento de emitir.
- Por lo tanto, una reimpresión todavía combina cabecera, ítems y pagos
  históricos con datos maestros actuales de inquilino, propietario e inmueble.
- No se inventaron snapshots retroactivos ni se modificaron comprobantes
  antiguos. Resolverlo requiere diseñar una instantánea o archivar el PDF al
  emitir y acordar el tratamiento de documentos previos.

Pruebas:

- `ImpresionComprobanteServiceTest`: validación de ID, DTO exacto y commit de la
  lectura.
- `ImpresionComprobanteIntegrationTest`: compara cantidades de ítems y pagos
  contra consultas independientes en `inmobiliaria_pruebas`.
- Regresión de las dieciséis suites anteriores y la nueva suite: **OK**.

Resultado: 167 clases de producción y 29 clases de prueba. Compilación JDK 8 e
integración JDBC de solo lectura: **OK**. No se modificaron `.form`, datos ni
esquema. La inspección visual/manual del PDF queda pendiente para un entorno
con escritorio y directorio de reportes habilitado.

### 16.27 Etapa 7.15: lectura desacoplada para imprimir Recibo X

La ruta pública `ImpresionComprobante.imprimirReciboDB`, utilizada para los
comprobantes generales o Recibo X, fue migrada a
`ComprobanteGeneralImpresionDTO`, `ImpresionComprobanteDAO` e
`ImpresionComprobanteService`.

La consulta preparada carga en una única transacción la cabecera, los datos del
cliente y los pagos ordenados por ID. Los importes permanecen como
`BigDecimal`, incluido el cálculo del saldo asignado a Cuenta Corriente. El PDF
original y su duplicado se generan desde el mismo DTO inmutable.

Se corrigió una falla preexistente de la reimpresión: la consulta recuperaba
las columnas `tipo_pago` y `monto_pago` de la tabla `pago`, pero luego intentaba
leer los nombres de columnas de `pagoalquiler`. La ruta nueva usa los nombres
reales del esquema instalado y ya no concatena el ID en SQL. La implementación
anterior quedó privada durante la transición y no tiene consumidores activos.

Se mantiene la misma limitación histórica documentada en 7.14: el esquema no
guarda una instantánea del cliente en el comprobante. Una reimpresión utiliza
la cabecera y los pagos históricos, pero muestra los datos maestros actuales
de la persona. No se alteraron comprobantes antiguos ni se asumió una solución
retroactiva.

Pruebas:

- `ImpresionComprobanteServiceTest` cubre ahora las lecturas de alquiler y de
  comprobante general, los importes exactos y la colección de pagos.
- `ImpresionComprobanteIntegrationTest` compara también los pagos generales con
  una consulta independiente sobre `inmobiliaria_pruebas`.
- Las diecisiete suites unitarias y la integración JDBC de impresión quedaron
  en **OK**.

Resultado: 168 clases de producción y 29 clases de prueba. Compilación JDK 8 e
integración JDBC de solo lectura: **OK**. No se modificaron `.form`, datos,
esquema ni reglas contables. La inspección visual/manual del PDF continúa
pendiente para un entorno con escritorio y directorio de reportes habilitado.

### 16.28 Etapa 7.16: detalle desacoplado de ítems de comprobante

La ventana `Listados.ItemComprobante`, que muestra el detalle de un Recibo de
Alquiler, dejó de construir SQL y consumir `ResultSet` directamente desde
Swing. La lectura quedó separada en `ItemComprobanteDAO`,
`JdbcItemComprobanteDAO` e `ItemComprobanteService`, reutilizando
`ItemComprobanteDTO`.

El DAO utiliza `PreparedStatement`, valida el identificador en el servicio y
ordena los ítems por fecha e ID para que la presentación sea determinista. Las
fechas se transportan como `LocalDate` y los montos como `BigDecimal`; el modelo
de la tabla conserva las mismas tres columnas y el formulario NetBeans no fue
modificado.

Pruebas:

- `ItemComprobanteServiceTest` verifica validación, ID delegado, fecha, importe
  exacto y commit de la lectura.
- `ItemComprobanteIntegrationTest` compara cantidad y suma de importes con una
  consulta independiente sobre `inmobiliaria_pruebas`.
- Las dieciocho suites unitarias y la nueva integración JDBC quedaron en
  **OK**.

Resultado: 171 clases de producción y 31 clases de prueba. Compilación JDK 8 e
integración JDBC de solo lectura: **OK**. No se modificaron `.form`, datos,
esquema, historial ni reglas contables.

### 16.29 Etapa 7.17: listado desacoplado de contratos de venta

La pestaña de contratos de venta de `ListaContratos` fue migrada a
`ContratoVentaListadoDTO`, `ListadoContratoVentaDAO` y
`ListadoContratoVentaService`. La ruta activa ya no recibe fragmentos de SQL
construidos por la ventana Swing.

El nuevo DAO utiliza `PreparedStatement` para buscar por dirección del inmueble
o razón social del comprador. Los caracteres `%`, `_` y `\` ingresados por el
usuario se escapan y se interpretan literalmente. El monto se conserva como
`BigDecimal`, la fecha como `LocalDate` y el orden histórico por fecha de
contrato se mantiene.

No se modificaron las reglas ni los flujos de alta, edición o eliminación de
contratos de venta. Los métodos privados de eliminación heredados continúan
fuera de la ruta activa y deberán analizarse por separado antes de cualquier
refactorización que pueda borrar información.

Pruebas:

- `ListadoContratoVentaServiceTest` verifica normalización del filtro, DTO,
  monto exacto, fecha y commit de lectura.
- `ListadoContratoVentaIntegrationTest` compara la cantidad total contra una
  consulta independiente y verifica comodines literales en
  `inmobiliaria_pruebas`.
- Las diecinueve suites unitarias y la integración JDBC quedaron en **OK**.

Resultado: 175 clases de producción y 33 clases de prueba. Compilación JDK 8 e
integración JDBC de solo lectura: **OK**. No se modificaron `.form`, datos,
esquema, historial ni reglas contables.

### 16.30 Etapa 7.18: balance de cajas y verificación del esquema real

El bloque **Balance de cajas** de `Reportes.Estadisticas` fue separado en
`BalanceCajaDTO`, `BalanceCajaDAO` y `BalanceCajaService`. La definición
existente se preservó sin reinterpretaciones: diferencia diaria igual a cierre
menos apertura, y total igual a la suma de esas diferencias. Fechas e importes
se manejan como `LocalDate` y `BigDecimal`.

La prueba contra el catálogo real reveló que `inmobiliaria_pruebas` no contiene
la tabla `cajadiaria` ni columnas equivalentes de apertura y cierre. El reporte
legado asumía esa tabla y fallaba al ejecutarse. De acuerdo con la regla de no
considerar actualizado `Create_Schema.sql`, no se creó la tabla ni se intentó
reconstruir el balance desde movimientos, porque eso cambiaría su significado
contable.

El DAO comprueba ahora mediante `information_schema` si la instalación contiene
la tabla y las tres columnas requeridas. En instalaciones compatibles consulta
el rango con `PreparedStatement`; en la copia actual el servicio informa de
manera explícita que falta el historial necesario y la interfaz muestra una
advertencia, sin generar cifras alternativas.

Pruebas:

- `BalanceCajaServiceTest` verifica rango, diferencia exacta, commit y rechazo
  de fechas invertidas.
- `BalanceCajaIntegrationTest` confirma, en modo solo lectura, que el esquema
  instalado no ofrece el historial exigido y que el servicio lo detecta de
  forma controlada.
- Las veinte suites unitarias continúan en **OK**.

Resultado: 179 clases de producción y 35 clases de prueba. Compilación JDK 8 e
integración JDBC de catálogo en solo lectura: **OK**. No se modificaron `.form`,
datos, esquema, historial ni reglas contables. Habilitar este reporte requiere
definir y poblar explícitamente el historial de apertura/cierre o aprobar una
nueva definición contable basada en movimientos.

### 16.31 Etapa 7.19: resumen de ventas desacoplado

El bloque **Resumen de ventas** de `Reportes.Estadisticas` fue migrado a
`ResumenVentaDTO`, `ResumenVentaDAO` y `ResumenVentaService`. Una única consulta
preparada obtiene los comprobantes aprobados del rango y sus pagos, eliminando
la consulta adicional que antes se ejecutaba por cada comprobante.

Se conservaron deliberadamente las reglas visibles del reporte legado:

- los comprobantes de tipo `Recibo` no se incluyen;
- `Recibo X` se acumula y presenta con signo positivo;
- cualquier otro tipo general incluido se acumula y presenta con signo
  negativo;
- cada tipo de pago continúa ocupando su columna histórica y no se introdujo
  una agregación nueva de pagos repetidos.

Los rangos usan `LocalDate` y todos los importes y acumulados permanecen como
`BigDecimal` hasta escribir el XLS. El orden se hizo determinista por fecha, ID
de comprobante e ID de pago. No se alteraron comprobantes ni clasificaciones
contables almacenadas.

Pruebas:

- `ResumenVentaServiceTest` verifica rango, DTO, importe exacto, pagos, commit y
  rechazo de fechas invertidas.
- `ResumenVentaIntegrationTest` compara toda la historia disponible contra
  consultas independientes: cantidad de comprobantes, cantidad de pagos,
  total positivo de Recibo X y total restado de los demás tipos.
- Las veintiuna suites unitarias y la integración JDBC quedaron en **OK**.

Resultado: 183 clases de producción y 37 clases de prueba. Compilación JDK 8 e
integración JDBC de solo lectura: **OK**. No se modificaron `.form`, datos,
esquema, historial ni reglas contables. La inspección visual del XLS queda
pendiente para un entorno de escritorio con la plantilla disponible.

### 16.32 Etapa 7.20: estadísticas de productos y capacidad del esquema

La ruta activa de **Estadísticas de productos** fue migrada a
`EstadisticaProductoDTO`, DTOs de producto/categoría,
`EstadisticaProductoDAO` y `EstadisticaProductoService`. Cuando el modelo está
disponible, las consultas usan rangos parametrizados, `LocalDate` y
`BigDecimal`, y conservan los agrupamientos históricos por descripción y
categoría para comprobantes `Recibo X` aprobados.

El repositorio y el catálogo real de `inmobiliaria_pruebas` no contienen las
tablas `itemcomprobante`, `producto` y `categoria` que el reporte legado
suponía. Por eso no se mapearon los ítems libres de Recibo X a productos ni se
crearon categorías artificiales: cualquiera de esas decisiones cambiaría el
modelo funcional y los resultados históricos.

El DAO verifica mediante `information_schema` la existencia conjunta de las
tres tablas. En una instalación compatible ejecutará las consultas preparadas;
en la instalación actual el servicio muestra una advertencia explícita y no
genera una planilla vacía o engañosa. La implementación anterior quedó privada
y fuera de la ruta invocada por el botón mientras se completa la transición.

Pruebas:

- `EstadisticaProductoServiceTest` verifica DTOs, cantidades, total exacto,
  commit y rechazo controlado de un esquema incompatible.
- `EstadisticaProductoIntegrationTest` confirma en solo lectura que el esquema
  real no dispone del modelo requerido y que la interfaz de servicio lo detecta.
- Las veintidós suites unitarias continúan en **OK**.

Resultado: 189 clases de producción y 39 clases de prueba. Compilación JDK 8 e
integración JDBC de catálogo en solo lectura: **OK**. No se modificaron `.form`,
datos, esquema, historial ni reglas contables. Para habilitar esta estadística
debe definirse primero si el sistema inmobiliario necesita un catálogo de
productos o un reporte diferente basado en conceptos libres.

### 16.33 Etapa 7.21: protección de eliminación de inmuebles

Se auditaron las rutas de eliminación de contratos e inmuebles. Las teclas
Eliminar de `ListaContratos` ya bloqueaban tanto contratos de alquiler como de
venta y orientaban a conservarlos mediante estados. Los métodos antiguos que
contenían `DELETE` permanecen privados y no son invocados por eventos activos.

La eliminación activa de inmuebles en `PantallaPrincipal` fue migrada a
`EliminacionInmuebleDAO` y `EliminacionInmuebleService`, usando una conexión
transaccional independiente. Antes de borrar, el servicio verifica en la misma
transacción:

- que el inmueble todavía exista;
- cuántos contratos de alquiler lo referencian;
- cuántos contratos de venta lo referencian.

Si existe cualquier contrato histórico, no se ejecuta ningún `DELETE` y la
transacción revierte con un mensaje que informa ambos conteos. Únicamente un
inmueble sin contratos puede avanzar al borrado de sus filas de subtipo y de la
cabecera. Las claves foráneas restantes continúan actuando como segunda barrera
y cualquier error provoca rollback completo.

No se probó la eliminación física contra PostgreSQL: la integración fue
deliberadamente de solo lectura. Se seleccionó un inmueble con historial y se
comparó la evaluación del servicio contra consultas independientes.

Pruebas:

- `EliminacionInmuebleServiceTest` verifica bloqueo sin llamadas de borrado,
  rollback, y la secuencia transaccional permitida para un inmueble sin
  historial mediante un DAO simulado.
- `EliminacionInmuebleIntegrationTest` verifica existencia y conteos de
  contratos sobre `inmobiliaria_pruebas`, sin modificar filas.
- Las veintitrés suites unitarias continúan en **OK**.

Resultado: 194 clases de producción y 41 clases de prueba. Compilación JDK 8 e
integración JDBC de solo lectura: **OK**. No se modificaron `.form`, datos,
esquema, contratos ni historial contable. La implementación transaccional
anterior de `PantallaPrincipal` quedó privada y sin consumidores durante la
transición.

### 16.34 Etapa 7.22: baja lógica y preservación histórica de personas

Se auditaron las cuatro entradas activas que borraban personas directamente:
`AbmPersona`, `AltaPersona`, administración de personal y la tabla de clientes
de `PantallaPrincipal`. Todas ejecutaban `DELETE FROM persona` desde Swing y
dependían de las claves foráneas para evitar pérdida de historial.

La baja fue centralizada en `BajaPersonaDAO` y `BajaPersonaService`. La operación
ahora es lógica y transaccional:

- establece `estado_persona=FALSE`;
- desactiva también los usuarios asociados con `estado_usuario=FALSE`;
- conserva la fila de persona y todas sus referencias como cliente, vendedor,
  propietario, inquilino, comprador, garante o adicional;
- protege expresamente la persona genérica ID 1;
- usa `PreparedStatement`, commit único y rollback ante error.

Los selectores nuevos ya filtran `estado_persona=TRUE`, por lo que una persona
dada de baja deja de ofrecerse para operaciones futuras sin desaparecer de los
comprobantes, contratos, propiedades o movimientos históricos. No se agregó
reactivación automática; ese caso de uso deberá diseñarse explícitamente antes
de volver a habilitar una persona o usuario.

Pruebas:

- `BajaPersonaServiceTest` verifica desactivación de usuario y persona en la
  misma transacción, persona inexistente y protección del ID genérico.
- `BajaPersonaIntegrationTest` audita en modo solo lectura una persona con
  contratos o comprobantes asociados; no ejecuta la baja.
- Las veinticuatro suites unitarias continúan en **OK**.

Resultado: 198 clases de producción y 43 clases de prueba. Compilación JDK 8 e
integración JDBC de solo lectura: **OK**. No se modificaron `.form`, datos,
esquema ni historial. Ninguna prueba ejecutó bajas ni actualizaciones sobre
PostgreSQL.

### 16.35 Etapa 7.23: alta y edición transaccional de personas

Las rutas de alta y edición de clientes de `AbmPersona` y `AltaPersona` fueron
migradas a `PersonaPersistenciaDTO`, `PersonaPersistenciaDAO` y
`PersonaPersistenciaService`.

El alta dejó de comparar `obtenerUltimo` antes y después del insert. Ahora usa
`INSERT ... RETURNING id_persona`, evitando asignar a una persona el ID creado
por otra sesión. Nombre, documento, correo, teléfono y domicilio se envían con
`PreparedStatement`, por lo que apóstrofes y otros caracteres dejan de alterar
el SQL.

La unicidad de documento se revalida dentro de la misma transacción tanto al
crear como al actualizar. La comprobación previa de los formularios se conserva
temporalmente como ayuda visual, pero ya no es la protección definitiva. La
edición comprueba además que se haya actualizado exactamente una persona del
tipo esperado.

Pruebas:

- `PersonaPersistenciaServiceTest` verifica alta con ID retornado, edición,
  documento con apóstrofe, commit y rechazo de duplicados.
- Las veinticinco suites unitarias continúan en **OK**.

Resultado: 202 clases de producción y 44 clases de prueba. Compilación JDK 8:
**OK**. No se modificaron `.form`, datos, esquema ni historial. Esta etapa no
ejecutó escrituras de integración; la persistencia real deberá probarse después
con un fixture temporal y rollback/limpieza en `inmobiliaria_pruebas`.

### 16.36 Etapa 7.24: integración de persistencia de personas

Se agregó `PersonaPersistenciaIntegrationTest` para validar la nueva ruta contra
el esquema instalado. La prueba posee guarda obligatoria de base terminada en
`_pruebas` y realiza el siguiente ciclo controlado:

- selecciona una ciudad real;
- crea una persona temporal con apóstrofe en el nombre;
- verifica el ID retornado y los valores persistidos;
- actualiza la misma fila;
- comprueba que un segundo alta con igual documento sea rechazada;
- elimina exclusivamente el fixture por ID y prefijo reservado.

La primera ejecución detectó correctamente el límite real de 20 caracteres de
`nrodoc_persona`; el insert falló y la transacción hizo rollback. El fixture se
ajustó al límite y la ejecución completa quedó en **OK**, incluida la limpieza.

Resultado: 202 clases de producción y 45 clases de prueba. Compilación JDK 8 e
integración JDBC: **OK**. Las únicas escrituras ocurrieron en
`inmobiliaria_pruebas` sobre una fila temporal eliminada al finalizar. No se
modificaron `.form`, esquema, datos de producción ni historial.

### 16.37 Etapa 7.25: validación desacoplada de documentos

Las validaciones preliminares de documento en `AbmPersona` y `AltaPersona`
dejaron de concatenar el texto ingresado en una consulta SQL. Ambos formularios
delegan ahora en `PersonaPersistenciaService.documentoPerteneceAOtra`, que usa el
mismo DAO parametrizado de la persistencia.

La validación distingue correctamente entre un documento libre, el documento
de la propia persona que se está editando y el documento perteneciente a otra
persona. Esta consulta previa mejora la respuesta visual, pero la revalidación
dentro de `crear` y `actualizar` continúa siendo la protección definitiva frente
a concurrencia.

Resultado: 202 clases de producción y 45 clases de prueba. Compilación JDK 8 y
`PersonaPersistenciaServiceTest`: **OK**. Los formularios ya no contienen SQL
directo de alta, actualización, baja o validación de documento. No se
modificaron `.form`, datos, esquema ni historial.

### 16.38 Etapa 7.26: carga desacoplada de clientes en formularios

La carga de un cliente existente en `AbmPersona` y `AltaPersona` fue migrada a
`PersonaDetalleDTO`, `PersonaDetalleDAO` y `PersonaDetalleService`. La ruta
activa usa `PreparedStatement` y transporta explícitamente los IDs y nombres de
ciudad y provincia.

Se mantiene la firma `seleccionar(String nombre)` por compatibilidad con los
llamadores existentes. Ante nombres repetidos, la selección conserva de forma
determinista el menor ID, igualando la primera fila que devolvía el flujo
anterior pero sin concatenar el nombre en SQL. La implementación previa quedó
privada y sin consumidores durante la transición.

`PersonaDetalleServiceTest` verifica nombre con apóstrofe, DTO e integridad de
la transacción de lectura.

Resultado: 206 clases de producción y 46 clases de prueba. Compilación JDK 8 y
prueba del servicio: **OK**. No se modificaron `.form`, datos, esquema ni
historial. Queda pendiente reemplazar la selección por nombre por una selección
inequívoca por ID en la interfaz.

### 16.39 Etapa 7.27: retiro del acceso JDBC legado en personas

Después de verificar que no existían consumidores, se eliminaron los métodos
privados `seleccionarLegacy` de `AbmPersona` y `AltaPersona`. También se
retiraron sus imports de `SqlMetodo`, `ResultSet`, `SQLException` y
`obtenerUltimo`.

Ambos formularios quedan así completamente libres de acceso SQL directo para
alta, edición, baja, validación y carga. Toda la persistencia activa del módulo
de clientes pasa por DTO, DAO y Service. La compilación completa confirma que
no existían dependencias ocultas sobre los métodos retirados.

Resultado: 206 clases de producción y 46 clases de prueba. Compilación limpia y
JAR con JDK 8: **OK**. No se modificaron `.form`, datos, esquema ni historial.

### 16.40 Etapa 7.28: administración desacoplada de sectores

`AbmSector` dejó de ejecutar SQL directo para listar, crear y eliminar sectores.
La ruta activa utiliza ahora `SectorDTO`, `SectorDAO`, `JdbcSectorDAO` y
`SectorService`, manteniendo sin cambios el formulario de NetBeans y el uso de
`Tripla` requerido por la tabla existente.

El alta usa `PreparedStatement` e `INSERT ... RETURNING`, por lo que ya no
concatena el nombre ingresado ni obtiene el identificador con `MAX(id_sector)`.
La validación de duplicados se repite dentro de la transacción y compara nombres
sin distinguir mayúsculas. También se respeta el límite real de 30 caracteres.

La baja bloquea primero la fila del sector con `FOR UPDATE`, cuenta de forma
explícita los inmuebles que lo referencian y sólo ejecuta el `DELETE` cuando no
existen referencias. Así se conserva el comportamiento funcional anterior sin
depender de interpretar indirectamente el rechazo de una clave foránea. No se
elimina ni altera ningún inmueble ni información histórica.

Pruebas:

- las veintisiete suites unitarias quedaron en **OK**; `SectorServiceTest`
  verifica normalización, commit, rollback por duplicado, protección de sectores
  usados, listado y validación previa a abrir una conexión;
- `SectorIntegrationTest` comparó el listado y las referencias contra el esquema
  realmente instalado en `inmobiliaria_pruebas`: **OK (solo lectura)**.

Resultado: 211 clases de producción y 48 clases de prueba. Compilación JDK 8:
**OK**. No se modificaron `.form`, esquema, datos de producción ni historial; la
integración de esta etapa no ejecutó escrituras.

### 16.41 Etapa 7.29: cambio de credenciales del usuario autenticado

Se inició la migración progresiva del módulo de usuarios por su operación más
aislada: `CambiarUsuarioPropio`. La carga y actualización de la cuenta activa
delegan ahora en `CredencialUsuarioDTO`, `CredencialUsuarioDAO`,
`JdbcCredencialUsuarioDAO` y `CredencialUsuarioService`.

Las consultas usan `PreparedStatement`. La actualización de nombre y contraseña
se ejecuta en una transacción y sólo se confirma cuando la contraseña actual
continúa coincidiendo en la base. Esto evita sobrescribir cambios concurrentes.
También se valida dentro de la transacción que el nuevo nombre no pertenezca a
otro usuario, además de conservar la restricción instalada en PostgreSQL.

Se mantuvo deliberadamente el formato actual de las credenciales para no romper
el login ni las cuentas existentes. La sustitución de contraseñas en texto por
hashes requiere migrar coordinadamente autenticación, altas y edición
administrativa; queda registrada como trabajo posterior y no se realizó de
forma parcial en esta etapa.

Pruebas:

- las veintiocho suites unitarias quedaron en **OK**;
  `CredencialUsuarioServiceTest` cubre lectura, cambio confirmado, usuario
  duplicado, contraseña concurrentemente desactualizada, commit y rollback;
- `CredencialUsuarioIntegrationTest` verificó la lectura parametrizada contra
  el esquema instalado en `inmobiliaria_pruebas`: **OK (solo lectura)**.

Resultado: 216 clases de producción y 50 clases de prueba. No se modificaron
`.form`, esquema, datos de producción ni historial. Quedan pendientes las rutas
administrativas de listado, alta y edición de `AbmPersonal`.

### 16.42 Etapa 7.30: consultas administrativas de personal

Las rutas de lectura de `AbmPersonal` fueron separadas de Swing mediante
`PersonalUsuarioDTO`, `PersonalUsuarioDAO`, `JdbcPersonalUsuarioDAO` y
`PersonalUsuarioService`. La verificación del rol administrativo, el listado de
personal y la carga del registro seleccionado usan ahora `PreparedStatement` y
transacciones JDBC.

El listado conserva los roles visibles del formulario (`Empleado` y `Titular`),
pero ahora exige `estado_persona=TRUE` y `estado_usuario=TRUE`. Esta condición
completa la baja lógica incorporada anteriormente: un empleado desactivado deja
de reaparecer en la grilla sin borrar su persona, usuario ni historial. La carga
por ID aplica las mismas reglas y selecciona determinísticamente el primer
usuario si una instalación antigua contiene más de uno para la misma persona.

La comprobación de permisos continúa aceptando exclusivamente `Titular` y
`Administrador`, e incorpora el estado activo de la persona. Ante un error de
persistencia se deniega el permiso, preservando el criterio seguro del flujo
anterior.

Pruebas:

- las veintinueve suites unitarias quedaron en **OK**;
  `PersonalUsuarioServiceTest` verifica listado, detalle, permisos, commit y
  validación antes de abrir conexiones;
- `PersonalUsuarioIntegrationTest` comparó cantidades, detalle y permisos con
  el esquema real de `inmobiliaria_pruebas`: **OK (solo lectura)**.

Resultado: 221 clases de producción y 52 clases de prueba. No se modificaron
`.form`, esquema, datos de producción ni historial. Permanecen pendientes en
`AbmPersonal` el alta, la edición y la validación de duplicados.

### 16.43 Etapa 7.31: persistencia administrativa de personal

Se completaron las rutas activas de alta, edición y validación de duplicados de
`AbmPersonal` mediante `PersonalUsuarioPersistenciaDTO`,
`PersonalUsuarioPersistenciaDAO`, `JdbcPersonalUsuarioPersistenciaDAO` y
`PersonalUsuarioPersistenciaService`.

El alta de la persona y su usuario se ejecuta ahora en una única transacción.
El ID se obtiene con `INSERT ... RETURNING id_persona`, eliminando la carrera de
concurrencia que producía `obtenerUltimo`. Si falla la creación del usuario, se
hace rollback también de la persona. La edición actualiza ambas tablas dentro de
la misma transacción y rechaza personas o usuarios inactivos.

Nombre, documento, correo, usuario y contraseña se envían mediante
`PreparedStatement`; los apóstrofes dejan de modificar el SQL. La validación de
persona/usuario duplicado se repite dentro de la transacción de alta y la
edición comprueba que el nombre de usuario no pertenezca a otra persona. Se
conservaron los roles `Empleado`/`Titular`, el tipo documental y la ciudad usados
por el formulario legado para no alterar su comportamiento funcional.

Pruebas:

- las treinta suites unitarias quedaron en **OK**;
  `PersonalUsuarioPersistenciaServiceTest` verifica alta atómica, ID retornado,
  rollback si falla el usuario, edición conjunta, duplicados y validación previa
  a la conexión;
- `PersonalUsuarioPersistenciaIntegrationTest` creó y editó una persona y un
  usuario temporales, validó un apóstrofe y el rechazo de duplicados, y eliminó
  exclusivamente el fixture en `finally`: **OK**.

Resultado: 225 clases de producción y 54 clases de prueba. Las únicas escrituras
de integración ocurrieron en `inmobiliaria_pruebas` y fueron limpiadas. No se
modificaron `.form`, esquema, datos de producción ni historial. `AbmPersonal`
queda sin acceso SQL directo en sus rutas activas.

### 16.44 Etapa 7.32: autenticación desacoplada

`PantallaLogin` dejó de construir consultas y actualizaciones dinámicas. La
carga del usuario recordado y el inicio de sesión delegan ahora en
`AutenticacionDAO`, `JdbcAutenticacionDAO` y `AutenticacionService`; los datos de
sesión se transportan mediante `SesionUsuarioDTO`.

Usuario y contraseña se envían con `PreparedStatement`, por lo que caracteres
como apóstrofes ya no alteran la consulta. La autenticación exige tanto usuario
como persona activos, completando la protección de la baja lógica. La
preferencia `recordar_usuario` se actualiza dentro de la misma transacción que
valida la sesión y se revierte si la operación no puede completarse.

El servicio devuelve juntos los IDs, el rol normalizado y los datos del titular
usados por comprobantes. Se retiraron las consultas posteriores y el acceso
directo a `ResultSet` desde Swing. Se mantuvo el formato actual de contraseñas
para conservar compatibilidad; la migración a hashes continúa pendiente de una
etapa coordinada que incluya todos los puntos de alta y cambio de clave.

Pruebas:

- las treinta y una suites unitarias quedaron en **OK**;
  `AutenticacionServiceTest` cubre usuario recordado, login, normalización,
  preferencia transaccional, credenciales inválidas y rollback;
- `AutenticacionIntegrationTest` autenticó un usuario temporal con apóstrofe en
  la clave, comprobó `recordar_usuario`, verificó el rechazo al desactivarlo y
  eliminó el fixture en `finally`: **OK**.

Resultado: 230 clases de producción y 56 clases de prueba. Las únicas escrituras
ocurrieron en `inmobiliaria_pruebas` y fueron limpiadas. No se modificaron
`.form`, esquema, datos de producción ni historial.

### 16.45 Etapa 7.33: núcleo de lectura de inmuebles

Se inició la migración progresiva de `ABMInmuebles` por su núcleo común de
lectura. La carga de datos generales, la comprobación de dirección existente y
la búsqueda del contrato de alquiler vigente delegan ahora en
`InmuebleDetalleDTO`, `InmuebleDetalleDAO`, `JdbcInmuebleDetalleDAO` e
`InmuebleDetalleService`.

Todas las consultas usan `PreparedStatement`. Los valores de alquiler, venta,
dimensión, EMOS, expensas e impuesto municipal se transportan como
`BigDecimal`, evitando introducir nuevas conversiones monetarias con `float` en
la capa desacoplada. Swing conserva temporalmente las conversiones requeridas
por sus controles y por el objeto legado `Inmueble`.

La selección del contrato vigente quedó determinística mediante el menor ID.
La validación de dirección conserva la comparación sin distinguir mayúsculas,
pero deja de concatenar el domicilio. La carga general sigue respetando los
joins y estados existentes; no se modificó ninguna regla comercial.

Pruebas:

- las treinta y dos suites unitarias quedaron en **OK**;
  `InmuebleDetalleServiceTest` cubre importes `BigDecimal`, detalle, contrato,
  dirección con apóstrofe, commit y validación previa a la conexión;
- `InmuebleDetalleIntegrationTest` comparó un inmueble real, sus importes, su
  dirección y su contrato vigente con `inmobiliaria_pruebas`:
  **OK (solo lectura)**.

Resultado: 235 clases de producción y 58 clases de prueba. No se modificaron
`.form`, esquema, datos ni historial. Permanecen pendientes la persistencia
general del inmueble y las lecturas/escrituras específicas de cada subtipo.

### 16.46 Etapa 7.34: persistencia general de inmuebles

La ruta principal de `ABMInmuebles` dejó de delegar el alta y la actualización
general al SQL concatenado de `Objetos.Inmueble`. Ahora utiliza
`InmueblePersistenciaDTO`, `InmueblePersistenciaDAO`,
`JdbcInmueblePersistenciaDAO` e `InmueblePersistenciaService`.

El alta usa `PreparedStatement`, transporta importes mediante `BigDecimal` y
recupera el ID con `INSERT ... RETURNING`, eliminando la comparación insegura de
valores `MAX`. Si falla la fila general, el formulario detiene el proceso y no
intenta insertar detalles con un identificador inválido.

La actualización general y la eliminación de filas de subtipos que fueron
desmarcados se ejecutan en una única transacción. Los nombres de tablas de
subtipo se restringen a una lista cerrada antes de construir el SQL. Se conservó
la regla histórica de estados: un inmueble asociado a un estado `Vigente` no se
marca como no disponible por esta operación, y uno que vuelve desde
`No disponible` recupera su destino comercial.

Pruebas:

- las treinta y tres suites unitarias quedaron en **OK**;
  `InmueblePersistenciaServiceTest` verifica ID retornado, estados, retiro de
  subtipos, conservación de `Vigente`, commit, rollback y validaciones;
- `InmueblePersistenciaIntegrationTest` creó y actualizó un inmueble temporal
  tipo `Terreno` con importes decimales y dirección con apóstrofe, comprobó sus
  valores y eliminó el fixture en `finally`: **OK**.

Resultado: 239 clases de producción y 60 clases de prueba. Las escrituras se
limitaron a `inmobiliaria_pruebas` y fueron limpiadas. No se modificaron `.form`,
esquema, datos de producción ni historial. Los formularios antiguos específicos
de cada subtipo conservan temporalmente la persistencia general heredada hasta
su migración individual.

### 16.47 Etapa 7.35: detalle de casas

La lectura y el guardado del subtipo `Casa` fueron centralizados en `CasaDTO`,
`CasaDAO`, `JdbcCasaDAO` y `CasaService`. Tanto la pestaña integrada de
`ABMInmuebles` como el formulario compatible `ABMCasa` consumen ahora la misma
capa y dejaron de ejecutar SQL directo sobre `inmobiliaria.casa`.

Los metros edificados se transportan con `BigDecimal`; cantidades y opciones se
parametrizan con sus tipos JDBC. El guardado bloquea primero la fila general del
inmueble, intenta actualizar el detalle y, si todavía no existe, lo inserta en
la misma transacción. Esto evita el patrón previo `SELECT` seguido de
`INSERT/UPDATE` y serializa altas concurrentes para un mismo inmueble.

La lectura incluye tanto `observacion_casa` como la observación general para
mantener los dos formatos utilizados históricamente por los formularios. No se
alteraron sus validaciones, controles visuales ni archivos `.form`.

Pruebas:

- las treinta y cuatro suites unitarias quedaron en **OK**;
  `CasaServiceTest` verifica lectura, alta por upsert, actualización, bloqueo,
  commit, rollback y validación previa a conectarse;
- `CasaIntegrationTest` creó un inmueble y su casa temporal, validó importes y
  apóstrofes, actualizó el detalle, volvió a leerlo y eliminó ambas filas en
  `finally`: **OK**.

Resultado: 243 clases de producción y 62 clases de prueba. Las escrituras se
limitaron a `inmobiliaria_pruebas` y fueron limpiadas. No se modificaron esquema,
datos de producción, historial ni formularios NetBeans.

### 16.48 Etapa 7.36: detalle de galpones

La lectura y persistencia de `Galpón` fueron centralizadas en `GalponDTO`,
`GalponDAO`, `JdbcGalponDAO` y `GalponService`. `ABMInmuebles` y `ABMGalpon`
comparten ahora la misma implementación y no ejecutan SQL directo sobre la tabla
`galpon`.

El guardado usa parámetros tipados y un upsert transaccional: bloquea el
inmueble, actualiza el detalle existente o lo inserta si falta. Capacidad,
superficie edificada, baños, oficinas y observaciones se validan antes de abrir
la transacción. Se conservó la observación general que utiliza el formulario
antiguo y `observacion_galpon` utilizada por el formulario integrado.

Las treinta y cinco suites unitarias quedaron en **OK**.
`GalponIntegrationTest` creó un inmueble y galpón temporales, validó alta,
lectura y actualización, y eliminó ambas filas: **OK**.

Resultado: 247 clases de producción y 64 clases de prueba. Las escrituras se
limitaron a `inmobiliaria_pruebas` y fueron limpiadas. No se modificaron `.form`,
esquema, producción ni historial.

### 16.49 Etapa 7.37: detalle de cocheras

La lectura y persistencia del subtipo `Cochera` fueron centralizadas en
`CocheraDTO`, `CocheraDAO`, `JdbcCocheraDAO` y `CocheraService`.
`ABMInmuebles` y `ABMCochera` utilizan ahora esa capa común y dejaron de ejecutar
SQL directo sobre `inmobiliaria.cochera`.

El guardado usa `PreparedStatement` y un upsert transaccional: bloquea primero
la fila general del inmueble, actualiza el detalle existente o lo inserta si
todavía no existe. Capacidad total y techada, baños, oficinas y pisos se validan
como cantidades no negativas antes de abrir la transacción. Se conservaron la
observación específica y la observación general empleadas por los dos
formularios, sin cambiar sus controles ni archivos `.form`.

Las treinta y seis suites unitarias quedaron en **OK**.
`CocheraIntegrationTest` creó un inmueble y una cochera temporales, verificó el
alta, la lectura y la actualización —incluyendo texto con apóstrofe— y eliminó
ambas filas en `finally`: **OK**.

Resultado: 251 clases de producción y 66 clases de prueba. Las escrituras se
limitaron a `inmobiliaria_pruebas` y fueron limpiadas. No se modificaron `.form`,
esquema, datos de producción, historial ni reglas contables.

### 16.50 Etapa 7.38: detalle de departamentos

La lectura y persistencia del subtipo `Departamento` fueron centralizadas en
`DepartamentoDTO`, `DepartamentoDAO`, `JdbcDepartamentoDAO` y
`DepartamentoService`. Tanto `ABMInmuebles` como el formulario compatible
`ABMDepto` consumen ahora esta capa y dejaron de ejecutar SQL directo sobre
`inmobiliaria.departamento`.

Superficie edificada y expensas se transportan con `BigDecimal`. El guardado
utiliza `PreparedStatement`, bloquea la fila general del inmueble y realiza la
actualización o inserción del detalle dentro de una transacción. También valida
las cantidades no negativas y exige el identificador textual del departamento.

Se preservó deliberadamente la diferencia histórica entre formularios:
`ABMDepto` permite modificar expensas, mientras que `ABMInmuebles`, que no
presenta ese campo, conserva el importe ya almacenado en vez de sobrescribirlo.
No se cambiaron controles visuales ni archivos `.form`.

Las treinta y siete suites unitarias quedaron en **OK**.
`DepartamentoIntegrationTest` creó un inmueble y departamento temporales con
decimales y apóstrofe, verificó alta y actualización, confirmó la conservación
de expensas al editar sin ese dato y eliminó ambas filas: **OK**.

Resultado: 255 clases de producción y 68 clases de prueba. Las escrituras se
limitaron a `inmobiliaria_pruebas` y fueron limpiadas. No se modificaron esquema,
datos de producción, historial, reglas contables ni formularios NetBeans.

### 16.51 Etapa 7.39: detalle de locales

La lectura y persistencia del subtipo `Local` fueron centralizadas en
`LocalDTO`, `LocalDAO`, `JdbcLocalDAO` y `LocalService`. `ABMInmuebles` y
`ABMLocal` comparten ahora esa capa y ya no ejecutan SQL directo sobre
`inmobiliaria.local`.

Superficie edificada y expensas se transportan mediante `BigDecimal`. El
guardado utiliza `PreparedStatement`, bloquea el inmueble y ejecuta el upsert del
detalle dentro de una transacción. Se validan importes y cantidades antes de
abrirla, y se parametrizan calefacción, opciones y observaciones.

Se conservó el comportamiento histórico de las expensas: el formulario
específico puede editarlas, mientras que el formulario integrado, que no muestra
ese campo, mantiene el importe almacenado. No se modificaron controles ni
archivos `.form`.

Las treinta y ocho suites unitarias quedaron en **OK**.
`LocalIntegrationTest` creó un inmueble y local temporales, verificó decimales,
texto con apóstrofe, actualización y conservación de expensas, y eliminó ambas
filas: **OK**.

Resultado: 259 clases de producción y 70 clases de prueba. Las escrituras se
limitaron a `inmobiliaria_pruebas` y fueron limpiadas. No se modificaron esquema,
producción, historial, reglas contables ni formularios NetBeans.

### 16.52 Etapa 7.40: detalle de campos

La lectura y persistencia del subtipo `Campo` fueron centralizadas en
`CampoDTO`, `CampoDAO`, `JdbcCampoDAO` y `CampoService`. `ABMInmuebles` y
`ABMCampo` utilizan ahora la misma capa y dejaron de ejecutar SQL directo sobre
`inmobiliaria.campo`.

Las superficies agrícola y ganadera se transportan mediante `BigDecimal`; las
cantidades de galpones, silos, corrales y bretes permanecen enteras. El guardado
usa `PreparedStatement`, bloquea la fila general y realiza el upsert dentro de
una transacción. Tipo, alambrado y observaciones también se parametrizan.

Se mantuvieron las observaciones específica y general que usan respectivamente
el formulario integrado y el formulario compatible. No se modificaron sus
controles ni archivos `.form`.

Las treinta y nueve suites unitarias quedaron en **OK**.
`CampoIntegrationTest` creó un inmueble y campo temporales, verificó superficies
decimales, texto con apóstrofe y actualización, y eliminó ambas filas: **OK**.

Resultado: 263 clases de producción y 72 clases de prueba. Las escrituras se
limitaron a `inmobiliaria_pruebas` y fueron limpiadas. No se modificaron esquema,
producción, historial, reglas contables ni formularios NetBeans.

### 16.53 Etapa 7.41: persistencia compatible y Terreno

La auditoría confirmó que `Terreno` no posee una tabla de detalle ni controles
específicos: se representa exclusivamente como tipo en la fila general de
`inmueble`. Por esa razón no se creó un DAO artificial ni se asumió una tabla a
partir del script de esquema.

Se eliminó, en cambio, la persistencia SQL concatenada que aún conservaba
`Objetos.Inmueble` y que era utilizada por los seis formularios específicos.
Altas y actualizaciones generales pasan ahora por
`InmueblePersistenciaService`, `JdbcInmueblePersistenciaDAO`, parámetros
tipados y transacciones. Los importes se convierten a `BigDecimal` en el límite
de compatibilidad con el objeto heredado.

La actualización compatible se separó de la sincronización explícita de tipos:
editar un detalle desde un formulario antiguo actualiza la fila general sin
eliminar otras filas de subtipo que puedan coexistir. El método público heredado
`acomodarTipos` conserva su firma, pero delega la sincronización segura al
Service y a la lista cerrada de tablas del DAO.

Las treinta y nueve suites unitarias quedaron en **OK**.
`InmueblePersistenciaIntegrationTest` validó nuevamente alta y actualización de
un Terreno temporal con importes decimales y apóstrofe, y eliminó el fixture:
**OK**.

Resultado: 263 clases de producción y 72 clases de prueba. No queda SQL general
directo en `Objetos.Inmueble` ni `ABMInmuebles`; no se modificaron `.form`,
esquema, producción, historial ni reglas contables.

### 16.54 Etapa 7.42: sectores en búsqueda avanzada

La carga del selector de sectores de `BusquedaAvanzada` dejó de ejecutar una
consulta directa y consumir un `ResultSet`. El formulario reutiliza ahora
`SectorService`, `JdbcSectorDAO` y `SectorDTO`, manteniendo la opción histórica
`Indiferente` y el mismo contenido visible.

Esta etapa separó deliberadamente la lectura auxiliar del armado de la búsqueda
avanzada. El filtro principal todavía produce fragmentos SQL dinámicos y deberá
migrarse como una unidad completa a un DTO de criterios y un DAO parametrizado;
no se hicieron sustituciones parciales que pudieran cambiar su semántica.

Las treinta y nueve suites unitarias quedaron en **OK** y
`SectorIntegrationTest` confirmó la lectura contra `inmobiliaria_pruebas` en
modo solo lectura: **OK**.

Resultado: se mantienen 263 clases de producción y 72 clases de prueba. No se
modificaron `.form`, datos, esquema, historial ni reglas contables.

### 16.55 Etapa 7.43: búsqueda avanzada tipada de inmuebles

La ruta activa de búsqueda avanzada dejó de entregar fragmentos de tablas y
condiciones SQL a `PantallaPrincipal`. El formulario construye ahora un
`BusquedaInmuebleCriteriosDTO` con servicios, sector, precio, operador y los
criterios del subtipo seleccionado.

`BusquedaInmuebleService`, `BusquedaInmuebleDAO` y
`JdbcBusquedaInmuebleDAO` ejecutan tanto el listado normal como el avanzado. El
DAO admite únicamente la lista cerrada de subtipos conocidos y enlaza precios,
cantidades, textos, estados y opciones mediante `PreparedStatement`. Los
resultados se transportan como `InmuebleListadoDTO`, sin exponer `ResultSet` a
la interfaz.

Se conservaron los filtros generales por tipo y estado, el filtro visual por
texto de la tabla y todos los criterios históricos de Campo, Casa, Cochera,
Departamento, Galpón y Local. Los métodos antiguos que construyen texto quedan
temporalmente como compatibilidad interna, pero ya no son invocados por esta
ruta.

Las cuarenta suites unitarias quedaron en **OK**.
`BusquedaInmuebleIntegrationTest` verificó el listado y el filtro general contra
`inmobiliaria_pruebas` en modo solo lectura: **OK**.

Resultado: 267 clases de producción y 74 clases de prueba. Se preservaron los
cambios estéticos del usuario en `ListaContratos`, `MisComprobantes` y sus
formularios. No se modificaron datos, esquema, historial ni reglas contables.

### 16.56 Etapa 7.44: retiro del generador SQL avanzado obsoleto

`BusquedaAvanzada` dejó de conservar el método que concatenaba condiciones y
nombres de tablas, así como los getters que exponían esos fragmentos. Los combos
de servicios, destino y tipo de campo almacenan ahora valores semánticos; la
única salida activa del formulario es `BusquedaInmuebleCriteriosDTO`.

Se auditaron también `BuscarBase`, `BuscarCampo`, `BuscarCasa`,
`BuscarCochera`, `BuscarDepartamento`, `BuscarGalpon`, `BuscarLocal` y
`BuscarPrecio`. No tienen consumidores en el sistema actual y solo conservan
sus puntos de entrada independientes. Se mantuvieron sus clases y `.form` para
no romper compatibilidad con NetBeans; no participan en la consulta activa.

Las cuarenta suites unitarias quedaron en **OK** y la integración de búsqueda
parametrizada volvió a pasar contra `inmobiliaria_pruebas` en modo solo lectura.

Resultado: se mantienen 267 clases de producción y 74 clases de prueba. Los
cambios estéticos del usuario permanecen intactos y no se modificaron datos,
esquema, historial ni reglas contables.

### 16.57 Etapa 7.45: listado de clientes del panel principal

El listado activo de clientes de `PantallaPrincipal` dejó de construir una
consulta y entregarla a un helper genérico basado en `ResultSet`. El panel
reutiliza ahora `SelectorPersonaService` y `JdbcSelectorPersonaDAO`.

`PersonaSeleccionDTO` fue ampliado de manera compatible con documento, correo,
teléfono, dirección y localidad. Su constructor anterior continúa disponible,
por lo que los selectores existentes que solo requieren ID y nombre no cambian
de contrato. El DAO obtiene los nuevos campos mediante una consulta
parametrizada y el panel construye la tabla exclusivamente desde DTOs.

Al quedar sin consumidores, se eliminó de `PantallaPrincipal` el método
`construirTablaId`, que aceptaba texto SQL arbitrario. Las cuarenta suites
unitarias quedaron en **OK** y `SelectoresAuxiliaresIntegrationTest` verificó
personas e inmuebles contra `inmobiliaria_pruebas`: **OK**.

Resultado: se mantienen 267 clases de producción y 74 clases de prueba. Los
cambios estéticos del usuario en contratos y comprobantes permanecen intactos;
no se modificaron datos, esquema, historial ni reglas contables.

### 16.58 Etapa 7.46: limpieza JDBC del panel principal

Se retiró de `PantallaPrincipal` la implementación privada
`borrarInmuebleEnTransaccion`, que ya no tenía consumidores desde la migración a
`EliminacionInmuebleService`. También se eliminaron sus imports JDBC y las
variables antiguas que almacenaban tablas y condiciones SQL para listados.

La ruta activa de eliminación no cambió: continúa evaluando dependencias y
protegiendo contratos, comprobantes e historial mediante el Service y su DAO.
No se alteraron reglas de borrado ni comportamiento contable.

Las cuarenta suites unitarias quedaron en **OK**.
`EliminacionInmuebleIntegrationTest` confirmó las protecciones contra
`inmobiliaria_pruebas` en modo solo lectura: **OK**.

Resultado: se mantienen 267 clases de producción y 74 clases de prueba. Los
cambios estéticos del usuario permanecen intactos y no se modificaron datos,
esquema, historial ni formularios NetBeans.

### 16.59 Etapa 7.47: alta transaccional de contratos de venta

El alta activa de `ABMContratoV` dejó de concatenar y ejecutar SQL desde la
interfaz. Se incorporaron `ContratoVentaDTO`, `ContratoVentaDAO`,
`JdbcContratoVentaDAO` y `ContratoVentaService`; el formulario solamente valida
y transforma sus datos antes de invocar al servicio.

Los importes se transportan como `BigDecimal`, la fecha como `LocalDate` y
todas las operaciones del DAO utilizan `PreparedStatement`. El registro del
contrato y el cambio del inmueble a estado `Vendido` se ejecutan ahora en una
única transacción JDBC. El servicio bloquea previamente el inmueble mediante
`FOR UPDATE`, vuelve a comprobar el número de contrato dentro de la transacción
y revierte ambas operaciones ante cualquier error. También se agregó la
validación de fecha vacía en la interfaz sin modificar su archivo `.form`.

Las 41 suites unitarias quedaron en **OK**. La nueva
`ContratoVentaIntegrationTest` creó un inmueble temporal, registró una venta,
verificó su estado y eliminó el fixture exclusivamente en
`inmobiliaria_pruebas`: **OK**.

Resultado: 271 clases de producción y 76 clases de prueba. Se preservaron los
cambios estéticos del usuario en `ListaContratos`, `MisComprobantes` y sus
formularios. No se modificaron el esquema, datos de producción, historial ni
reglas contables.

### 16.60 Etapa 7.48: numeración desacoplada de comprobantes

`Facturacion` dejó de construir y ejecutar directamente la consulta que obtiene
los próximos números de Recibo de Alquiler, Recibo X y Liquidación. Se
incorporaron `NumeracionComprobantesDTO`, `NumeracionComprobantesDAO`,
`JdbcNumeracionComprobantesDAO` y `NumeracionComprobantesService`.

El DAO consulta los tres máximos mediante un único `PreparedStatement` y
mantiene la regla histórica `máximo + 1`, incluido el valor inicial uno cuando
no existen comprobantes. La pantalla recibe únicamente el DTO y conserva el
formato visual existente. Ante un error de lectura mantiene una numeración
inicial segura y registra el problema, sin escribir datos.

Las 42 suites unitarias quedaron en **OK**.
`NumeracionComprobantesIntegrationTest` comparó los tres resultados con
consultas independientes contra `inmobiliaria_pruebas` en modo solo lectura:
**OK**.

Resultado: 275 clases de producción y 78 clases de prueba. No se modificaron
formularios `.form`, datos, esquema, historial ni reglas contables. Los cambios
estéticos del usuario en `ListaContratos` y `MisComprobantes` permanecen
intactos.

### 16.61 Etapa 7.49: preparación desacoplada del recibo de alquiler

La ruta activa `Facturacion.cargarContrato` dejó de consultar directamente el
contrato, el inquilino, el inmueble y sus importes de servicios. Se incorporaron
`DatosPreparacionReciboAlquilerDTO`, `PreparacionReciboAlquilerDTO`,
`PreparacionReciboAlquilerDAO`, `JdbcPreparacionReciboAlquilerDAO` y
`PreparacionReciboAlquilerService`.

El DAO realiza una lectura parametrizada por ID de contrato y transporta fechas
como `LocalDate` e importes como `BigDecimal`. El Service construye los ítems de
alquiler, recargo, expensas, impuesto municipal, EMOS y bonificación anterior.
Se mantuvieron las condiciones y textos históricos: el recargo conserva el
cálculo existente basado en `current_date`, los servicios solo se agregan si su
importe es positivo y el saldo anterior positivo se presenta como
bonificación negativa. No se redefinieron vencimientos ni períodos.

Swing recibe únicamente el DTO preparado y conserva la tabla y sus eventos. La
actualización previa de importes mediante `ReajusteAlquilerService` continúa
ejecutándose antes de la lectura, como en el flujo anterior.

Las 43 suites unitarias quedaron en **OK**.
`PreparacionReciboAlquilerIntegrationTest` comparó contrato, inmueble y cantidad
de ítems con una consulta contable independiente contra
`inmobiliaria_pruebas`, en modo solo lectura: **OK**.

Resultado: 280 clases de producción y 80 clases de prueba. No se modificaron
formularios `.form`, datos, esquema, historial ni reglas contables. Los cambios
estéticos del usuario permanecen intactos.

### 16.62 Etapa 7.50: preparación desacoplada de liquidaciones

La ruta activa `Facturacion.cargarLiquidacion` dejó de ejecutar SQL directo para
cargar el contrato, inmueble, propietario, recibo de origen e ítems. Se
incorporaron `DatosPreparacionLiquidacionDTO`, `PreparacionLiquidacionDTO`,
`PreparacionLiquidacionDAO`, `JdbcPreparacionLiquidacionDAO` y
`PreparacionLiquidacionService`.

El DAO utiliza exclusivamente `PreparedStatement`, transporta importes como
`BigDecimal` y fechas como `LocalDate`. Se conserva la selección histórica del
primer Recibo de Alquiler aprobado, no anulado y todavía no asociado a una
liquidación, ordenado por ID ascendente. Cuando no existe un recibo disponible,
la pantalla mantiene el contrato seleccionado pero deja el origen inválido y el
control existente impide emitir.

El Service copia los ítems del recibo con su fecha de cabecera y agrega
`Administración` con la fecha actual. Para comisión porcentual conserva la base
`primer ítem de alquiler + recargo`; para comisión fija conserva el importe
negativo. No se cambiaron porcentajes, redondeos explícitos ni reglas de
asociación. La emisión continúa revalidando y bloqueando el recibo origen dentro
de la transacción de `LiquidacionService`.

Las 44 suites unitarias quedaron en **OK**.
`PreparacionLiquidacionIntegrationTest` comparó recibo origen, cantidad de ítems
y comisión con consultas independientes contra `inmobiliaria_pruebas`, en modo
solo lectura: **OK**.

Resultado: 285 clases de producción y 82 clases de prueba. No se modificaron
formularios `.form`, datos, esquema, historial ni reglas contables. Los cambios
estéticos del usuario permanecen intactos.

### 16.63 Etapa 7.51: selección desacoplada del cliente de Recibo X

La búsqueda activa de clientes de Recibo X dejó de escapar manualmente el
nombre y concatenarlo en una consulta desde `Facturacion`. Se incorporaron
`ClienteReciboDTO`, `ClienteReciboDAO`, `JdbcClienteReciboDAO` y
`ClienteReciboService`.

El DAO utiliza `PreparedStatement` y conserva la búsqueda exacta sin distinguir
mayúsculas, la exclusión de Titular y Administrador y el límite de dos filas.
El Service devuelve cero, una o dos coincidencias para que la pantalla mantenga
el comportamiento existente: ofrecer el alta cuando no existe, completar los
datos cuando es único y rechazar nombres ambiguos. Con esta migración,
`Facturacion.java` ya no importa `SqlMetodo`, `ResultSet` ni `SQLException`.

Durante la compilación se detectó que el nuevo diseño de `CuentaCorriente`
había reemplazado campos de texto por etiquetas, pero la lógica aún referenciaba
los nombres eliminados. Se adaptó exclusivamente el código Java para utilizar
`lblTipoInmueble`, `lblDireccion`, las etiquetas separadas de propietario e
inquilino y sus documentos. También se actualizó el encabezado de impresión.
El `.form` y su `GroupLayout` no fueron modificados por esta etapa.

Las 45 suites unitarias quedaron en **OK**. `ClienteReciboIntegrationTest`
comparó la cantidad de coincidencias, incluida la búsqueda con distinta
capitalización, contra `inmobiliaria_pruebas` en modo solo lectura: **OK**.

Resultado: 289 clases de producción y 84 clases de prueba. No se modificaron
datos, esquema, historial ni reglas contables. Se preservaron el nuevo diseño
de Cuenta Corriente y los cambios estéticos del usuario en listados.

### 16.64 Etapa 7.52: retiro de la impresión JDBC legacy

`ImpresionComprobante` conservaba seis métodos privados antiguos que repetían
la lectura de comprobantes, personas, ítems y pagos mediante `SqlMetodo` y
`ResultSet`. No tenían consumidores: los métodos públicos activos
`imprimirDB` e `imprimirReciboDB` ya delegaban en
`ImpresionComprobanteService` y `JdbcImpresionComprobanteDAO`.

Se retiraron esos métodos privados, sus campos de estado huérfanos y los imports
JDBC obsoletos. Las rutas públicas, nombres de archivos, carpetas, imágenes,
original/duplicado y composición visual del PDF permanecen sin cambios. La
lectura activa continúa utilizando `PreparedStatement`, `BigDecimal`,
`LocalDate` y DTO inmutables.

Las 45 suites unitarias quedaron en **OK**.
`ImpresionComprobanteIntegrationTest` volvió a comparar cantidades de ítems y
pagos de comprobantes de alquiler y generales contra
`inmobiliaria_pruebas`: **OK**. La generación visual del PDF sigue requiriendo
una prueba manual con escritorio y plantillas disponibles.

Durante esta etapa se detectaron y preservaron cambios del usuario en
`Estadisticas`, `CuentaCorriente`, `ABMContratoA`,
`SeleccionarTipoReajuste` y `ReajusteAlquilerService`. El proyecto completo y
`ReajusteAlquilerServiceTest` compilaron con esas versiones actuales.

Resultado: 290 clases de producción y 84 clases de prueba. No se modificaron
formularios `.form`, datos, esquema, historial ni reglas contables.

### 16.65 Etapa 7.53: permisos desacoplados del panel de datos

`PantallaABMDatos.esTitular` dejó de construir una consulta SQL y consumir un
`ResultSet` desde Swing. El formulario reutiliza ahora
`PersonalUsuarioService.puedeAdministrar`, respaldado por
`JdbcPersonalUsuarioDAO` y un `PreparedStatement` por ID de persona.

Se conserva la regla existente: únicamente una persona activa con tipo
`Titular` o `Administrador` puede abrir la administración de personal. Una
sesión sin persona asociada o un error de consulta se consideran sin permiso,
se registra el problema y no se abre la pantalla. El formulario `.form` no fue
modificado.

Las 45 suites unitarias quedaron en **OK**.
`PersonalUsuarioIntegrationTest` comparó nuevamente el permiso del Service con
una consulta independiente contra `inmobiliaria_pruebas`, en modo solo lectura:
**OK**.

Resultado: se mantienen 290 clases de producción y 84 clases de prueba. Se
preservaron sin sobrescribir los cambios del usuario en `Estadisticas`,
`CuentaCorriente`, `ABMContratoA`, `SeleccionarTipoReajuste`,
`ReajusteAlquilerService`, `ListaContratos` y `MisComprobantes`. No se
modificaron datos, esquema, historial ni reglas contables.

### 16.66 Etapa 7.54: carga desacoplada del combo de sectores

El helper compatible `Datos.Procedimientos.llenarCBSector`, utilizado por el
alta y la edición de inmuebles y por la administración de sectores, dejó de
ejecutar una consulta mediante `SqlMetodo` y `ResultSet`.

La carga reutiliza ahora `SectorService` y `JdbcSectorDAO`. El DAO lee los
sectores mediante `PreparedStatement` y entrega `SectorDTO`; el adaptador de
interfaz continúa agregando objetos `Tripla` al `JComboBox`, por lo que los
formularios existentes mantienen su contrato y no fue necesario modificar
ningún `.form`. Los sectores se presentan con el orden estable ya definido por
el DAO: nombre e ID.

Las 45 suites unitarias quedaron en **OK**. `SectorIntegrationTest` comparó la
cantidad de sectores y sus referencias con consultas independientes contra
`inmobiliaria_pruebas`, en modo solo lectura: **OK**.

Resultado: se mantienen 290 clases de producción y 84 clases de prueba. Se
preservaron todos los archivos protegidos por el usuario y no se modificaron
datos, esquema, historial ni reglas contables.

### 16.67 Etapa 7.55: carga geográfica desacoplada

Los helpers compatibles `llenarCBProvincia`, `llenarCBLocalidad`,
`obtenerLocDeId` y `obtenerProvDeId` dejaron de concatenar identificadores y
de consumir `ResultSet` directamente. Se incorporaron `GeografiaItemDTO`,
`GeografiaDAO`, `JdbcGeografiaDAO` y `GeografiaService`.

El DAO utiliza exclusivamente `PreparedStatement` y consulta el esquema real
de provincias y ciudades. El Service valida los identificadores y ejecuta las
lecturas mediante `JdbcTransactionManager`. `Datos.Procedimientos` conserva
las firmas públicas y continúa entregando objetos `Tripla`, por lo que
`AbmPersona`, `AltaPersona` y `ABMInmuebles` mantienen su contrato sin cambios
en sus formularios `.form`. Las listas incorporan un orden estable por nombre
e ID; la resolución de provincia usa un `JOIN` explícito por sus claves.

Las 46 suites unitarias quedaron en **OK**. `GeografiaIntegrationTest` comparó
provincias, localidades y sus relaciones con consultas independientes contra
`inmobiliaria_pruebas`, con conexión marcada como solo lectura: **OK**.

Resultado: 295 clases de producción y 86 clases de prueba. Se preservaron los
archivos modificados por el usuario y no se modificaron datos, esquema,
historial ni reglas contables.

### 16.68 Etapa 7.56: combo de personas desacoplado

El helper compatible `Datos.Procedimientos.llenarCBPersona`, utilizado para
cargar propietarios en el alta y la edición de inmuebles, dejó de concatenar
el tipo de persona en SQL y de consumir un `ResultSet` desde el adaptador
Swing.

`SelectorPersonaDAO` y `SelectorPersonaService` incorporaron la operación
explícita `findByType` / `listarTodosDelTipo`. `JdbcSelectorPersonaDAO` utiliza
un `PreparedStatement` y conserva deliberadamente la semántica histórica del
combo: incluye todas las personas del tipo solicitado, aun cuando estén
inactivas, y ordena por razón social e ID. La selección activa usada por otros
formularios continúa separada y mantiene sus filtros anteriores.

`Procedimientos` conserva la firma pública y sigue agregando objetos `Tripla`
al `JComboBox`; no fue necesario modificar `ABMInmuebles`, `AbmPersona` ni sus
formularios `.form`.

Las 46 suites unitarias quedaron en **OK**. `ComboPersonaIntegrationTest`
comparó clientes, empleados, titulares y administradores con consultas
independientes contra `inmobiliaria_pruebas`, con conexiones marcadas como solo
lectura: **OK**.

Resultado: se mantienen 295 clases de producción y existen 87 clases de
prueba. Se preservaron los cambios del usuario y no se modificaron datos,
esquema, historial ni reglas contables.

### 16.69 Etapa 7.57: sectores compartidos en buscadores específicos

Los diálogos legacy `BuscarBase`, `BuscarCasa`, `BuscarCampo`,
`BuscarCochera`, `BuscarDepartamento`, `BuscarGalpon` y `BuscarLocal` dejaron
de repetir la consulta directa de sectores mediante `SqlMetodo` y `ResultSet`.
Sus métodos privados compatibles delegan ahora en
`Datos.Procedimientos.llenarCBSector`, respaldado por `SectorService` y
`JdbcSectorDAO`.

Cada diálogo conserva la opción inicial `Indiferente`, con ID cero, y mantiene
el índice seleccionado esperado por la construcción de filtros. Los sectores
reales utilizan el orden estable por nombre e ID definido en el DAO. No se
alteraron los generadores legacy de condiciones ni ningún formulario `.form`.

Las 46 suites unitarias quedaron en **OK**. `SectorIntegrationTest` volvió a
comparar sectores y referencias con consultas independientes contra
`inmobiliaria_pruebas`, en modo solo lectura: **OK**. La compilación incluyó
los siete diálogos modificados.

Resultado: se mantienen 295 clases de producción y 87 clases de prueba. No se
modificaron datos, esquema, historial ni reglas contables. El helper dinámico
`obtenerUltimo` no se modificó porque sólo participa del camino contable
legacy de `LogicaFactura`; su reemplazo debe hacerse junto con la transacción
completa y no como un cambio aislado basado en `MAX(id)`.

### 16.70 Etapa 7.58: limpieza JDBC residual en vistas migradas

`BuscarPrecio`, `Anulados` y `PresentacionServicios` conservaban imports de
`SqlMetodo`, `ResultSet` y `SQLException` aunque sus implementaciones activas
ya no ejecutaban SQL directo. Se retiraron exclusivamente esos imports
huérfanos.

No se alteraron métodos, eventos, modelos de tabla ni formularios `.form`.
`Anulados` continúa utilizando `ListadoComprobanteService`, mientras que
`PresentacionServicios` conserva `ServicioComprobanteService`; por lo tanto,
el acceso efectivo permanece concentrado en sus DAO con
`PreparedStatement` y transacciones JDBC.

Las 46 suites unitarias quedaron en **OK**. La compilación completa incluyó
las tres vistas modificadas y `ListadoComprobanteIntegrationTest` volvió a
comparar los listados con consultas independientes contra
`inmobiliaria_pruebas`: **OK**. No se ejecutó la integración que alterna
estados de servicios porque esta etapa no cambió esa lógica y la limpieza era
estrictamente estructural.

Resultado: se mantienen 295 clases de producción y 87 clases de prueba. Se
preservaron los archivos protegidos por el usuario y no se modificaron datos,
esquema, historial ni reglas contables.

### 16.71 Etapa 7.59: retiro del reajuste comentado obsoleto

`Datos.Procedimientos` conservaba un bloque completamente comentado que
calculaba reajustes con `float`, concatenaba actualizaciones SQL y avanzaba
fechas fuera de una transacción. El bloque no era compilado ni tenía
consumidores y fue retirado para evitar que se confunda con la implementación
vigente basada en `ReajusteAlquilerService`, historial confirmado,
`BigDecimal`, `LocalDate` y transacciones JDBC.

También se retiró de `ABMInmuebles` el import huérfano de `SqlMetodo`; la clase
ya utiliza los Services y helpers migrados para sus operaciones activas. No se
modificaron métodos ejecutables, reglas de reajuste ni formularios `.form`. El
bloque comentado de categorías ajeno al dominio inmobiliario en
`CambiarUsuarioPropio` se dejó intacto al detectar diferencias de formato y no
ser necesario para esta etapa.

Las 46 suites unitarias, incluida `ReajusteAlquilerServiceTest`, quedaron en
**OK**. No se requirió acceso a PostgreSQL porque el cambio elimina únicamente
código no compilado y un import sin uso.

Resultado: se mantienen 295 clases de producción y 87 clases de prueba. No se
modificaron datos, esquema, historial ni comportamientos contables.

### 16.72 Etapa 7.60: eliminación transaccional y conservadora de contratos

Los métodos de eliminación de alquiler y venta en `ListaContratos` dejaron de
concatenar consultas y ejecutar borrados independientes desde Swing. Se
incorporaron `EvaluacionEliminacionContratoDTO`, `EliminacionContratoDAO`,
`JdbcEliminacionContratoDAO` y `EliminacionContratoService`.

La evaluación bloquea el contrato por número mediante `FOR UPDATE` y cuenta
sus relaciones usando `PreparedStatement`. Toda eliminación permitida agrupa
relaciones y contrato en una única transacción; si una operación no afecta la
fila esperada se ejecuta rollback.

La política es deliberadamente conservadora para no destruir historia:

- un alquiler con cualquier comprobante o registro de `importealquiler` no se
  puede borrar físicamente;
- una venta con estado `Realizado` se conserva siempre como historial;
- sólo registros no consolidados y sin historia pueden eliminarse junto con
  sus garantes e inquilinos adicionales;
- la etapa no cambia el estado del inmueble asociado, porque esa transición
  comercial requiere una regla independiente y no debe inferirse durante un
  borrado.

`ListaContratos.java` fue modificado únicamente en la construcción del Service
y los dos métodos privados de eliminación. Su diseño, estilos, tablas, eventos
y archivo `.form` permanecen intactos.

Las 47 suites unitarias quedaron en **OK**.
`EliminacionContratoIntegrationTest` verificó conteos de comprobantes,
importes, garantes e inquilinos adicionales contra consultas independientes en
`inmobiliaria_pruebas`. La prueba abrió una transacción, evaluó con bloqueo y
ejecutó rollback: **OK, sin borrados**.

Resultado: 300 clases de producción y 89 clases de prueba. No se modificaron
datos, esquema ni historial contable.

### 16.73 Etapa 7.61: adaptación transaccional de `LogicaFactura`

La clase legacy `Facturacion.LogicaFactura` no tenía consumidores dentro del
repositorio, pero conservaba tres métodos públicos que podían ser utilizados
por integraciones externas. En lugar de eliminarla, se mantuvieron su
constructor y las entradas `guardarFactura`, `guardarRecibo` y
`guardarLiquidacion` como fachada compatible.

La fachada ya no construye ni ejecuta SQL. Cada entrada convierte el modelo
legacy `Objetos.Comprobante` a los DTO modernos y delega respectivamente en
`ReciboAlquilerService`, `ReciboGeneralService` y `LiquidacionService`. De este
modo, cabecera, ítems, pagos, servicios, asociación de liquidación, saldo y
avance de período se ejecutan dentro de las transacciones ya verificadas.

Se incorporaron `LegacyComprobanteMapper` y `LegacyFacturacionException`. El
mapper convierte importes a `BigDecimal` usando la representación decimal del
`float` legacy, fechas a `LocalDate` y las posiciones históricas de `Tripla` a
DTO tipados. La excepción runtime permite conservar las firmas públicas
anteriores y deja disponible la causa original cuando una transacción falla.

Con este cambio se retiraron de `LogicaFactura` las trece escrituras SQL
concatenadas, la recuperación insegura mediante `MAX(id)` y las conversiones
monetarias con `Float.valueOf`. El identificador generado ahora proviene del
`INSERT ... RETURNING` ejecutado por cada DAO y sólo se asigna al comprobante
legacy después del commit exitoso.

Las 48 suites unitarias quedaron en **OK**. La nueva
`LegacyComprobanteMapperTest` verificó importes sin deriva binaria, fechas,
pagos, servicios y recibo origen. Los Services y DAO no fueron modificados y
ya conservan sus pruebas transaccionales e integraciones PostgreSQL; esta etapa
no requirió escribir en la base de pruebas.

Resultado: 302 clases de producción y 90 clases de prueba. No se modificaron
formularios `.form`, datos, esquema, historial ni reglas contables.

### 16.74 Etapa 7.62: identidad de personas preservada por ID

Se corrigieron dos rutas que recibían una selección inequívoca con ID pero
descartaban ese identificador y volvían a consultar por razón social.

`PersonaDetalleDAO` y `PersonaDetalleService` incorporaron búsqueda de cliente
activo por ID mediante `PreparedStatement`. `AbmPersona` mantiene
`mostrar(String)` para altas y compatibilidad, y agrega `mostrar(int)` para
edición inequívoca. El doble clic en la tabla de clientes de
`PantallaPrincipal` extrae ahora el ID del `Tripla` que la tabla ya almacenaba,
sin cambiar columnas, renderizado ni modelo visual.

`ClienteReciboDAO` y `ClienteReciboService` incorporaron `findById` y
`buscarPorId`. Cuando el usuario elige un cliente desde `ElegirCliente`,
`Facturacion` conserva el ID seleccionado y carga directamente ese registro.
La escritura manual del nombre mantiene la búsqueda exacta anterior y sigue
rechazando homónimos para evitar asignaciones implícitas.

Se conservaron las firmas legacy por nombre y no se modificó ningún archivo
`.form`. Los cambios en `PantallaPrincipal`, `AbmPersona` y `Facturacion`
fueron localizados en las llamadas y adaptadores de selección.

Las 48 suites unitarias quedaron en **OK**. Las nuevas
`PersonaDetallePorIdIntegrationTest` y `ClienteReciboPorIdIntegrationTest`
compararon ID, nombre y documento con consultas independientes contra
`inmobiliaria_pruebas`, en modo solo lectura: **OK**.

Resultado: se mantienen 302 clases de producción y existen 92 clases de
prueba. No se modificaron datos, esquema, historial ni reglas contables.
