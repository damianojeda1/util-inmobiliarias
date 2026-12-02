package inmobiliaria.facturacion.dao;

import inmobiliaria.facturacion.dto.ItemComprobanteDTO;
import inmobiliaria.facturacion.dto.LiquidacionDTO;
import inmobiliaria.facturacion.dto.PagoComprobanteDTO;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

public final class JdbcLiquidacionDAO implements LiquidacionDAO {
    private static final String TYPE = "Liquidacion";

    @Override public void lockForIssue(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("LOCK TABLE inmobiliaria.comprobantealquiler IN SHARE ROW EXCLUSIVE MODE");
        }
    }

    @Override public boolean existsNumber(Connection connection, int number) throws SQLException {
        String sql = "SELECT 1 FROM inmobiliaria.comprobantealquiler "
                + "WHERE tipo_comprobantealquiler = ? AND nro_comprobantealquiler = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, TYPE);
            statement.setInt(2, number);
            try (ResultSet result = statement.executeQuery()) { return result.next(); }
        }
    }

    @Override public boolean lockAvailableSource(Connection connection, int idReceipt, int idContract)
            throws SQLException {
        String sql = "SELECT 1 FROM inmobiliaria.comprobantealquiler "
                + "WHERE id_comprobantealquiler = ? AND id_contratoalquiler_comprobantealquiler = ? "
                + "AND tipo_comprobantealquiler = 'Recibo de Alquiler' "
                + "AND estado_comprobantealquiler = 'Aprobado' "
                + "AND id_comprobante_liquidacion = 0 FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idReceipt);
            statement.setInt(2, idContract);
            try (ResultSet result = statement.executeQuery()) { return result.next(); }
        }
    }

    @Override public int insertLiquidation(Connection connection, LiquidacionDTO liquidation)
            throws SQLException {
        String sql = "INSERT INTO inmobiliaria.comprobantealquiler "
                + "(tipo_comprobantealquiler, nro_comprobantealquiler, total_comprobantealquiler, "
                + "fecha_comprobantealquiler, id_contratoalquiler_comprobantealquiler, "
                + "id_vendedor_comprobantealquiler, observacion_comprobantealquiler) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id_comprobantealquiler";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, TYPE);
            statement.setInt(2, liquidation.getNumero());
            statement.setBigDecimal(3, liquidation.getTotal());
            statement.setDate(4, Date.valueOf(liquidation.getFecha()));
            statement.setInt(5, liquidation.getIdContrato());
            statement.setInt(6, liquidation.getIdVendedor());
            statement.setString(7, liquidation.getObservacion());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) throw new SQLException("El INSERT no devolvio la liquidacion");
                return result.getInt(1);
            }
        }
    }

    @Override public void associateSource(Connection connection, int idReceipt, int idContract,
            int idLiquidation) throws SQLException {
        String sql = "UPDATE inmobiliaria.comprobantealquiler SET id_comprobante_liquidacion = ? "
                + "WHERE id_comprobantealquiler = ? AND id_contratoalquiler_comprobantealquiler = ? "
                + "AND tipo_comprobantealquiler = 'Recibo de Alquiler' "
                + "AND estado_comprobantealquiler = 'Aprobado' AND id_comprobante_liquidacion = 0";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idLiquidation);
            statement.setInt(2, idReceipt);
            statement.setInt(3, idContract);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("El recibo de origen dejo de estar disponible");
            }
        }
    }

    @Override public void insertItem(Connection connection, int idLiquidation, ItemComprobanteDTO item)
            throws SQLException {
        String sql = "INSERT INTO inmobiliaria.item "
                + "(descripcion_item, fecha_item, monto_item, id_comprobantealquiler_item) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, item.getDescripcion());
            statement.setDate(2, Date.valueOf(item.getFecha()));
            statement.setBigDecimal(3, item.getMonto());
            statement.setInt(4, idLiquidation);
            statement.executeUpdate();
        }
    }

    @Override public void insertPayment(Connection connection, int idLiquidation, LocalDate date,
            PagoComprobanteDTO payment) throws SQLException {
        String sql = "INSERT INTO inmobiliaria.pagoalquiler "
                + "(id_comprobantealquiler_pagoalquiler, tipo_pagoalquiler, monto_pagoalquiler, "
                + "fecha_pagoalquiler) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idLiquidation);
            statement.setString(2, payment.getTipo());
            statement.setBigDecimal(3, payment.getMonto());
            statement.setDate(4, Date.valueOf(date));
            statement.executeUpdate();
        }
    }
}
