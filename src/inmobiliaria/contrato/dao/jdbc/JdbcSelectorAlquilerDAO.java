package inmobiliaria.contrato.dao.jdbc;

import inmobiliaria.contrato.dao.SelectorAlquilerDAO;
import inmobiliaria.contrato.dto.AlquilerSeleccionDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class JdbcSelectorAlquilerDAO implements SelectorAlquilerDAO {
    @Override
    public List<AlquilerSeleccionDTO> findCurrent(Connection connection, String search)
            throws SQLException {
        String sql = "SELECT resultado.id_contrato, resultado.direccion, resultado.inquilino "
                + "FROM ("
                + "SELECT ca.id_contratoalquiler AS id_contrato, "
                + "i.direccion_inmueble AS direccion, p.razonsocial_persona AS inquilino "
                + "FROM inmobiliaria.contratoalquiler ca "
                + "INNER JOIN inmobiliaria.persona p "
                + "ON p.id_persona = ca.id_inquilino_contratoalquiler "
                + "INNER JOIN inmobiliaria.inmueble i "
                + "ON i.id_inmueble = ca.id_inmueble_contratoalquiler "
                + "WHERE ca.estado_contratoalquiler = 'Vigente' "
                + "AND (p.razonsocial_persona ILIKE ? ESCAPE '\\' "
                + "OR i.direccion_inmueble ILIKE ? ESCAPE '\\') "
                + "UNION "
                + "SELECT ia.id_contratoalquiler_inquilinosadicionales, "
                + "i.direccion_inmueble, p.razonsocial_persona "
                + "FROM inmobiliaria.inquilinosadicionales ia "
                + "INNER JOIN inmobiliaria.persona p "
                + "ON p.id_persona = ia.id_inquilino_inquilinosadicionales "
                + "INNER JOIN inmobiliaria.contratoalquiler ca "
                + "ON ca.id_contratoalquiler = ia.id_contratoalquiler_inquilinosadicionales "
                + "INNER JOIN inmobiliaria.inmueble i "
                + "ON i.id_inmueble = ca.id_inmueble_contratoalquiler "
                + "WHERE ca.estado_contratoalquiler = 'Vigente' "
                + "AND (p.razonsocial_persona ILIKE ? ESCAPE '\\' "
                + "OR i.direccion_inmueble ILIKE ? ESCAPE '\\')"
                + ") resultado "
                + "ORDER BY resultado.inquilino, resultado.id_contrato";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            String pattern = pattern(search);
            for (int index = 1; index <= 4; index++) statement.setString(index, pattern);
            return read(statement);
        }
    }

    @Override
    public List<AlquilerSeleccionDTO> findWithPendingReceipts(
            Connection connection, String search) throws SQLException {
        String sql = "SELECT ca.id_contratoalquiler, i.direccion_inmueble, "
                + "p.razonsocial_persona "
                + "FROM inmobiliaria.contratoalquiler ca "
                + "INNER JOIN inmobiliaria.persona p "
                + "ON p.id_persona = ca.id_inquilino_contratoalquiler "
                + "INNER JOIN inmobiliaria.inmueble i "
                + "ON i.id_inmueble = ca.id_inmueble_contratoalquiler "
                + "WHERE (p.razonsocial_persona ILIKE ? ESCAPE '\\' "
                + "OR i.direccion_inmueble ILIKE ? ESCAPE '\\') "
                + "AND EXISTS (SELECT 1 FROM inmobiliaria.comprobantealquiler c "
                + "WHERE c.id_contratoalquiler_comprobantealquiler = ca.id_contratoalquiler "
                + "AND c.tipo_comprobantealquiler = 'Recibo de Alquiler' "
                + "AND c.estado_comprobantealquiler = 'Aprobado' "
                + "AND c.id_comprobante_liquidacion = 0) "
                + "ORDER BY p.razonsocial_persona, ca.id_contratoalquiler";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            String pattern = pattern(search);
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            return read(statement);
        }
    }

    private List<AlquilerSeleccionDTO> read(PreparedStatement statement) throws SQLException {
        List<AlquilerSeleccionDTO> result = new ArrayList<AlquilerSeleccionDTO>();
        try (ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                result.add(new AlquilerSeleccionDTO(
                        rows.getInt(1), rows.getString(2), rows.getString(3)));
            }
        }
        return result;
    }

    private String pattern(String search) {
        return "%" + search.replace("\\", "\\\\")
                .replace("%", "\\%").replace("_", "\\_") + "%";
    }
}
