package inmobiliaria.contrato.dao.jdbc;

import inmobiliaria.contrato.dao.ListadoContratoVentaDAO;
import inmobiliaria.contrato.dto.ContratoVentaListadoDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class JdbcListadoContratoVentaDAO implements ListadoContratoVentaDAO {
    public List<ContratoVentaListadoDTO> findAll(Connection connection, String filtro)
            throws SQLException {
        List<ContratoVentaListadoDTO> contratos =
                new ArrayList<ContratoVentaListadoDTO>();
        String sql = "SELECT cv.nro_contratoventa, i.direccion_inmueble, "
                + "p.razonsocial_persona, cv.estado_contratoventa, "
                + "cv.monto_contratoventa, cv.fecha_contratoventa "
                + "FROM inmobiliaria.contratoventa cv "
                + "JOIN inmobiliaria.inmueble i "
                + "ON i.id_inmueble=cv.id_inmueble_contratoventa "
                + "JOIN inmobiliaria.persona p "
                + "ON p.id_persona=cv.id_comprador_contratoventa "
                + "WHERE (UPPER(i.direccion_inmueble) LIKE ? ESCAPE '\\' "
                + "OR UPPER(p.razonsocial_persona) LIKE ? ESCAPE '\\') "
                + "ORDER BY cv.fecha_contratoventa";
        String patron = "%" + escapeLike(filtro == null ? "" : filtro.toUpperCase()) + "%";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, patron);
            statement.setString(2, patron);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    BigDecimal monto = result.getBigDecimal(5);
                    java.sql.Date fecha = result.getDate(6);
                    contratos.add(new ContratoVentaListadoDTO(result.getInt(1),
                            result.getString(2), result.getString(3), result.getString(4),
                            monto == null ? BigDecimal.ZERO : monto,
                            fecha == null ? null : fecha.toLocalDate()));
                }
            }
        }
        return contratos;
    }

    private String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
