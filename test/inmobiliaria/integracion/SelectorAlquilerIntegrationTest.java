package inmobiliaria.integracion;

import inmobiliaria.contrato.dao.jdbc.JdbcSelectorAlquilerDAO;
import inmobiliaria.contrato.dto.AlquilerSeleccionDTO;
import inmobiliaria.contrato.service.SelectorAlquilerService;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public final class SelectorAlquilerIntegrationTest {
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
        SelectorAlquilerService service = new SelectorAlquilerService(
                new JdbcSelectorAlquilerDAO(), new JdbcTransactionManager(provider));
        List<AlquilerSeleccionDTO> current = service.listar("", false);
        List<AlquilerSeleccionDTO> liquidation = service.listar("", true);
        List<AlquilerSeleccionDTO> literalPercent = service.listar("%", false);
        try (Connection connection = provider.getConnection()) {
            eq(countCurrent(connection), current.size(), "vigentes con adicionales");
            eq(countLiquidatable(connection), liquidation.size(), "liquidables");
            eq(0, literalPercent.size(), "porcentaje literal");
        }
        System.out.println("SelectorAlquilerIntegrationTest: OK");
    }

    private static int countCurrent(Connection connection) throws SQLException {
        String sql = "SELECT COUNT(*) FROM ("
                + "SELECT ca.id_contratoalquiler, i.direccion_inmueble, p.razonsocial_persona "
                + "FROM inmobiliaria.contratoalquiler ca "
                + "JOIN inmobiliaria.persona p ON p.id_persona=ca.id_inquilino_contratoalquiler "
                + "JOIN inmobiliaria.inmueble i ON i.id_inmueble=ca.id_inmueble_contratoalquiler "
                + "WHERE ca.estado_contratoalquiler='Vigente' UNION "
                + "SELECT ia.id_contratoalquiler_inquilinosadicionales, i.direccion_inmueble, "
                + "p.razonsocial_persona FROM inmobiliaria.inquilinosadicionales ia "
                + "JOIN inmobiliaria.persona p ON p.id_persona=ia.id_inquilino_inquilinosadicionales "
                + "JOIN inmobiliaria.contratoalquiler ca ON ca.id_contratoalquiler="
                + "ia.id_contratoalquiler_inquilinosadicionales "
                + "JOIN inmobiliaria.inmueble i ON i.id_inmueble=ca.id_inmueble_contratoalquiler "
                + "WHERE ca.estado_contratoalquiler='Vigente') x";
        return scalar(connection, sql);
    }

    private static int countLiquidatable(Connection connection) throws SQLException {
        String sql = "SELECT COUNT(*) FROM inmobiliaria.contratoalquiler ca WHERE EXISTS ("
                + "SELECT 1 FROM inmobiliaria.comprobantealquiler c WHERE "
                + "c.id_contratoalquiler_comprobantealquiler=ca.id_contratoalquiler "
                + "AND c.tipo_comprobantealquiler='Recibo de Alquiler' "
                + "AND c.estado_comprobantealquiler='Aprobado' "
                + "AND c.id_comprobante_liquidacion=0)";
        return scalar(connection, sql);
    }

    private static int scalar(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery(sql)) {
            rows.next(); return rows.getInt(1);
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
