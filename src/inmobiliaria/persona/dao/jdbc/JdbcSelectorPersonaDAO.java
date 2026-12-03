package inmobiliaria.persona.dao.jdbc;

import inmobiliaria.persona.dao.SelectorPersonaDAO;
import inmobiliaria.persona.dto.PersonaSeleccionDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class JdbcSelectorPersonaDAO implements SelectorPersonaDAO {
    @Override
    public List<PersonaSeleccionDTO> findByType(Connection connection, String type)
            throws SQLException {
        String sql = "SELECT id_persona,razonsocial_persona FROM inmobiliaria.persona "
                + "WHERE tipo_persona=? ORDER BY razonsocial_persona,id_persona";
        List<PersonaSeleccionDTO> result = new ArrayList<PersonaSeleccionDTO>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1,type);
            try (ResultSet rows=statement.executeQuery()) {
                while(rows.next()) result.add(new PersonaSeleccionDTO(rows.getInt(1),rows.getString(2)));
            }
        }
        return result;
    }

    @Override
    public List<PersonaSeleccionDTO> findActive(
            Connection connection, String type, String search) throws SQLException {
        String sql = "SELECT p.id_persona,p.razonsocial_persona,p.nrodoc_persona,p.mail_persona,p.telefono_persona,p.direccion_persona,c.nombre_ciudad "
                + "FROM inmobiliaria.persona p JOIN inmobiliaria.ciudad c ON c.id_ciudad=p.id_ciudad_persona WHERE p.tipo_persona = ? "
                + "AND estado_persona = TRUE "
                + "AND tipo_persona <> 'Titular' AND tipo_persona <> 'Administrador' "
                + "AND razonsocial_persona ILIKE ? ESCAPE '\\' "
                + "ORDER BY razonsocial_persona, id_persona";
        List<PersonaSeleccionDTO> result = new ArrayList<PersonaSeleccionDTO>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, type);
            statement.setString(2, pattern(search));
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    result.add(new PersonaSeleccionDTO(rows.getInt(1),rows.getString(2),rows.getString(3),rows.getString(4),rows.getString(5),rows.getString(6),rows.getString(7)));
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
