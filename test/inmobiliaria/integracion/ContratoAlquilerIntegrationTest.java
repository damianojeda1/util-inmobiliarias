package inmobiliaria.integracion;

import inmobiliaria.contrato.dao.JdbcContratoAlquilerDAO;
import inmobiliaria.contrato.dto.ContratoAlquilerActualizarDTO;
import inmobiliaria.contrato.dto.ContratoAlquilerEdicionDTO;
import inmobiliaria.contrato.dto.PreparacionAltaContratoDTO;
import inmobiliaria.contrato.dto.ContratoAlquilerGuardarDTO;
import inmobiliaria.contrato.service.ContratoAlquilerException;
import inmobiliaria.contrato.service.ContratoAlquilerService;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.facturacion.dao.JdbcReciboAlquilerDAO;
import inmobiliaria.facturacion.dao.JdbcLiquidacionDAO;
import inmobiliaria.facturacion.dao.JdbcReciboGeneralDAO;
import inmobiliaria.facturacion.dao.jdbc.JdbcAnulacionComprobanteDAO;
import inmobiliaria.facturacion.dto.ItemComprobanteDTO;
import inmobiliaria.facturacion.dto.LiquidacionDTO;
import inmobiliaria.facturacion.dto.PagoComprobanteDTO;
import inmobiliaria.facturacion.dto.ReciboAlquilerDTO;
import inmobiliaria.facturacion.dto.ReciboGeneralDTO;
import inmobiliaria.facturacion.dto.ServicioComprobanteDTO;
import inmobiliaria.facturacion.service.FacturacionException;
import inmobiliaria.facturacion.service.LiquidacionService;
import inmobiliaria.facturacion.service.ReciboAlquilerService;
import inmobiliaria.facturacion.service.ReciboGeneralService;
import inmobiliaria.facturacion.service.AnulacionComprobanteService;
import inmobiliaria.reajuste.dao.JdbcReajusteAlquilerDAO;
import inmobiliaria.reajuste.dto.PropuestaReajusteDTO;
import inmobiliaria.reajuste.dto.ReajusteConfirmadoDTO;
import inmobiliaria.reajuste.service.ReajusteAlquilerService;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Prueba destructiva controlada: solo admite una base cuyo nombre termine en _pruebas. */
public final class ContratoAlquilerIntegrationTest {

    private ContratoAlquilerIntegrationTest() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("Uso: <jdbc-url> <usuario>");
        final String password = new BufferedReader(new InputStreamReader(System.in)).readLine();
        Class.forName("org.postgresql.Driver");
        ConnectionProvider provider = new ConnectionProvider() {
            @Override public Connection getConnection() throws SQLException {
                Connection connection = DriverManager.getConnection(args[0], args[1], password);
                assertTestDatabase(connection);
                return connection;
            }
            @Override public boolean closeAfterUse() { return true; }
        };

        Fixture fixture;
        try (Connection connection = provider.getConnection()) {
            fixture = loadFixture(connection);
        }

