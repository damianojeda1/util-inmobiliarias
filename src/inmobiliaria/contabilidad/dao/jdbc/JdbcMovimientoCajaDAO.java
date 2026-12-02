package inmobiliaria.contabilidad.dao.jdbc;

import inmobiliaria.contabilidad.dao.MovimientoCajaDAO;
import inmobiliaria.contabilidad.dto.MovimientoCajaDTO;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class JdbcMovimientoCajaDAO implements MovimientoCajaDAO {
    @Override
    public int insert(Connection connection, MovimientoCajaDTO movement) throws SQLException {
        String sql = "INSERT INTO inmobiliaria.movimiento (descripcion_movimiento, "
                + "tipo_movimiento, persona_movimiento, monto_movimiento, "
                + "fecha_movimiento, id_usuario_movimiento) VALUES (?, ?, ?, ?, ?, ?) "
                + "RETURNING id_movimiento";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, movement.getDescripcion());
            statement.setString(2, movement.getTipo());
            statement.setString(3, movement.getResponsable());
            statement.setBigDecimal(4, movement.getMonto());
            statement.setDate(5, Date.valueOf(movement.getFecha()));
            statement.setInt(6, movement.getIdUsuario());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) throw new SQLException("No se obtuvo el ID del movimiento");
                return result.getInt(1);
            }
        }
    }

    @Override
    public MovimientoCajaDTO lockById(Connection connection, int idMovement) throws SQLException {
        String sql = "SELECT id_movimiento, descripcion_movimiento, tipo_movimiento, "
                + "persona_movimiento, monto_movimiento, fecha_movimiento, "
                + "id_usuario_movimiento FROM inmobiliaria.movimiento "
                + "WHERE id_movimiento = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idMovement);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                Date date = result.getDate("fecha_movimiento");
                return new MovimientoCajaDTO(result.getInt("id_movimiento"),
                        result.getString("descripcion_movimiento"),
                        result.getString("tipo_movimiento"),
                        result.getString("persona_movimiento"),
                        result.getBigDecimal("monto_movimiento"),
                        date == null ? null : date.toLocalDate(),
                        result.getInt("id_usuario_movimiento"));
            }
        }
    }

    @Override
    public boolean hasReversal(Connection connection, int idMovement) throws SQLException {
        String sql = "SELECT 1 FROM inmobiliaria.movimiento "
                + "WHERE descripcion_movimiento LIKE ? LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "Anulacion movimiento #" + idMovement + " - %");
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }
}
