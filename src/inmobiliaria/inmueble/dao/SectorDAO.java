package inmobiliaria.inmueble.dao;

import inmobiliaria.inmueble.dto.SectorDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface SectorDAO {
    List<SectorDTO> findAll(Connection connection) throws SQLException;
    boolean existsByName(Connection connection, String name) throws SQLException;
    SectorDTO insert(Connection connection, String name) throws SQLException;
    boolean lockById(Connection connection, int id) throws SQLException;
    int countProperties(Connection connection, int id) throws SQLException;
    int delete(Connection connection, int id) throws SQLException;
}
