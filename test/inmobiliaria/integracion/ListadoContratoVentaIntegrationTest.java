package inmobiliaria.integracion;

import inmobiliaria.contrato.dao.jdbc.JdbcListadoContratoVentaDAO;
import inmobiliaria.contrato.dto.ContratoVentaListadoDTO;
import inmobiliaria.contrato.service.ListadoContratoVentaService;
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

public final class ListadoContratoVentaIntegrationTest {
    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException();
        final String password = new BufferedReader(new InputStreamReader(System.in)).readLine();
        Class.forName("org.postgresql.Driver");
        ConnectionProvider provider = new ConnectionProvider() {
            public Connection getConnection() throws SQLException {
                Connection c = DriverManager.getConnection(args[0], args[1], password);
                guard(c); return c;
            }
            public boolean closeAfterUse() { return true; }
        };
        int expected;
        try (Connection c = provider.getConnection(); Statement s = c.createStatement();
                ResultSet r = s.executeQuery("SELECT COUNT(*) FROM inmobiliaria.contratoventa")) {
            r.next(); expected = r.getInt(1);
        }
        ListadoContratoVentaService service = new ListadoContratoVentaService(
                new JdbcListadoContratoVentaDAO(), new JdbcTransactionManager(provider));
        List<ContratoVentaListadoDTO> all = service.listar("");
        equal(expected, all.size(), "cantidad total");
        equal(0, service.listar("%_literal_inexistente_%").size(), "comodines literales");
        System.out.println("ListadoContratoVentaIntegrationTest: OK");
    }
    private static void guard(Connection c) throws SQLException {
        try (Statement s = c.createStatement(); ResultSet r = s.executeQuery(
                "SELECT current_database()")) {
            r.next(); if (!r.getString(1).endsWith("_pruebas")) throw new SQLException("Base inválida");
        }
    }
    private static void equal(Object e, Object a, String m) {
        if (!e.equals(a)) throw new AssertionError(m + ": " + e + " != " + a);
    }
}
