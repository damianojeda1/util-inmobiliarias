package inmobiliaria.facturacion.dao;

import inmobiliaria.facturacion.dto.ResumenVentaDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface ResumenVentaDAO {
    List<ResumenVentaDTO> findApprovedBetween(Connection connection, LocalDate desde,
            LocalDate hasta) throws SQLException;
}
