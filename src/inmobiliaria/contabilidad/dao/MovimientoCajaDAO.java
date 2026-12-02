package inmobiliaria.contabilidad.dao;

import inmobiliaria.contabilidad.dto.MovimientoCajaDTO;
import java.sql.Connection;
import java.sql.SQLException;

public interface MovimientoCajaDAO {
    int insert(Connection connection, MovimientoCajaDTO movement) throws SQLException;
    MovimientoCajaDTO lockById(Connection connection, int idMovement) throws SQLException;
    boolean hasReversal(Connection connection, int idMovement) throws SQLException;
}
