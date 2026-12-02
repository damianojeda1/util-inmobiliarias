package inmobiliaria.inmueble.dao.jdbc;

import inmobiliaria.inmueble.dao.SectorDAO;
import inmobiliaria.inmueble.dto.SectorDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class JdbcSectorDAO implements SectorDAO {
    public List<SectorDTO> findAll(Connection connection) throws SQLException {
        String sql = "SELECT id_sector, nombre_sector FROM inmobiliaria.sector ORDER BY nombre_sector, id_sector";
        List<SectorDTO> result = new ArrayList<SectorDTO>();
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rows = statement.executeQuery()) {
            while (rows.next()) result.add(new SectorDTO(rows.getInt(1), rows.getString(2)));
        }
        return result;
    }

    public boolean existsByName(Connection connection, String name) throws SQLException {
        String sql = "SELECT 1 FROM inmobiliaria.sector WHERE UPPER(nombre_sector) = UPPER(?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            try (ResultSet rows = statement.executeQuery()) { return rows.next(); }
        }
    }

    public SectorDTO insert(Connection connection, String name) throws SQLException {
        String sql = "INSERT INTO inmobiliaria.sector(nombre_sector) VALUES (?) RETURNING id_sector, nombre_sector";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) throw new SQLException("El alta del sector no devolvió identificador");
                return new SectorDTO(rows.getInt(1), rows.getString(2));
            }
        }
    }

    public boolean lockById(Connection connection, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM inmobiliaria.sector WHERE id_sector = ? FOR UPDATE")) {
            statement.setInt(1, id);
            try (ResultSet rows = statement.executeQuery()) { return rows.next(); }
        }
    }

    public int countProperties(Connection connection, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) FROM inmobiliaria.inmueble WHERE id_sector_inmueble = ?")) {
            statement.setInt(1, id);
            try (ResultSet rows = statement.executeQuery()) { rows.next(); return rows.getInt(1); }
        }
    }

    public int delete(Connection connection, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM inmobiliaria.sector WHERE id_sector = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate();
        }
    }
}
