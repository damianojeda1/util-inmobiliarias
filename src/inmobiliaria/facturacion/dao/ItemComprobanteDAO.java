package inmobiliaria.facturacion.dao;

import inmobiliaria.facturacion.dto.ItemComprobanteDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface ItemComprobanteDAO {
    List<ItemComprobanteDTO> findByComprobanteAlquiler(Connection connection,
            int idComprobante) throws SQLException;
}
