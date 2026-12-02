package inmobiliaria.contrato.dao;

import inmobiliaria.contrato.dto.ContratoAlquilerListadoDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface ListadoContratoAlquilerDAO {
    List<ContratoAlquilerListadoDTO> find(Connection connection, String search, boolean includeClosed)
            throws SQLException;
}
