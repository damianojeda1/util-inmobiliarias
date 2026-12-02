package inmobiliaria.facturacion.dao.jdbc;

import inmobiliaria.facturacion.dao.ListadoComprobanteDAO;
import inmobiliaria.facturacion.dto.ComprobanteListadoDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class JdbcListadoComprobanteDAO implements ListadoComprobanteDAO {
    @Override
    public List<ComprobanteListadoDTO> findActive(Connection connection, LocalDate from,
            LocalDate to) throws SQLException {
        String sql = "SELECT id, fecha, persona, documento, tipo, nro, total FROM ("
                + "SELECT c.id_comprobante id, c.fecha_comprobante fecha, "
                + "CASE WHEN p.id_persona=1 THEN '-' ELSE p.razonsocial_persona END persona, "
                + "p.nrodoc_persona documento, c.tipo_comprobante tipo, "
                + "c.nro_comprobante nro, c.total_comprobante total "
                + "FROM inmobiliaria.comprobante c INNER JOIN inmobiliaria.persona p ON "
                + "c.id_cliente_comprobante=p.id_persona WHERE c.fecha_comprobante>=? "
                + "AND c.fecha_comprobante<=? AND c.estado_comprobante<>'Anulado' UNION "
                + "SELECT c.id_comprobantealquiler, c.fecha_comprobantealquiler, "
                + "CASE WHEN c.tipo_comprobantealquiler='Liquidacion' "
                + "THEN prop.razonsocial_persona ELSE inq.razonsocial_persona END, "
                + "CASE WHEN c.tipo_comprobantealquiler='Liquidacion' "
                + "THEN prop.nrodoc_persona ELSE inq.nrodoc_persona END, "
                + "c.tipo_comprobantealquiler, c.nro_comprobantealquiler, "
                + "c.total_comprobantealquiler FROM inmobiliaria.comprobantealquiler c "
                + "INNER JOIN inmobiliaria.contratoalquiler ca ON "
                + "c.id_contratoalquiler_comprobantealquiler=ca.id_contratoalquiler "
                + "INNER JOIN inmobiliaria.persona inq ON ca.id_inquilino_contratoalquiler=inq.id_persona "
                + "INNER JOIN inmobiliaria.inmueble inm ON ca.id_inmueble_contratoalquiler=inm.id_inmueble "
                + "INNER JOIN inmobiliaria.persona prop ON inm.id_propietario_inmueble=prop.id_persona "
                + "WHERE c.fecha_comprobantealquiler>=? AND c.fecha_comprobantealquiler<=? "
                + "AND c.estado_comprobantealquiler<>'Anulado') x "
                + "ORDER BY fecha DESC, tipo, nro, id";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            Date sqlFrom = Date.valueOf(from);
            Date sqlTo = Date.valueOf(to);
            statement.setDate(1, sqlFrom); statement.setDate(2, sqlTo);
            statement.setDate(3, sqlFrom); statement.setDate(4, sqlTo);
            return read(statement);
        }
    }

    @Override
    public List<ComprobanteListadoDTO> findAnnulled(Connection connection, LocalDate from,
            LocalDate to) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT id, fecha, persona, documento, tipo, nro, "
                + "total FROM (SELECT c.id_comprobante id, c.fecha_comprobante fecha, "
                + "p.razonsocial_persona persona, p.nrodoc_persona documento, "
                + "c.tipo_comprobante tipo, c.nro_comprobante nro, c.total_comprobante total "
                + "FROM inmobiliaria.comprobante c INNER JOIN inmobiliaria.persona p ON "
                + "c.id_cliente_comprobante=p.id_persona WHERE c.estado_comprobante='Anulado'");
        if (from != null) sql.append(" AND c.fecha_comprobante>=?");
        if (to != null) sql.append(" AND c.fecha_comprobante<=?");
        sql.append(" UNION SELECT c.id_comprobantealquiler, c.fecha_comprobantealquiler, "
                + "p.razonsocial_persona, p.nrodoc_persona, c.tipo_comprobantealquiler, "
                + "c.nro_comprobantealquiler, c.total_comprobantealquiler "
                + "FROM inmobiliaria.comprobantealquiler c "
                + "INNER JOIN inmobiliaria.contratoalquiler ca ON "
                + "c.id_contratoalquiler_comprobantealquiler=ca.id_contratoalquiler "
                + "INNER JOIN inmobiliaria.persona p ON ca.id_inquilino_contratoalquiler=p.id_persona "
                + "WHERE c.estado_comprobantealquiler='Anulado'");
        if (from != null) sql.append(" AND c.fecha_comprobantealquiler>=?");
        if (to != null) sql.append(" AND c.fecha_comprobantealquiler<=?");
        sql.append(") x ORDER BY fecha, persona, tipo, nro, id");
        try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            int parameter = 1;
            if (from != null) statement.setDate(parameter++, Date.valueOf(from));
            if (to != null) statement.setDate(parameter++, Date.valueOf(to));
            if (from != null) statement.setDate(parameter++, Date.valueOf(from));
            if (to != null) statement.setDate(parameter, Date.valueOf(to));
            return read(statement);
        }
    }

    private List<ComprobanteListadoDTO> read(PreparedStatement statement) throws SQLException {
        List<ComprobanteListadoDTO> documents = new ArrayList<ComprobanteListadoDTO>();
        try (ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                Date date = result.getDate("fecha");
                BigDecimal total = result.getBigDecimal("total");
                documents.add(new ComprobanteListadoDTO(result.getInt("id"),
                        date == null ? null : date.toLocalDate(), result.getString("persona"),
                        result.getString("documento"), result.getString("tipo"),
                        result.getInt("nro"), total == null ? BigDecimal.ZERO : total));
            }
        }
        return documents;
    }
}
