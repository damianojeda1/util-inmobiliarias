package inmobiliaria.integracion;

import inmobiliaria.facturacion.dao.jdbc.JdbcNumeracionComprobantesDAO;
import inmobiliaria.facturacion.dto.NumeracionComprobantesDTO;
import inmobiliaria.facturacion.service.NumeracionComprobantesService;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class NumeracionComprobantesIntegrationTest {
    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException();
        final String password = new BufferedReader(
                new InputStreamReader(System.in)).readLine();
        Class.forName("org.postgresql.Driver");
        ConnectionProvider provider = new ConnectionProvider() {
            @Override public Connection getConnection() throws SQLException {
                Connection connection = DriverManager.getConnection(
                        args[0], args[1], password);
                guard(connection);
                return connection;
            }
            @Override public boolean closeAfterUse() { return true; }
        };
        NumeracionComprobantesDTO result = new NumeracionComprobantesService(
                new JdbcNumeracionComprobantesDAO(),
                new JdbcTransactionManager(provider)).obtenerSiguientes();
        equal(expectedRental(provider, "Recibo de Alquiler"),
                result.getReciboAlquiler(), "recibo alquiler");
        equal(expectedGeneral(provider), result.getReciboGeneral(),
                "recibo general");
        equal(expectedRental(provider, "Liquidacion"),
                result.getLiquidacion(), "liquidación");
        System.out.println("NumeracionComprobantesIntegrationTest: OK (solo lectura)");
    }
    private static int expectedRental(ConnectionProvider provider, String type)
            throws Exception {
        try (Connection c = provider.getConnection(); PreparedStatement s = c.prepareStatement(
                "SELECT COALESCE(MAX(nro_comprobantealquiler),0)+1 FROM inmobiliaria.comprobantealquiler WHERE tipo_comprobantealquiler=?")) {
            s.setString(1, type);
            try (ResultSet r = s.executeQuery()) { r.next(); return r.getInt(1); }
        }
    }
    private static int expectedGeneral(ConnectionProvider provider) throws Exception {
        try (Connection c = provider.getConnection(); PreparedStatement s = c.prepareStatement(
                "SELECT COALESCE(MAX(nro_comprobante),0)+1 FROM inmobiliaria.comprobante WHERE tipo_comprobante=?")) {
            s.setString(1, "Recibo X");
            try (ResultSet r = s.executeQuery()) { r.next(); return r.getInt(1); }
        }
    }
    private static void guard(Connection connection) throws SQLException {
        try (Statement s = connection.createStatement(); ResultSet r = s.executeQuery(
                "SELECT current_database()")) {
            r.next();
            if (!r.getString(1).endsWith("_pruebas"))
                throw new SQLException("Base inválida");
        }
    }
    private static void equal(int expected, int actual, String label) {
        if (expected != actual) throw new AssertionError(
                label + ": " + expected + " != " + actual);
    }
}
