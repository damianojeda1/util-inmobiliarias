package inmobiliaria.persona.dao;

import inmobiliaria.persona.dto.PersonaSeleccionDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface SelectorPersonaDAO {
    List<PersonaSeleccionDTO> findByType(Connection connection, String type)
            throws SQLException;
    List<PersonaSeleccionDTO> findActive(Connection connection, String type, String search)
            throws SQLException;
}
