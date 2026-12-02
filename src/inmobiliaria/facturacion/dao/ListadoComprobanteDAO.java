package inmobiliaria.facturacion.dao;

import inmobiliaria.facturacion.dto.ComprobanteListadoDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface ListadoComprobanteDAO {
    List<ComprobanteListadoDTO> findActive(Connection connection, LocalDate from, LocalDate to)
            throws SQLException;
    List<ComprobanteListadoDTO> findAnnulled(Connection connection, LocalDate from, LocalDate to)
            throws SQLException;
}
