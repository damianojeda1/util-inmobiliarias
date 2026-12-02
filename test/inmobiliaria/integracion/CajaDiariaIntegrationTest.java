package inmobiliaria.integracion;

import inmobiliaria.contabilidad.dao.jdbc.JdbcCajaDiariaDAO;
import inmobiliaria.contabilidad.dto.ResumenCajaDTO;
import inmobiliaria.contabilidad.service.CajaDiariaService;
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
public final class CajaDiariaIntegrationTest {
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
        LocalDate date;
        try (Connection connection = provider.getConnection()) { date = representativeDate(connection); }
        CajaDiariaService service = new CajaDiariaService(new JdbcCajaDiariaDAO(),
                new JdbcTransactionManager(provider));
        ResumenCajaDTO actual = service.consultar(date);
        try (Connection connection = provider.getConnection()) {
            LegacyTotals expected = legacyTotals(connection, date);
            assertEquals(expected.incomeCount, actual.getIngresos().size(), "cantidad ingresos");
            assertEquals(expected.expenseCount, actual.getEgresos().size(), "cantidad egresos");
            assertMoney(expected.income, actual.getTotalIngresos(), "total ingresos");
            assertMoney(expected.expenses, actual.getTotalEgresos(), "total egresos");
            assertMoney(expected.administration, actual.getTotalAdministracion(), "administracion");
        }
        System.out.println("CajaDiariaIntegrationTest: OK (" + date + ")");
    }

    private static LocalDate representativeDate(Connection connection) throws SQLException {
        String sql = "SELECT fecha, COUNT(*) cantidad FROM ("
                + "SELECT fecha_pago fecha FROM inmobiliaria.pago p INNER JOIN inmobiliaria.comprobante c "
                + "ON p.id_comprobante_pago=c.id_comprobante WHERE c.estado_comprobante='Aprobado' "
                + "UNION ALL SELECT fecha_pagoalquiler FROM inmobiliaria.pagoalquiler p "
                + "INNER JOIN inmobiliaria.comprobantealquiler c ON "
                + "p.id_comprobantealquiler_pagoalquiler=c.id_comprobantealquiler "
                + "WHERE c.estado_comprobantealquiler='Aprobado' UNION ALL "
                + "SELECT fecha_movimiento FROM inmobiliaria.movimiento) x "
                + "WHERE fecha IS NOT NULL GROUP BY fecha ORDER BY cantidad DESC, fecha DESC LIMIT 1";
        try (Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery(sql)) {
            if (!result.next()) throw new SQLException("No hay fecha representativa para Caja Diaria");
            return result.getDate(1).toLocalDate();
        }
    }

    private static LegacyTotals legacyTotals(Connection connection, LocalDate date)
            throws SQLException {
        String sql = "SELECT tipo, COUNT(*), COALESCE(SUM(monto),0) FROM ("
                + "SELECT tipo_movimiento tipo, monto_movimiento monto FROM inmobiliaria.movimiento "
                + "WHERE fecha_movimiento=? UNION ALL SELECT 'Pago', monto_pago FROM inmobiliaria.pago "
                + "INNER JOIN inmobiliaria.comprobante ON id_comprobante_pago=id_comprobante "
                + "WHERE fecha_pago=? AND estado_comprobante='Aprobado' UNION ALL "
                + "SELECT 'PagoAlquiler', monto_pagoalquiler FROM inmobiliaria.pagoalquiler "
                + "INNER JOIN inmobiliaria.comprobantealquiler ON "
                + "id_comprobantealquiler_pagoalquiler=id_comprobantealquiler "
                + "WHERE fecha_pagoalquiler=? AND tipo_comprobantealquiler='Recibo de Alquiler' "
                + "AND estado_comprobantealquiler='Aprobado' UNION ALL "
                + "SELECT 'Egreso', monto_pagoalquiler FROM inmobiliaria.pagoalquiler "
                + "INNER JOIN inmobiliaria.comprobantealquiler ON "
                + "id_comprobantealquiler_pagoalquiler=id_comprobantealquiler "
                + "WHERE fecha_pagoalquiler=? AND tipo_comprobantealquiler='Liquidacion' "
                + "AND estado_comprobantealquiler='Aprobado') x GROUP BY tipo";
        LegacyTotals totals = new LegacyTotals();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            Date sqlDate = Date.valueOf(date);
            for (int i = 1; i <= 4; i++) statement.setDate(i, sqlDate);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    if ("Egreso".equals(result.getString(1))) {
                        totals.expenseCount += result.getInt(2);
                        totals.expenses = totals.expenses.add(result.getBigDecimal(3));
                    } else {
                        totals.incomeCount += result.getInt(2);
                        totals.income = totals.income.add(result.getBigDecimal(3));
                    }
                }
            }
        }
        String adminSql = "SELECT COALESCE(SUM(-monto_item),0) FROM inmobiliaria.item "
                + "INNER JOIN inmobiliaria.comprobantealquiler ON "
                + "id_comprobantealquiler_item=id_comprobantealquiler "
                + "WHERE tipo_comprobantealquiler='Liquidacion' "
                + "AND estado_comprobantealquiler='Aprobado' "
                + "AND descripcion_item='Administración' AND fecha_comprobantealquiler=?";
        try (PreparedStatement statement = connection.prepareStatement(adminSql)) {
            statement.setDate(1, Date.valueOf(date));
            try (ResultSet result = statement.executeQuery()) { result.next(); totals.administration = result.getBigDecimal(1); }
        }
        return totals;
    }

    private static void assertTestDatabase(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery("SELECT current_database()")) {
            result.next();
            if (!result.getString(1).endsWith("_pruebas")) throw new SQLException("Prueba bloqueada fuera de *_pruebas");
        }
    }

    private static final class LegacyTotals {
        int incomeCount, expenseCount;
        BigDecimal income = BigDecimal.ZERO, expenses = BigDecimal.ZERO,
                administration = BigDecimal.ZERO;
    }
    private static void assertMoney(BigDecimal expected, BigDecimal actual, String message) {
        if (expected.compareTo(actual) != 0) throw new AssertionError(message + ": esperado=" + expected + ", actual=" + actual);
    }
    private static void assertEquals(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) throw new AssertionError(message + ": esperado=" + expected + ", actual=" + actual);
    }
}
