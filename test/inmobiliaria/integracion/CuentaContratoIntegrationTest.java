package inmobiliaria.integracion;

import inmobiliaria.contabilidad.dao.jdbc.JdbcCuentaContratoDAO;
import inmobiliaria.contabilidad.dto.CuentaContratoDTO;
import inmobiliaria.contabilidad.dto.MovimientoContratoDTO;
import inmobiliaria.contabilidad.service.CuentaContratoService;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/** Comparación de solo lectura; únicamente admite una base cuyo nombre termine en _pruebas. */
public final class CuentaContratoIntegrationTest {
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
        try (Connection connection = provider.getConnection()) { fixture = fixture(connection); }
        CuentaContratoService service = new CuentaContratoService(new JdbcCuentaContratoDAO(),
                new JdbcTransactionManager(provider));
        CuentaContratoDTO all = service.consultar(fixture.contractNumber, null, null);
        assertEquals(fixture.allCount, all.getMovimientos().size(), "cantidad total");
        assertMoney(fixture.allAmount, sum(all), "suma total");
        assertTrue(all.getCabecera() != null, "cabecera");
        assertEquals(fixture.lastDocument,
                all.getMovimientos().get(all.getMovimientos().size() - 1).getIdComprobante(),
                "ultimo comprobante determinista");

        CuentaContratoDTO filtered = service.consultar(fixture.contractNumber,
                fixture.lastDate, fixture.lastDate);
        assertEquals(fixture.filteredCount, filtered.getMovimientos().size(), "cantidad filtrada");
        assertMoney(fixture.filteredAmount, sum(filtered), "suma filtrada");
        System.out.println("CuentaContratoIntegrationTest: OK (contrato "
                + fixture.contractNumber + ")");
    }

    private static Fixture fixture(Connection connection) throws SQLException {
        String contractSql = "SELECT ca.nro_contratoalquiler, COUNT(*) cantidad "
                + "FROM inmobiliaria.contratoalquiler ca "
                + "INNER JOIN inmobiliaria.comprobantealquiler c ON "
                + "c.id_contratoalquiler_comprobantealquiler=ca.id_contratoalquiler "
                + "INNER JOIN inmobiliaria.item i ON i.id_comprobantealquiler_item=c.id_comprobantealquiler "
                + "WHERE c.estado_comprobantealquiler='Aprobado' "
                + "GROUP BY ca.nro_contratoalquiler ORDER BY cantidad DESC LIMIT 1";
        int number;
        try (Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery(contractSql)) {
            if (!result.next()) throw new SQLException("No hay contrato con movimientos aprobados");
            number = result.getInt(1);
        }
        String summarySql = "SELECT COUNT(*), COALESCE(SUM(i.monto_item),0), "
                + "MAX(c.fecha_comprobantealquiler) FROM inmobiliaria.contratoalquiler ca "
                + "INNER JOIN inmobiliaria.comprobantealquiler c ON "
                + "c.id_contratoalquiler_comprobantealquiler=ca.id_contratoalquiler "
                + "INNER JOIN inmobiliaria.item i ON i.id_comprobantealquiler_item=c.id_comprobantealquiler "
                + "WHERE ca.nro_contratoalquiler=? AND c.estado_comprobantealquiler='Aprobado'";
        Fixture f = new Fixture();
        f.contractNumber = number;
        try (PreparedStatement statement = connection.prepareStatement(summarySql)) {
            statement.setInt(1, number);
            try (ResultSet result = statement.executeQuery()) {
                result.next(); f.allCount = result.getInt(1); f.allAmount = result.getBigDecimal(2);
                f.lastDate = result.getDate(3).toLocalDate();
            }
        }
        String filteredSql = summarySql + " AND c.fecha_comprobantealquiler=?";
        try (PreparedStatement statement = connection.prepareStatement(filteredSql)) {
            statement.setInt(1, number); statement.setDate(2, Date.valueOf(f.lastDate));
            try (ResultSet result = statement.executeQuery()) {
                result.next(); f.filteredCount = result.getInt(1); f.filteredAmount = result.getBigDecimal(2);
            }
        }
        String lastSql = "SELECT c.id_comprobantealquiler FROM inmobiliaria.contratoalquiler ca "
                + "INNER JOIN inmobiliaria.comprobantealquiler c ON "
                + "c.id_contratoalquiler_comprobantealquiler=ca.id_contratoalquiler "
                + "INNER JOIN inmobiliaria.item i ON i.id_comprobantealquiler_item=c.id_comprobantealquiler "
                + "WHERE ca.nro_contratoalquiler=? AND c.estado_comprobantealquiler='Aprobado' "
                + "ORDER BY c.fecha_comprobantealquiler DESC, c.id_comprobantealquiler DESC, "
                + "i.id_item DESC LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(lastSql)) {
            statement.setInt(1, number);
            try (ResultSet result = statement.executeQuery()) { result.next(); f.lastDocument = result.getInt(1); }
        }
        return f;
    }

    private static BigDecimal sum(CuentaContratoDTO account) {
        BigDecimal total = BigDecimal.ZERO;
        for (MovimientoContratoDTO movement : account.getMovimientos()) total = total.add(movement.getMonto());
        return total;
    }
    private static void assertTestDatabase(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery("SELECT current_database()")) {
            result.next();
            if (!result.getString(1).endsWith("_pruebas")) throw new SQLException("Prueba bloqueada fuera de *_pruebas");
        }
    }
    private static final class Fixture {
        int contractNumber, allCount, filteredCount, lastDocument;
        BigDecimal allAmount, filteredAmount;
        LocalDate lastDate;
    }
    private static void assertMoney(BigDecimal expected, BigDecimal actual, String message) {
        if (expected.compareTo(actual) != 0) throw new AssertionError(message + ": esperado=" + expected + ", actual=" + actual);
    }
    private static void assertTrue(boolean value, String message) { if (!value) throw new AssertionError(message); }
    private static void assertEquals(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) throw new AssertionError(message + ": esperado=" + expected + ", actual=" + actual);
    }
}
