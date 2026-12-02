package inmobiliaria.facturacion.dao;

import inmobiliaria.facturacion.dto.PagoComprobanteDTO;
import inmobiliaria.facturacion.dto.ReciboGeneralDTO;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

public final class JdbcReciboGeneralDAO implements ReciboGeneralDAO {
    private static final String TYPE = "Recibo X";

    @Override public void lockForIssue(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("LOCK TABLE inmobiliaria.comprobante IN SHARE ROW EXCLUSIVE MODE");
        }
    }

    @Override public boolean existsNumber(Connection connection, int number) throws SQLException {
        String sql = "SELECT 1 FROM inmobiliaria.comprobante "
                + "WHERE tipo_comprobante = ? AND nro_comprobante = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, TYPE);
            statement.setInt(2, number);
            try (ResultSet result = statement.executeQuery()) { return result.next(); }
        }
    }

    @Override public int insertReceipt(Connection connection, ReciboGeneralDTO receipt)
            throws SQLException {
        String sql = "INSERT INTO inmobiliaria.comprobante "
                + "(tipo_comprobante, nro_comprobante, total_comprobante, fecha_comprobante, "
                + "id_cliente_comprobante, id_vendedor_comprobante, observacion_comprobante) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id_comprobante";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, TYPE);
            statement.setInt(2, receipt.getNumero());
            statement.setBigDecimal(3, receipt.getTotal());
            statement.setDate(4, Date.valueOf(receipt.getFecha()));
            statement.setInt(5, receipt.getIdCliente());
            statement.setInt(6, receipt.getIdVendedor());
            statement.setString(7, receipt.getObservacion());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) throw new SQLException("El INSERT no devolvio el recibo");
                return result.getInt(1);
            }
        }
    }

    @Override public void insertPayment(Connection connection, int idReceipt, LocalDate date,
            PagoComprobanteDTO payment) throws SQLException {
        String sql = "INSERT INTO inmobiliaria.pago "
                + "(id_comprobante_pago, tipo_pago, monto_pago, fecha_pago) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idReceipt);
            statement.setString(2, payment.getTipo());
            statement.setBigDecimal(3, payment.getMonto());
            statement.setDate(4, Date.valueOf(date));
            statement.executeUpdate();
        }
    }
}
