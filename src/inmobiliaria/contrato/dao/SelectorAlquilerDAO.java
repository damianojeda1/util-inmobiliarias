package inmobiliaria.contrato.dao;

import inmobiliaria.contrato.dto.AlquilerSeleccionDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface SelectorAlquilerDAO {
    List<AlquilerSeleccionDTO> findCurrent(Connection connection, String search)
            throws SQLException;

    List<AlquilerSeleccionDTO> findWithPendingReceipts(Connection connection, String search)
            throws SQLException;
}
