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
    public List<PersonaSeleccionDTO> findActive(
            Connection connection, String type, String search) throws SQLException {
        String sql = "SELECT id_persona, razonsocial_persona "
                + "FROM inmobiliaria.persona WHERE tipo_persona = ? "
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
                    result.add(new PersonaSeleccionDTO(rows.getInt(1), rows.getString(2)));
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
