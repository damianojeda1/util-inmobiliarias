package inmobiliaria.integracion;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Diagnostico manual del esquema instalado. Nunca modifica datos ni estructura.
 * La clave se recibe por stdin para evitar guardarla en codigo o argumentos.
 */
public final class DiagnosticoEsquemaSoloLectura {

    private static final String SCHEMA = "inmobiliaria";

    private DiagnosticoEsquemaSoloLectura() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            throw new IllegalArgumentException("Uso: DiagnosticoEsquemaSoloLectura <jdbc-url> <usuario>");
        }
        String password = new BufferedReader(new InputStreamReader(System.in)).readLine();
        Class.forName("org.postgresql.Driver");
        try (Connection connection = DriverManager.getConnection(args[0], args[1], password)) {
            connection.setReadOnly(true);
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement()) {
                statement.execute("SET TRANSACTION READ ONLY");
            }
            printServer(connection);
            printTablesAndColumns(connection);
            printConstraints(connection);
            printIndexes(connection);
            printTriggers(connection);
            printContractAudits(connection);
            connection.rollback();
        }
    }

    private static void printServer(Connection connection) throws SQLException {
        DatabaseMetaData meta = connection.getMetaData();
        System.out.println("=== SERVIDOR ===");
        System.out.println("producto=" + meta.getDatabaseProductName());
        System.out.println("version=" + meta.getDatabaseProductVersion());
        query(connection, "SELECT current_database(), current_user, inet_server_addr(), inet_server_port(), pg_is_in_recovery()", 5);
    }

    private static void printTablesAndColumns(Connection connection) throws SQLException {
        System.out.println("=== TABLAS Y COLUMNAS ===");
        String sql = "SELECT table_name, column_name, data_type, is_nullable, column_default "
                + "FROM information_schema.columns WHERE table_schema = ? ORDER BY table_name, ordinal_position";
        queryWithSchema(connection, sql, 5);
    }

    private static void printConstraints(Connection connection) throws SQLException {
        System.out.println("=== RESTRICCIONES ===");
        String sql = "SELECT t.relname, c.conname, c.contype, pg_get_constraintdef(c.oid) "
                + "FROM pg_constraint c JOIN pg_class t ON t.oid = c.conrelid "
                + "JOIN pg_namespace n ON n.oid = t.relnamespace "
                + "WHERE n.nspname = ? ORDER BY t.relname, c.conname";
        queryWithSchema(connection, sql, 4);
    }

    private static void printIndexes(Connection connection) throws SQLException {
        System.out.println("=== INDICES ===");
        String sql = "SELECT tablename, indexname, indexdef FROM pg_indexes "
                + "WHERE schemaname = ? ORDER BY tablename, indexname";
        queryWithSchema(connection, sql, 3);
    }

    private static void printTriggers(Connection connection) throws SQLException {
        System.out.println("=== TRIGGERS ===");
        String sql = "SELECT c.relname, t.tgname, pg_get_triggerdef(t.oid) "
                + "FROM pg_trigger t JOIN pg_class c ON c.oid = t.tgrelid "
                + "JOIN pg_namespace n ON n.oid = c.relnamespace "
                + "WHERE n.nspname = ? AND NOT t.tgisinternal ORDER BY c.relname, t.tgname";
        queryWithSchema(connection, sql, 3);
    }

    private static void printContractAudits(Connection connection) throws SQLException {
        System.out.println("=== AUDITORIA CONTRATOS (SOLO CONTEOS) ===");
        query(connection, "SELECT COUNT(*) AS contratos FROM inmobiliaria.contratoalquiler", 1);
        query(connection, "SELECT COUNT(*) AS id_distinto_numero FROM inmobiliaria.contratoalquiler "
                + "WHERE id_contratoalquiler <> nro_contratoalquiler", 1);
        query(connection, "SELECT COUNT(*) AS numeros_duplicados FROM (SELECT nro_contratoalquiler "
                + "FROM inmobiliaria.contratoalquiler GROUP BY nro_contratoalquiler HAVING COUNT(*) > 1) d", 1);
        query(connection, "SELECT TRIM(estado_contratoalquiler), COUNT(*) "
                + "FROM inmobiliaria.contratoalquiler GROUP BY TRIM(estado_contratoalquiler) ORDER BY 1", 2);
        query(connection, "SELECT COUNT(*) AS historiales_importe FROM inmobiliaria.importealquiler", 1);
        query(connection, "SELECT COUNT(*) AS comprobantes_alquiler FROM inmobiliaria.comprobantealquiler", 1);
    }

    private static void queryWithSchema(Connection connection, String sql, int columns) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, SCHEMA);
            print(statement.executeQuery(), columns);
        }
    }

    private static void query(Connection connection, String sql, int columns) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            print(statement.executeQuery(sql), columns);
        }
    }

    private static void print(ResultSet result, int columns) throws SQLException {
        try (ResultSet closeable = result) {
            while (closeable.next()) {
                StringBuilder line = new StringBuilder();
                for (int i = 1; i <= columns; i++) {
                    if (i > 1) line.append(" | ");
                    line.append(closeable.getString(i));
                }
                System.out.println(line.toString());
            }
        }
    }
}
