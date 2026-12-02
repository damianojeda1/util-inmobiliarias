package inmobiliaria.contrato.dao.jdbc;

import inmobiliaria.contrato.dao.PanelAlquilerDAO;
import inmobiliaria.contrato.dto.AlquilerPanelDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class JdbcPanelAlquilerDAO implements PanelAlquilerDAO {
    @Override
    public List<AlquilerPanelDTO> findCurrent(Connection connection, LocalDate before)
            throws SQLException {
        String sql = "SELECT ca.id_contratoalquiler, inm.direccion_inmueble, "
                + "p.razonsocial_persona, ca.montoactual_contratoalquiler, "
                + "ca.proximocobro_contratoalquiler "
                + "FROM inmobiliaria.contratoalquiler ca "
                + "INNER JOIN inmobiliaria.persona p "
                + "ON p.id_persona = ca.id_inquilino_contratoalquiler "
                + "INNER JOIN inmobiliaria.inmueble inm "
                + "ON inm.id_inmueble = ca.id_inmueble_contratoalquiler "
                + "WHERE ca.estado_contratoalquiler = 'Vigente'"
                + (before == null ? "" : " AND ca.proximocobro_contratoalquiler < ?")
                + " ORDER BY p.razonsocial_persona, ca.id_contratoalquiler";

        List<AlquilerPanelDTO> result = new ArrayList<AlquilerPanelDTO>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            if (before != null) {
                statement.setDate(1, Date.valueOf(before));
            }
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    BigDecimal amount = rows.getBigDecimal(4);
                    Date nextCollection = rows.getDate(5);
                    result.add(new AlquilerPanelDTO(
                            rows.getInt(1), rows.getString(2), rows.getString(3),
                            amount == null ? BigDecimal.ZERO : amount,
                            nextCollection == null ? null : nextCollection.toLocalDate()));
                }
            }
        }
        return result;
    }
}
