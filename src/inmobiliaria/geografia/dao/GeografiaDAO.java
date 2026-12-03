package inmobiliaria.geografia.dao;

import inmobiliaria.geografia.dto.GeografiaItemDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface GeografiaDAO {
    List<GeografiaItemDTO> findProvincias(Connection connection) throws SQLException;
    List<GeografiaItemDTO> findLocalidades(Connection connection, int provinciaId) throws SQLException;
    GeografiaItemDTO findLocalidadById(Connection connection, int localidadId) throws SQLException;
    GeografiaItemDTO findProvinciaByLocalidadId(Connection connection, int localidadId) throws SQLException;
}
