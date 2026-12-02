package inmobiliaria.infraestructura.jdbc;

import java.sql.Connection;
import java.sql.SQLException;

/** Provee conexiones JDBC sin acoplar los DAO a la conexion global legacy. */
public interface ConnectionProvider {

    Connection getConnection() throws SQLException;

    /**
     * La conexion legacy es compartida y no debe cerrarse al terminar una operacion.
     * Otros proveedores (por ejemplo, un pool futuro) pueden devolver true.
     */
    boolean closeAfterUse();
}
