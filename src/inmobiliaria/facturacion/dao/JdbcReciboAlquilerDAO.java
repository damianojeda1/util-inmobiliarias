package inmobiliaria.facturacion.dao;

import inmobiliaria.facturacion.dto.ItemComprobanteDTO;
import inmobiliaria.facturacion.dto.PagoComprobanteDTO;
import inmobiliaria.facturacion.dto.ReciboAlquilerDTO;
import inmobiliaria.facturacion.dto.ServicioComprobanteDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class JdbcReciboAlquilerDAO implements ReciboAlquilerDAO {
    private static final String TYPE = "Recibo de Alquiler";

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

    @Override public void lockContract(Connection connection, int idContract) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM inmobiliaria.contratoalquiler WHERE id_contratoalquiler = ? FOR UPDATE")) {
            statement.setInt(1, idContract);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) throw new SQLException("No se encontro el contrato " + idContract);
            }
        }
    }

    @Override public int insertReceipt(Connection connection, ReciboAlquilerDTO receipt)
            throws SQLException {
        String sql = "INSERT INTO inmobiliaria.comprobantealquiler "
                + "(tipo_comprobantealquiler, nro_comprobantealquiler, total_comprobantealquiler, "
                + "fecha_comprobantealquiler, id_contratoalquiler_comprobantealquiler, "
                + "id_vendedor_comprobantealquiler, observacion_comprobantealquiler) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id_comprobantealquiler";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, TYPE);
            statement.setInt(2, receipt.getNumero());
            statement.setBigDecimal(3, receipt.getTotal());
            statement.setDate(4, Date.valueOf(receipt.getFecha()));
            statement.setInt(5, receipt.getIdContrato());
            statement.setInt(6, receipt.getIdVendedor());
            statement.setString(7, receipt.getObservacion());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) throw new SQLException("El INSERT no devolvio el comprobante");
                return result.getInt(1);
            }
        }
    }

    @Override public void insertItem(Connection connection, int idReceipt, ItemComprobanteDTO item)
            throws SQLException {
        String sql = "INSERT INTO inmobiliaria.item "
                + "(descripcion_item, fecha_item, monto_item, id_comprobantealquiler_item) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, item.getDescripcion());
            statement.setDate(2, Date.valueOf(item.getFecha()));
            statement.setBigDecimal(3, item.getMonto());
            statement.setInt(4, idReceipt);
            statement.executeUpdate();
        }
    }

    @Override public void insertPayment(Connection connection, int idReceipt,
            java.time.LocalDate date, PagoComprobanteDTO payment) throws SQLException {
        String sql = "INSERT INTO inmobiliaria.pagoalquiler "
                + "(id_comprobantealquiler_pagoalquiler, tipo_pagoalquiler, monto_pagoalquiler, "
                + "fecha_pagoalquiler) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idReceipt);
            statement.setString(2, payment.getTipo());
            statement.setBigDecimal(3, payment.getMonto());
            statement.setDate(4, Date.valueOf(date));
            statement.executeUpdate();
        }
    }

    @Override public void insertService(Connection connection, int idReceipt,
            ServicioComprobanteDTO service) throws SQLException {
        String sql = "INSERT INTO inmobiliaria.serviciocomprobante "
                + "(id_servicio_serviciocomprobante, id_comprobante_serviciocomprobante, "
                + "estado_serviciocomprobante) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, service.getIdServicio());
            statement.setInt(2, idReceipt);
            statement.setInt(3, service.getEstado());
            statement.executeUpdate();
        }
    }

    @Override public void replaceBalanceForNegativeReceipt(Connection connection, int idContract,
            BigDecimal balance) throws SQLException {
        updateAmount(connection, "UPDATE inmobiliaria.contratoalquiler "
                + "SET saldo_contratoalquiler = ? WHERE id_contratoalquiler = ?", balance, idContract);
    }

    @Override public void addBalanceAdjustment(Connection connection, int idContract,
            BigDecimal amount) throws SQLException {
        updateAmount(connection, "UPDATE inmobiliaria.contratoalquiler "
                + "SET saldo_contratoalquiler = saldo_contratoalquiler + ? "
                + "WHERE id_contratoalquiler = ?", amount, idContract);
    }

    private void updateAmount(Connection connection, String sql, BigDecimal amount, int idContract)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, amount);
            statement.setInt(2, idContract);
            requireOne(statement.executeUpdate(), idContract);
        }
    }

    @Override public void advanceCollectionPeriod(Connection connection, int idContract)
            throws SQLException {
        String contractSql = "UPDATE inmobiliaria.contratoalquiler SET "
                + "proximocobro_contratoalquiler = proximocobro_contratoalquiler + INTERVAL '1 MONTH', "
                + "estado_contratoalquiler = CASE WHEN proximocobro_contratoalquiler + INTERVAL '1 MONTH' "
                + "> fin_contratoalquiler THEN 'Finalizado' ELSE estado_contratoalquiler END "
                + "WHERE id_contratoalquiler = ?";
        try (PreparedStatement statement = connection.prepareStatement(contractSql)) {
            statement.setInt(1, idContract);
            requireOne(statement.executeUpdate(), idContract);
        }
        String propertySql = "UPDATE inmobiliaria.inmueble SET estado_inmueble = 'Finalizado' "
                + "WHERE id_inmueble = (SELECT id_inmueble_contratoalquiler "
                + "FROM inmobiliaria.contratoalquiler WHERE id_contratoalquiler = ? "
                + "AND proximocobro_contratoalquiler > fin_contratoalquiler)";
        try (PreparedStatement statement = connection.prepareStatement(propertySql)) {
            statement.setInt(1, idContract);
            statement.executeUpdate();
        }
    }

    private void requireOne(int affected, int idContract) throws SQLException {
        if (affected != 1) throw new SQLException("No se encontro el contrato " + idContract);
    }
}
