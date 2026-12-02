package inmobiliaria.inmueble.dao;

import inmobiliaria.inmueble.dto.InmuebleSeleccionDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface SelectorInmuebleDAO {
    List<InmuebleSeleccionDTO> findAvailable(
            Connection connection, String targetState, String search) throws SQLException;
}
