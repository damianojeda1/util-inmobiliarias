package inmobiliaria.contabilidad.dao.jdbc;

import inmobiliaria.contabilidad.dao.CuentaContratoDAO;
import inmobiliaria.contabilidad.dto.CabeceraCuentaContratoDTO;
import inmobiliaria.contabilidad.dto.MovimientoContratoDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class JdbcCuentaContratoDAO implements CuentaContratoDAO {
    @Override
    public CabeceraCuentaContratoDTO findHeader(Connection connection, int contractNumber)
            throws SQLException {
        String sql = "SELECT tipo_inmueble, direccion_inmueble, "
                + "p.razonsocial_persona nombrep, p.tipodoc_persona tipodocp, "
                + "p.nrodoc_persona nrodocp, p.telefono_persona telp, "
                + "i.razonsocial_persona nombrei, i.nrodoc_persona nrodoci "
                + "FROM inmobiliaria.inmueble "
                + "INNER JOIN inmobiliaria.contratoalquiler ON "
                + "id_inmueble=id_inmueble_contratoalquiler "
                + "INNER JOIN inmobiliaria.persona p ON id_propietario_inmueble=p.id_persona "
                + "INNER JOIN inmobiliaria.persona i ON "
                + "id_inquilino_contratoalquiler=i.id_persona "
                + "WHERE nro_contratoalquiler=?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, contractNumber);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                return new CabeceraCuentaContratoDTO(result.getString("tipo_inmueble"),
                        result.getString("direccion_inmueble"), result.getString("nombrep"),
                        result.getString("tipodocp"), result.getString("nrodocp"),
                        result.getString("telp"), result.getString("nombrei"),
                        result.getString("nrodoci"));
            }
        }
    }

    @Override
    public List<MovimientoContratoDTO> findMovements(Connection connection, int contractNumber,
            LocalDate from, LocalDate to) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT i.fecha_item, i.monto_item, "
                + "i.descripcion_item, c.id_comprobantealquiler, "
                + "c.tipo_comprobantealquiler FROM inmobiliaria.item i "
                + "INNER JOIN inmobiliaria.comprobantealquiler c ON "
                + "c.id_comprobantealquiler=i.id_comprobantealquiler_item "
                + "INNER JOIN inmobiliaria.contratoalquiler ca ON "
                + "ca.id_contratoalquiler=c.id_contratoalquiler_comprobantealquiler "
                + "WHERE ca.nro_contratoalquiler=? "
                + "AND c.estado_comprobantealquiler='Aprobado'");
        if (from != null) sql.append(" AND c.fecha_comprobantealquiler>=?");
        if (to != null) sql.append(" AND c.fecha_comprobantealquiler<=?");
        sql.append(" ORDER BY c.fecha_comprobantealquiler, c.id_comprobantealquiler, i.id_item");
        List<MovimientoContratoDTO> movements = new ArrayList<MovimientoContratoDTO>();
        try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            int parameter = 1;
            statement.setInt(parameter++, contractNumber);
            if (from != null) statement.setDate(parameter++, Date.valueOf(from));
            if (to != null) statement.setDate(parameter, Date.valueOf(to));
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Date itemDate = result.getDate("fecha_item");
                    BigDecimal amount = result.getBigDecimal("monto_item");
                    movements.add(new MovimientoContratoDTO(
                            result.getInt("id_comprobantealquiler"),
                            result.getString("tipo_comprobantealquiler"),
                            itemDate == null ? null : itemDate.toLocalDate(),
                            result.getString("descripcion_item"),
                            amount == null ? BigDecimal.ZERO : amount));
                }
            }
        }
        return movements;
    }
}