        ContratoAlquilerService service = new ContratoAlquilerService(
                new JdbcContratoAlquilerDAO(), new JdbcTransactionManager(provider));
        ReajusteAlquilerService reajusteService = new ReajusteAlquilerService(
                new JdbcReajusteAlquilerDAO(), new JdbcTransactionManager(provider));
        ReciboAlquilerService receiptService = new ReciboAlquilerService(
                new JdbcReciboAlquilerDAO(), new JdbcTransactionManager(provider));
        LiquidacionService liquidationService = new LiquidacionService(
                new JdbcLiquidacionDAO(), new JdbcTransactionManager(provider));
        ReciboGeneralService generalReceiptService = new ReciboGeneralService(
                new JdbcReciboGeneralDAO(), new JdbcTransactionManager(provider));
        AnulacionComprobanteService annulmentService = new AnulacionComprobanteService(
                new JdbcAnulacionComprobanteDAO(), new JdbcTransactionManager(provider));
        PreparacionAltaContratoDTO defaults = service.prepararAlta(fixture.property);
        try (Connection connection = provider.getConnection()) {
            assertEquals(0, defaults.getValorAlquiler().compareTo(new BigDecimal(text(connection,
                    "SELECT valoralquiler_inmueble::text FROM inmobiliaria.inmueble WHERE id_inmueble = ?",
                    fixture.property))), "valor sugerido inmueble");
            assertEquals(nextContractNumber(connection), defaults.getProximoNumeroSugerido(),
                    "numero contrato sugerido");
        }
        testCommittedCreate(provider, service, reajusteService, receiptService,
                liquidationService, annulmentService, fixture);
        testRollbackOnLastDetail(provider, service, fixture);
        testGeneralReceipt(provider, generalReceiptService, annulmentService, fixture);
        System.out.println("ContratoAlquilerIntegrationTest: OK");
    }

    private static void testCommittedCreate(ConnectionProvider provider,
            ContratoAlquilerService service, ReajusteAlquilerService reajusteService,
            ReciboAlquilerService receiptService, LiquidacionService liquidationService,
            AnulacionComprobanteService annulmentService, Fixture f) throws Exception {
        int idContrato = -1;
        try {
            idContrato = service.crear(contract(f.number, f, f.additionalPerson));
            try (Connection connection = provider.getConnection()) {
                assertEquals(1, count(connection, "SELECT COUNT(*) FROM inmobiliaria.contratoalquiler WHERE id_contratoalquiler = ?", idContrato), "contrato");
                assertEquals(1, count(connection, "SELECT COUNT(*) FROM inmobiliaria.garantea WHERE id_contrato_garantea = ?", idContrato), "garante");
                assertEquals(1, count(connection, "SELECT COUNT(*) FROM inmobiliaria.inquilinosadicionales WHERE id_contratoalquiler_inquilinosadicionales = ?", idContrato), "adicional");
                assertEquals(1, count(connection, "SELECT COUNT(*) FROM inmobiliaria.importealquiler WHERE id_contratoalquiler_importealquiler = ?", idContrato), "importe inicial");
                assertEquals(0, new BigDecimal("1234.56").compareTo(new BigDecimal(text(connection,
                        "SELECT valoralquiler_inmueble::text FROM inmobiliaria.inmueble WHERE id_inmueble = ?",
                        f.property))), "precio de alquiler del inmueble");
            }
            ContratoAlquilerEdicionDTO edit = service.obtenerEdicionPorId(idContrato);
            assertEquals(f.number, edit.getNumeroContrato(), "numero cargado para edicion");
            assertEquals(new BigDecimal("1234.56"), edit.getMontoInicial(),
                    "monto exacto para edicion");
            assertEquals(1, edit.getGarantes().size(), "garantes para edicion");
            assertEquals(1, edit.getInquilinosAdicionales().size(),
                    "adicionales para edicion");
            List<PropuestaReajusteDTO> propuestas = reajusteService.proponer(idContrato);
            assertEquals(2, propuestas.size(), "reajustes pendientes");
            reajusteService.aplicar(idContrato, Arrays.asList(
                    new ReajusteConfirmadoDTO(propuestas.get(0).getFechaVigencia(),
                            propuestas.get(0).getProximoAjuste(), new BigDecimal("1400.00")),
                    new ReajusteConfirmadoDTO(propuestas.get(1).getFechaVigencia(),
                            propuestas.get(1).getProximoAjuste(), new BigDecimal("1550.00"))));
            try (Connection connection = provider.getConnection()) {
                assertEquals(3, count(connection,
                        "SELECT COUNT(*) FROM inmobiliaria.importealquiler WHERE id_contratoalquiler_importealquiler = ?",
                        idContrato), "serie historica");
                assertEquals("1550.00", text(connection,
                        "SELECT montoactual_contratoalquiler::numeric(20,2)::text FROM inmobiliaria.contratoalquiler WHERE id_contratoalquiler = ?",
                        idContrato), "monto actual");
                assertEquals("2027-01-01", text(connection,
                        "SELECT fecha_importealquiler::text FROM inmobiliaria.importealquiler WHERE id_contratoalquiler_importealquiler = ? ORDER BY fecha_importealquiler DESC LIMIT 1",
                        idContrato), "fecha efectiva final");
            }
            service.actualizar(update(idContrato, f, LocalDate.of(2026, 1, 1)));
            try (Connection connection = provider.getConnection()) {
                assertEquals("EDITADO EN PRUEBA", text(connection,
                        "SELECT observacion_contratoalquiler FROM inmobiliaria.contratoalquiler WHERE id_contratoalquiler = ?",
                        idContrato), "observacion editada");
                assertEquals(3, count(connection,
                        "SELECT COUNT(*) FROM inmobiliaria.importealquiler WHERE id_contratoalquiler_importealquiler = ?",
                        idContrato), "historial preservado");
                assertEquals(1, count(connection,
                        "SELECT COUNT(*) FROM inmobiliaria.inquilinosadicionales WHERE id_contratoalquiler_inquilinosadicionales = ?",
                        idContrato), "adicional sincronizado");
            }
            try {
                service.actualizar(update(idContrato, f, LocalDate.of(2026, 2, 1)));
                throw new AssertionError("Se esperaba bloqueo de fecha historica");
            } catch (ContratoAlquilerException expected) {
                try (Connection connection = provider.getConnection()) {
                    assertEquals("2026-01-01", text(connection,
                            "SELECT fecha_contratoalquiler::text FROM inmobiliaria.contratoalquiler WHERE id_contratoalquiler = ?",
                            idContrato), "fecha historica preservada");
                }
            }
            testReceiptIssue(provider, receiptService, liquidationService, annulmentService,
                    idContrato, f);
        } finally {
            if (idContrato > 0) cleanup(provider, idContrato, f);
        }
    }

    private static void testReceiptIssue(ConnectionProvider provider,
            ReciboAlquilerService service, LiquidacionService liquidationService,
            AnulacionComprobanteService annulmentService, int idContract, Fixture f)
            throws Exception {
        int number;
        try (Connection connection = provider.getConnection()) {
            number = nextReceiptNumber(connection);
        }
        int idReceipt = service.emitir(receipt(number, idContract, f.guarantor, 3));
        try (Connection connection = provider.getConnection()) {
            assertEquals(1, count(connection,
                    "SELECT COUNT(*) FROM inmobiliaria.comprobantealquiler WHERE id_comprobantealquiler = ?",
                    idReceipt), "cabecera recibo");
            assertEquals(2, count(connection,
                    "SELECT COUNT(*) FROM inmobiliaria.item WHERE id_comprobantealquiler_item = ?",
                    idReceipt), "items recibo");
            assertEquals(1, count(connection,
                    "SELECT COUNT(*) FROM inmobiliaria.pagoalquiler WHERE id_comprobantealquiler_pagoalquiler = ?",
                    idReceipt), "pago recibo");
            assertEquals(3, count(connection,
                    "SELECT COUNT(*) FROM inmobiliaria.serviciocomprobante WHERE id_comprobante_serviciocomprobante = ?",
                    idReceipt), "servicios recibo");
            assertEquals("2027-02-01", text(connection,
                    "SELECT proximocobro_contratoalquiler::text FROM inmobiliaria.contratoalquiler WHERE id_contratoalquiler = ?",
                    idContract), "avance mensual");
        }

        try {
            service.emitir(receipt(number + 1, idContract, f.guarantor, Integer.MAX_VALUE));
            throw new AssertionError("Se esperaba rollback por FK de servicio");
        } catch (FacturacionException expected) {
            try (Connection connection = provider.getConnection()) {
                assertEquals(0, count(connection,
                        "SELECT COUNT(*) FROM inmobiliaria.comprobantealquiler WHERE nro_comprobantealquiler = ? AND tipo_comprobantealquiler='Recibo de Alquiler'",
                        number + 1), "rollback cabecera recibo");
                assertEquals("2027-02-01", text(connection,
                        "SELECT proximocobro_contratoalquiler::text FROM inmobiliaria.contratoalquiler WHERE id_contratoalquiler = ?",
                        idContract), "rollback periodo");
            }
        }
        testLiquidation(provider, liquidationService, annulmentService, idContract,
                f.guarantor, idReceipt);
    }

    private static void testLiquidation(ConnectionProvider provider, LiquidacionService service,
            AnulacionComprobanteService annulmentService, int idContract, int seller,
            int idReceipt) throws Exception {
        int number;
        try (Connection connection = provider.getConnection()) {
            number = nextLiquidationNumber(connection);
        }
        int idLiquidation = service.emitir(liquidation(number, idContract, seller, idReceipt));
        try (Connection connection = provider.getConnection()) {
            assertEquals(Integer.toString(idLiquidation), text(connection,
                    "SELECT id_comprobante_liquidacion::text FROM inmobiliaria.comprobantealquiler WHERE id_comprobantealquiler = ?",
                    idReceipt), "asociacion liquidacion");
            assertEquals(2, count(connection,
                    "SELECT COUNT(*) FROM inmobiliaria.item WHERE id_comprobantealquiler_item = ?",
                    idLiquidation), "items liquidacion");
            assertEquals(1, count(connection,
                    "SELECT COUNT(*) FROM inmobiliaria.pagoalquiler WHERE id_comprobantealquiler_pagoalquiler = ?",
                    idLiquidation), "pago liquidacion");
        }
        try {
            service.emitir(liquidation(number + 1, idContract, seller, idReceipt));
            throw new AssertionError("Se esperaba rechazo de recibo ya liquidado");
        } catch (FacturacionException expected) {
            try (Connection connection = provider.getConnection()) {
                assertEquals(0, count(connection,
                        "SELECT COUNT(*) FROM inmobiliaria.comprobantealquiler WHERE nro_comprobantealquiler = ? AND tipo_comprobantealquiler='Liquidacion'",
                        number + 1), "sin liquidacion huerfana");
            }
        }
        annulmentService.anularLiquidacion(idLiquidation);
        try (Connection connection = provider.getConnection()) {
            assertEquals("Anulado", text(connection,
                    "SELECT estado_comprobantealquiler FROM inmobiliaria.comprobantealquiler WHERE id_comprobantealquiler = ?",
                    idLiquidation), "estado liquidacion anulada");
            assertEquals("0", text(connection,
                    "SELECT COALESCE(id_comprobante_liquidacion, 0)::text FROM inmobiliaria.comprobantealquiler WHERE id_comprobantealquiler = ?",
                    idReceipt), "recibo desvinculado");
        }
        annulmentService.anularReciboAlquiler(idReceipt);
        try (Connection connection = provider.getConnection()) {
            assertEquals("Anulado", text(connection,
                    "SELECT estado_comprobantealquiler FROM inmobiliaria.comprobantealquiler WHERE id_comprobantealquiler = ?",
                    idReceipt), "estado recibo anulado");
            assertEquals("2027-01-01", text(connection,
                    "SELECT proximocobro_contratoalquiler::text FROM inmobiliaria.contratoalquiler WHERE id_contratoalquiler = ?",
                    idContract), "retroceso mensual");
        }
    }

    private static LiquidacionDTO liquidation(int number, int idContract, int seller,
            int idReceipt) {
        return new LiquidacionDTO(number, LocalDate.of(2027, 1, 6), new BigDecimal("90.00"),
                idContract, seller, idReceipt, "LIQUIDACION AUTOMATICA",
                Arrays.asList(
                        new ItemComprobanteDTO("Alquiler de prueba", LocalDate.of(2027, 1, 1),
                                new BigDecimal("100.00")),
                        new ItemComprobanteDTO("Administracion", LocalDate.of(2027, 1, 1),
                                new BigDecimal("-10.00"))),
                Collections.singletonList(new PagoComprobanteDTO("Efectivo",
                        new BigDecimal("90.00"))));
    }

    private static void testGeneralReceipt(ConnectionProvider provider,
            ReciboGeneralService service, AnulacionComprobanteService annulmentService,
            Fixture f) throws Exception {
        int number;
        try (Connection connection = provider.getConnection()) {
            number = nextGeneralReceiptNumber(connection);
        }
        int idReceipt = -1;
        try {
            idReceipt = service.emitir(generalReceipt(number, f.tenant, f.guarantor));
            try (Connection connection = provider.getConnection()) {
                assertEquals(1, count(connection,
                        "SELECT COUNT(*) FROM inmobiliaria.comprobante WHERE id_comprobante = ?",
                        idReceipt), "cabecera Recibo X");
                assertEquals(2, count(connection,
                        "SELECT COUNT(*) FROM inmobiliaria.pago WHERE id_comprobante_pago = ?",
                        idReceipt), "pagos Recibo X");
            }
            try {
                service.emitir(generalReceipt(number + 1, Integer.MAX_VALUE, f.guarantor));
                throw new AssertionError("Se esperaba rollback por cliente invalido");
            } catch (FacturacionException expected) {
                try (Connection connection = provider.getConnection()) {
                    assertEquals(0, count(connection,
                            "SELECT COUNT(*) FROM inmobiliaria.comprobante WHERE nro_comprobante = ? AND tipo_comprobante='Recibo X'",
                            number + 1), "rollback Recibo X");
                }
            }
            annulmentService.anularReciboGeneral(idReceipt);
            try (Connection connection = provider.getConnection()) {
                assertEquals("Anulado", text(connection,
                        "SELECT estado_comprobante FROM inmobiliaria.comprobante WHERE id_comprobante = ?",
                        idReceipt), "estado Recibo X anulado");
            }
        } finally {
            if (idReceipt > 0) {
                try (Connection connection = provider.getConnection()) {
                    execute(connection, "DELETE FROM inmobiliaria.comprobante WHERE id_comprobante = ?",
                            idReceipt);
                }
            }
        }
    }

    private static ReciboGeneralDTO generalReceipt(int number, int client, int seller) {
        return new ReciboGeneralDTO(number, LocalDate.of(2027, 1, 7),
                new BigDecimal("100.00"), client, seller, "RECIBO X AUTOMATICO",
                Arrays.asList(new PagoComprobanteDTO("Efectivo", new BigDecimal("60.00")),
                        new PagoComprobanteDTO("Cheque", new BigDecimal("40.00"))));
    }

    private static ReciboAlquilerDTO receipt(int number, int idContract, int seller,
            int thirdServiceId) {
        return new ReciboAlquilerDTO(number, LocalDate.of(2027, 1, 5),
                new BigDecimal("100.00"), idContract, seller, "PRUEBA AUTOMATICA",
                Arrays.asList(
                        new ItemComprobanteDTO("Alquiler de prueba", LocalDate.of(2027, 1, 1),
                                new BigDecimal("120.00")),
                        new ItemComprobanteDTO("Bonificacion saldo anterior", LocalDate.of(2027, 1, 1),
                                new BigDecimal("-20.00"))),
                Collections.singletonList(new PagoComprobanteDTO("Efectivo", new BigDecimal("100.00"))),
                Arrays.asList(new ServicioComprobanteDTO(1, 1),
                        new ServicioComprobanteDTO(2, 0),
                        new ServicioComprobanteDTO(thirdServiceId, 1)));
    }

    private static ContratoAlquilerActualizarDTO update(int idContrato, Fixture f, LocalDate start) {
        return new ContratoAlquilerActualizarDTO(idContrato, "Vigente", 12,
                new BigDecimal("1234.56"), new BigDecimal("2.00"),
                new BigDecimal("12.00"), 4, new BigDecimal("6.00"),
                new BigDecimal("600.00"), start, LocalDate.of(2027, 2, 1),
                "EDITADO EN PRUEBA", 1, 2, f.tenant,
                Collections.singletonList(f.guarantor),
                Collections.singletonList(f.additionalPerson));
    }

    private static void testRollbackOnLastDetail(ConnectionProvider provider,
            ContratoAlquilerService service, Fixture f) throws Exception {
        int failedNumber = f.number + 1;
        try {
            service.crear(contract(failedNumber, f, Integer.MAX_VALUE));
            throw new AssertionError("Se esperaba un fallo de FK");
        } catch (ContratoAlquilerException expected) {
            try (Connection connection = provider.getConnection()) {
                assertEquals(0, count(connection, "SELECT COUNT(*) FROM inmobiliaria.contratoalquiler WHERE nro_contratoalquiler = ?", failedNumber), "rollback contrato");
                assertEquals(f.originalPropertyState, propertyState(connection, f.property), "rollback inmueble");
            }
        }
    }

    private static ContratoAlquilerGuardarDTO contract(int number, Fixture f, int additionalPerson) {
        return new ContratoAlquilerGuardarDTO(number, "PRUEBA AUTOMATICA - BORRAR", "Vigente", 10,
                new BigDecimal("1234.56"), new BigDecimal("1.00"), new BigDecimal("10.00"),
                6, new BigDecimal("5.00"), LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1), f.property, f.tenant,
                new BigDecimal("500.00"), LocalDate.of(2027, 1, 1), 1, 1,
                Collections.singletonList(f.guarantor), Collections.singletonList(additionalPerson));
    }

    private static Fixture loadFixture(Connection connection) throws SQLException {
        int property;
        String state;
        BigDecimal originalRent;
        String propertySql = "SELECT i.id_inmueble, i.estado_inmueble, i.valoralquiler_inmueble FROM inmobiliaria.inmueble i "
                + "WHERE NOT EXISTS (SELECT 1 FROM inmobiliaria.contratoalquiler c "
                + "WHERE c.id_inmueble_contratoalquiler=i.id_inmueble "
                + "AND TRIM(c.estado_contratoalquiler)='Vigente') ORDER BY i.id_inmueble LIMIT 1";
        try (Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery(propertySql)) {
            if (!result.next()) throw new SQLException("No hay inmueble disponible para la prueba");
            property = result.getInt(1);
            state = result.getString(2);
            originalRent = result.getBigDecimal(3);
        }
        int[] people = new int[3];
        try (Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery("SELECT id_persona FROM inmobiliaria.persona ORDER BY id_persona LIMIT 3")) {
            for (int i = 0; i < people.length; i++) {
                if (!result.next()) throw new SQLException("No hay tres personas para la prueba");
                people[i] = result.getInt(1);
            }
        }
        int number;
        try (Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery("SELECT COALESCE(MAX(nro_contratoalquiler),0)+10000 FROM inmobiliaria.contratoalquiler")) {
            result.next();
            number = result.getInt(1);
        }
        return new Fixture(property, state, originalRent, people[0], people[1], people[2], number);
    }

    private static void cleanup(ConnectionProvider provider, int idContrato, Fixture f) throws SQLException {
        try (Connection connection = provider.getConnection()) {
            connection.setAutoCommit(false);
            try {
                execute(connection, "DELETE FROM inmobiliaria.comprobantealquiler WHERE id_contratoalquiler_comprobantealquiler = ?", idContrato);
                execute(connection, "DELETE FROM inmobiliaria.garantea WHERE id_contrato_garantea = ?", idContrato);
                execute(connection, "DELETE FROM inmobiliaria.inquilinosadicionales WHERE id_contratoalquiler_inquilinosadicionales = ?", idContrato);
                execute(connection, "DELETE FROM inmobiliaria.contratoalquiler WHERE id_contratoalquiler = ?", idContrato);
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE inmobiliaria.inmueble SET estado_inmueble = ?, valoralquiler_inmueble = ? WHERE id_inmueble = ?")) {
                    statement.setString(1, f.originalPropertyState);
                    statement.setBigDecimal(2, f.originalRent);
                    statement.setInt(3, f.property);
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            }
        }
    }

    private static int nextReceiptNumber(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COALESCE(MAX(nro_comprobantealquiler),0)+10000 "
                + "FROM inmobiliaria.comprobantealquiler WHERE tipo_comprobantealquiler='Recibo de Alquiler'");
                ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    private static int nextContractNumber(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(
                        "SELECT COALESCE(MAX(nro_contratoalquiler), 0) + 1 "
                        + "FROM inmobiliaria.contratoalquiler")) {
            result.next(); return result.getInt(1);
        }
    }

    private static int nextLiquidationNumber(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COALESCE(MAX(nro_comprobantealquiler),0)+10000 "
                + "FROM inmobiliaria.comprobantealquiler WHERE tipo_comprobantealquiler='Liquidacion'");
                ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    private static int nextGeneralReceiptNumber(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COALESCE(MAX(nro_comprobante),0)+10000 FROM inmobiliaria.comprobante "
                + "WHERE tipo_comprobante='Recibo X'"); ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    private static void assertTestDatabase(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery("SELECT current_database()")) {
            result.next();
            String database = result.getString(1);
            if (!database.endsWith("_pruebas")) {
                throw new SQLException("Prueba rechazada: la base no termina en _pruebas: " + database);
            }
        }
    }

    private static int count(Connection connection, String sql, int value) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, value);
            try (ResultSet result = statement.executeQuery()) { result.next(); return result.getInt(1); }
        }
    }

    private static String text(Connection connection, String sql, int value) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, value);
            try (ResultSet result = statement.executeQuery()) { result.next(); return result.getString(1); }
        }
    }

    private static String propertyState(Connection connection, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT estado_inmueble FROM inmobiliaria.inmueble WHERE id_inmueble = ?")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) { result.next(); return result.getString(1); }
        }
    }

    private static void execute(Connection connection, String sql, int value) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, value);
            statement.executeUpdate();
        }
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(label + ": esperado=" + expected + ", actual=" + actual);
        }
    }

    private static final class Fixture {
        final int property;
        final String originalPropertyState;
        final BigDecimal originalRent;
        final int tenant;
        final int guarantor;
        final int additionalPerson;
        final int number;
        Fixture(int property, String state, BigDecimal originalRent, int tenant, int guarantor,
                int additionalPerson, int number) {
            this.property = property;
            this.originalPropertyState = state;
            this.originalRent = originalRent;
            this.tenant = tenant;
            this.guarantor = guarantor;
            this.additionalPerson = additionalPerson;
            this.number = number;
        }
    }
}
