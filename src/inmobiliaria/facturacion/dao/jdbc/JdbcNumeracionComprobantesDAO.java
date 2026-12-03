package inmobiliaria.facturacion.dao.jdbc;

import inmobiliaria.facturacion.dao.NumeracionComprobantesDAO;
import inmobiliaria.facturacion.dto.NumeracionComprobantesDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class JdbcNumeracionComprobantesDAO
        implements NumeracionComprobantesDAO {
    @Override
    public NumeracionComprobantesDTO findNextNumbers(Connection connection)
            throws SQLException {
        String sql = "SELECT "
                + "COALESCE((SELECT MAX(nro_comprobantealquiler) FROM inmobiliaria.comprobantealquiler WHERE tipo_comprobantealquiler=?),0)+1,"
                + "COALESCE((SELECT MAX(nro_comprobante) FROM inmobiliaria.comprobante WHERE tipo_comprobante=?),0)+1,"
                + "COALESCE((SELECT MAX(nro_comprobantealquiler) FROM inmobiliaria.comprobantealquiler WHERE tipo_comprobantealquiler=?),0)+1";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "Recibo de Alquiler");
            statement.setString(2, "Recibo X");
            statement.setString(3, "Liquidacion");
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("No se pudo calcular la numeración");
                }
                return new NumeracionComprobantesDTO(result.getInt(1),
                        result.getInt(2), result.getInt(3));
            }
        }
    }
}
