package inmobiliaria.contrato.dao;

import inmobiliaria.contrato.dto.ContratoVentaListadoDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface ListadoContratoVentaDAO {
    List<ContratoVentaListadoDTO> findAll(Connection connection, String filtro)
            throws SQLException;
}
