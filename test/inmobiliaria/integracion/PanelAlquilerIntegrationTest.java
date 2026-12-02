package inmobiliaria.integracion;

import inmobiliaria.contrato.dao.jdbc.JdbcPanelAlquilerDAO;
import inmobiliaria.contrato.dto.AlquilerPanelDTO;
import inmobiliaria.contrato.service.PanelAlquilerService;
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
import java.time.LocalDate;
import java.util.List;

public final class PanelAlquilerIntegrationTest {
    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("URL y usuario requeridos");
        final String password = new BufferedReader(new InputStreamReader(System.in)).readLine();
        Class.forName("org.postgresql.Driver");
        ConnectionProvider provider = new ConnectionProvider() {
            @Override public Connection getConnection() throws SQLException {
                Connection connection = DriverManager.getConnection(args[0], args[1], password);
                guard(connection);
                return connection;
            }
            @Override public boolean closeAfterUse() { return true; }
        };
        PanelAlquilerService service = new PanelAlquilerService(
                new JdbcPanelAlquilerDAO(), new JdbcTransactionManager(provider));
        LocalDate date = LocalDate.of(2026, 12, 1);
        List<AlquilerPanelDTO> all = service.listarVigentes();
        List<AlquilerPanelDTO> pending = service.listarPendientes(date);
        try (Connection connection = provider.getConnection()) {
            eq(count(connection, false, date), all.size(), "vigentes");
            eq(count(connection, true, date), pending.size(), "pendientes");
        }
        System.out.println("PanelAlquilerIntegrationTest: OK");
    }

    private static int count(Connection connection, boolean pending, LocalDate date)
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM inmobiliaria.contratoalquiler "
                + "WHERE estado_contratoalquiler = 'Vigente'"
                + (pending ? " AND proximocobro_contratoalquiler < ?" : "");
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            if (pending) statement.setDate(1, java.sql.Date.valueOf(date));
            try (ResultSet rows = statement.executeQuery()) {
                rows.next();
                return rows.getInt(1);
            }
        }
    }

    private static void guard(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery("SELECT current_database()")) {
            rows.next();
            if (!rows.getString(1).endsWith("_pruebas")) {
                throw new SQLException("La prueba solo admite una base terminada en _pruebas");
            }
        }
    }

    private static void eq(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) {
            throw new AssertionError(message + ": " + expected + " != " + actual);
        }
    }
}
