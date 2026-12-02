package inmobiliaria.integracion;

import inmobiliaria.contabilidad.dao.jdbc.JdbcMovimientoCajaDAO;
import inmobiliaria.contabilidad.service.MovimientoCajaException;
import inmobiliaria.contabilidad.service.MovimientoCajaService;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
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

/** Prueba destructiva controlada: solo admite una base cuyo nombre termine en _pruebas. */
public final class MovimientoCajaIntegrationTest {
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
        int userId;
        try (Connection connection = provider.getConnection();
                Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(
                        "SELECT id_usuario FROM inmobiliaria.usuario ORDER BY id_usuario LIMIT 1")) {
            if (!result.next()) throw new SQLException("No hay usuario para la prueba");
            userId = result.getInt(1);
        }
        MovimientoCajaService service = new MovimientoCajaService(new JdbcMovimientoCajaDAO(),
                new JdbcTransactionManager(provider));
        int original = -1;
        int reversal = -1;
        try {
            LocalDate date = LocalDate.of(2026, 11, 30);
            original = service.registrarAporte("PRUEBA AUTOMATICA", "INTEGRACION",
                    new BigDecimal("123.45"), date, userId);
            reversal = service.anular(original, userId);
            try (Connection connection = provider.getConnection()) {
                assertEquals(2, count(connection,
                        "SELECT COUNT(*) FROM inmobiliaria.movimiento WHERE id_movimiento IN (?, ?)",
                        original, reversal), "historial preservado");
                assertEquals("0.00", text(connection,
                        "SELECT (SUM(CASE WHEN tipo_movimiento='Ingreso' THEN monto_movimiento ELSE -monto_movimiento END))::numeric(20,2)::text FROM inmobiliaria.movimiento WHERE id_movimiento IN (?, ?)",
                        original, reversal), "neto compensado");
                assertEquals("2026-11-30", text(connection,
                        "SELECT MIN(fecha_movimiento)::text FROM inmobiliaria.movimiento WHERE id_movimiento IN (?, ?)",
                        original, reversal), "fecha contable preservada");
            }
            try {
                service.anular(original, userId);
                throw new AssertionError("Se esperaba rechazo de doble anulacion");
            } catch (MovimientoCajaException expected) { }
        } finally {
            try (Connection connection = provider.getConnection();
                    PreparedStatement statement = connection.prepareStatement(
                            "DELETE FROM inmobiliaria.movimiento WHERE id_movimiento IN (?, ?)")) {
                statement.setInt(1, original);
                statement.setInt(2, reversal);
                statement.executeUpdate();
            }
        }
        System.out.println("MovimientoCajaIntegrationTest: OK");
    }

    private static void assertTestDatabase(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery("SELECT current_database()")) {
            result.next();
            if (!result.getString(1).endsWith("_pruebas")) {
                throw new SQLException("Prueba bloqueada fuera de una base *_pruebas");
            }
        }
    }

    private static int count(Connection connection, String sql, int first, int second)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, first);
            statement.setInt(2, second);
            try (ResultSet result = statement.executeQuery()) { result.next(); return result.getInt(1); }
        }
    }

    private static String text(Connection connection, String sql, int first, int second)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, first);
            statement.setInt(2, second);
            try (ResultSet result = statement.executeQuery()) { result.next(); return result.getString(1); }
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) throw new AssertionError(message + ": esperado=" + expected + ", actual=" + actual);
    }
}
