package inmobiliaria.contabilidad.dao.jdbc;

import inmobiliaria.contabilidad.dao.CajaDiariaDAO;
import inmobiliaria.contabilidad.dto.LineaAdministracionDTO;
import inmobiliaria.contabilidad.dto.LineaCajaDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class JdbcCajaDiariaDAO implements CajaDiariaDAO {
    @Override
    public List<LineaCajaDTO> findLines(Connection connection, LocalDate date) throws SQLException {
        String sql = "SELECT id_movimiento AS id, "
                + "CONCAT(descripcion_movimiento, ' (', persona_movimiento, ')') AS descripcion, "
                + "tipo_movimiento AS tipo, monto_movimiento AS monto, "
                + "razonsocial_persona AS nombre FROM inmobiliaria.movimiento "
                + "INNER JOIN inmobiliaria.usuario ON id_usuario = id_usuario_movimiento "
                + "INNER JOIN inmobiliaria.persona ON id_persona_usuario = id_persona "
                + "WHERE fecha_movimiento = ? UNION ALL "
                + "SELECT 0, CASE WHEN cliente.id_persona = 1 "
                + "THEN CONCAT('Recibo de Pago Nro ', nro_comprobante) "
                + "ELSE CONCAT('Recibo de Pago Nro ', nro_comprobante, ' - ', "
                + "cliente.razonsocial_persona) END, 'Pago', monto_pago, "
                + "vendedor.razonsocial_persona FROM inmobiliaria.pago "
                + "INNER JOIN inmobiliaria.comprobante ON id_comprobante_pago=id_comprobante "
                + "INNER JOIN inmobiliaria.persona cliente ON id_cliente_comprobante=cliente.id_persona "
                + "INNER JOIN inmobiliaria.persona vendedor ON id_vendedor_comprobante=vendedor.id_persona "
                + "WHERE fecha_pago = ? AND estado_comprobante = 'Aprobado' UNION ALL "
                + "SELECT 0, CONCAT('Recibo de Alquiler Nro ', nro_comprobantealquiler, "
                + "' - ', inquilino.razonsocial_persona), 'PagoAlquiler', monto_pagoalquiler, "
                + "vendedor.razonsocial_persona FROM inmobiliaria.pagoalquiler "
                + "INNER JOIN inmobiliaria.comprobantealquiler ON "
                + "id_comprobantealquiler_pagoalquiler=id_comprobantealquiler "
                + "INNER JOIN inmobiliaria.contratoalquiler ON "
                + "id_contratoalquiler=id_contratoalquiler_comprobantealquiler "
                + "INNER JOIN inmobiliaria.persona inquilino ON "
                + "id_inquilino_contratoalquiler=inquilino.id_persona "
                + "INNER JOIN inmobiliaria.persona vendedor ON "
                + "id_vendedor_comprobantealquiler=vendedor.id_persona "
                + "WHERE fecha_pagoalquiler = ? AND tipo_comprobantealquiler = 'Recibo de Alquiler' "
                + "AND estado_comprobantealquiler = 'Aprobado' UNION ALL "
                + "SELECT 0, CONCAT('Liquidacion ', nro_comprobantealquiler, ' - ', "
                + "inquilino.razonsocial_persona), 'Egreso', monto_pagoalquiler, "
                + "vendedor.razonsocial_persona FROM inmobiliaria.pagoalquiler "
                + "INNER JOIN inmobiliaria.comprobantealquiler ON "
                + "id_comprobantealquiler_pagoalquiler=id_comprobantealquiler "
                + "INNER JOIN inmobiliaria.contratoalquiler ON "
                + "id_contratoalquiler=id_contratoalquiler_comprobantealquiler "
                + "INNER JOIN inmobiliaria.persona inquilino ON "
                + "id_inquilino_contratoalquiler=inquilino.id_persona "
                + "INNER JOIN inmobiliaria.persona vendedor ON "
                + "id_vendedor_comprobantealquiler=vendedor.id_persona "
                + "WHERE fecha_pagoalquiler = ? AND tipo_comprobantealquiler = 'Liquidacion' "
                + "AND estado_comprobantealquiler = 'Aprobado'";
        List<LineaCajaDTO> lines = new ArrayList<LineaCajaDTO>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            Date sqlDate = Date.valueOf(date);
            for (int i = 1; i <= 4; i++) statement.setDate(i, sqlDate);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    BigDecimal amount = result.getBigDecimal("monto");
                    lines.add(new LineaCajaDTO(result.getInt("id"),
                            result.getString("descripcion"), result.getString("tipo"),
                            amount == null ? BigDecimal.ZERO : amount,
                            result.getString("nombre")));
                }
            }
        }
        return lines;
    }

    @Override
    public List<LineaAdministracionDTO> findAdministrationLines(Connection connection,
            LocalDate date) throws SQLException {
        String sql = "SELECT nro_comprobantealquiler, razonsocial_persona, monto_item "
                + "FROM inmobiliaria.item INNER JOIN inmobiliaria.comprobantealquiler ON "
                + "item.id_comprobantealquiler_item=comprobantealquiler.id_comprobantealquiler "
                + "INNER JOIN inmobiliaria.contratoalquiler ON "
                + "id_contratoalquiler_comprobantealquiler=id_contratoalquiler "
                + "INNER JOIN inmobiliaria.persona ON id_inquilino_contratoalquiler=id_persona "
                + "WHERE tipo_comprobantealquiler='Liquidacion' "
                + "AND estado_comprobantealquiler='Aprobado' "
                + "AND descripcion_item='Administración' AND fecha_comprobantealquiler=?";
        List<LineaAdministracionDTO> lines = new ArrayList<LineaAdministracionDTO>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(date));
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    BigDecimal amount = result.getBigDecimal("monto_item");
                    lines.add(new LineaAdministracionDTO(
                            result.getInt("nro_comprobantealquiler"),
                            result.getString("razonsocial_persona"),
                            amount == null ? BigDecimal.ZERO : amount.negate()));
                }
            }
        }
        return lines;
    }
}
