package inmobiliaria.infraestructura.jdbc;

import ProcedimientosSQL.Conexion;
import java.sql.Connection;
import java.sql.SQLException;

/** Adaptador temporal para mantener compatibilidad con Conexion. */
public final class LegacyConnectionProvider implements ConnectionProvider {

    @Override
    public Connection getConnection() throws SQLException {
        Connection connection = Conexion.getInstance();
        if (connection == null || connection.isClosed()) {
            throw new SQLException("No hay una conexion disponible");
        }
        return connection;
    }

    @Override
    public boolean closeAfterUse() {
        return false;
    }
}
