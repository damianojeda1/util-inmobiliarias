package inmobiliaria.inmueble.dao.jdbc;

import inmobiliaria.inmueble.dao.SelectorInmuebleDAO;
import inmobiliaria.inmueble.dto.InmuebleSeleccionDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class JdbcSelectorInmuebleDAO implements SelectorInmuebleDAO {
    @Override
    public List<InmuebleSeleccionDTO> findAvailable(
            Connection connection, String targetState, String search) throws SQLException {
        String sql = "SELECT i.id_inmueble, i.direccion_inmueble, i.tipo_inmueble, "
                + "d.piso_departamento, d.dpto_departamento "
                + "FROM inmobiliaria.inmueble i "
                + "LEFT JOIN inmobiliaria.departamento d "
                + "ON d.id_inmueble_departamento = i.id_inmueble "
                + "WHERE (i.direccion_inmueble ILIKE ? ESCAPE '\\' "
                + "OR i.tipo_inmueble ILIKE ? ESCAPE '\\') "
                + "AND NOT EXISTS (SELECT 1 FROM inmobiliaria.contratoalquiler ca "
                + "WHERE ca.id_inmueble_contratoalquiler = i.id_inmueble "
                + "AND ca.estado_contratoalquiler = 'Vigente') "
                + "AND (i.estado_inmueble = 'Alquiler-Venta' "
                + "OR i.estado_inmueble = 'Finalizado' "
                + "OR i.estado_inmueble = 'Alquiler' OR i.estado_inmueble = ?) "
                + "ORDER BY i.tipo_inmueble, i.id_inmueble";
        List<InmuebleSeleccionDTO> result = new ArrayList<InmuebleSeleccionDTO>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            String pattern = pattern(search);
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            statement.setString(3, targetState);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    result.add(new InmuebleSeleccionDTO(rows.getInt(1), rows.getString(2),
                            rows.getString(3), rows.getString(4), rows.getString(5)));
                }
            }
        }
        return result;
    }

    private String pattern(String search) {
        return "%" + search.replace("\\", "\\\\")
                .replace("%", "\\%").replace("_", "\\_") + "%";
    }
}
