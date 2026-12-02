package inmobiliaria.contrato.dao;

import inmobiliaria.contrato.dto.AlquilerPanelDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface PanelAlquilerDAO {
    List<AlquilerPanelDTO> findCurrent(Connection connection, LocalDate before)
            throws SQLException;
}
