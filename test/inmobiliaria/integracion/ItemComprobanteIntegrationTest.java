package inmobiliaria.integracion;

import inmobiliaria.facturacion.dao.jdbc.JdbcItemComprobanteDAO;
import inmobiliaria.facturacion.dto.ItemComprobanteDTO;
import inmobiliaria.facturacion.service.ItemComprobanteService;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public final class ItemComprobanteIntegrationTest {
    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException();
        final String password = new BufferedReader(new InputStreamReader(System.in)).readLine();
        Class.forName("org.postgresql.Driver");
        ConnectionProvider provider = new ConnectionProvider() {
            public Connection getConnection() throws SQLException {
                Connection connection = DriverManager.getConnection(args[0], args[1], password);
                guard(connection);
                return connection;
            }
            public boolean closeAfterUse() { return true; }
        };
        int id;
        int cantidad;
        BigDecimal total;
        try (Connection connection = provider.getConnection();
                Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(
                        "SELECT id_comprobantealquiler_item, COUNT(*), COALESCE(SUM(monto_item),0) "
                        + "FROM inmobiliaria.item GROUP BY id_comprobantealquiler_item "
                        + "ORDER BY id_comprobantealquiler_item LIMIT 1")) {
            if (!result.next()) throw new AssertionError("Sin ítems");
            id = result.getInt(1);
            cantidad = result.getInt(2);
            total = result.getBigDecimal(3);
        }
        List<ItemComprobanteDTO> items = new ItemComprobanteService(
                new JdbcItemComprobanteDAO(), new JdbcTransactionManager(provider)).listar(id);
        equal(cantidad, items.size(), "cantidad");
        BigDecimal suma = BigDecimal.ZERO;
        for (ItemComprobanteDTO item : items) suma = suma.add(item.getMonto());
        equal(0, total.compareTo(suma), "total");
        System.out.println("ItemComprobanteIntegrationTest: OK");
    }

    private static void guard(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery("SELECT current_database()")) {
            result.next();
            if (!result.getString(1).endsWith("_pruebas")) {
                throw new SQLException("Base inválida");
            }
        }
    }

    private static void equal(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) throw new AssertionError(message + ": "
                + expected + " != " + actual);
    }
}
