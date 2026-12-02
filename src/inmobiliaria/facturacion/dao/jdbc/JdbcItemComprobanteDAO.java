package inmobiliaria.facturacion.dao.jdbc;

import inmobiliaria.facturacion.dao.ItemComprobanteDAO;
import inmobiliaria.facturacion.dto.ItemComprobanteDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class JdbcItemComprobanteDAO implements ItemComprobanteDAO {
    public List<ItemComprobanteDTO> findByComprobanteAlquiler(Connection connection,
            int idComprobante) throws SQLException {
        List<ItemComprobanteDTO> items = new ArrayList<ItemComprobanteDTO>();
        String sql = "SELECT fecha_item, descripcion_item, monto_item "
                + "FROM inmobiliaria.item "
                + "WHERE id_comprobantealquiler_item=? ORDER BY fecha_item, id_item";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idComprobante);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    BigDecimal monto = result.getBigDecimal("monto_item");
                    items.add(new ItemComprobanteDTO(
                            result.getString("descripcion_item"),
                            result.getDate("fecha_item").toLocalDate(),
                            monto == null ? BigDecimal.ZERO : monto));
                }
            }
        }
        return items;
    }
}
