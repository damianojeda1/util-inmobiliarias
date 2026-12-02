package inmobiliaria.reajuste.dao;

import inmobiliaria.reajuste.dto.EstadoReajusteDTO;
import inmobiliaria.reajuste.dto.ReajusteConfirmadoDTO;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class JdbcReajusteAlquilerDAO implements ReajusteAlquilerDAO {

    @Override
    public EstadoReajusteDTO findEstado(Connection connection, int idContrato, boolean bloquear)
            throws SQLException {
        String contratoSql = "SELECT monto_contratoalquiler, reajuste_contratoalquiler, "
                + "tiemporeajuste_contratoalquiler, fecha_contratoalquiler, fin_contratoalquiler, "
                + "proximocobro_contratoalquiler FROM inmobiliaria.contratoalquiler "
                + "WHERE id_contratoalquiler = ?" + (bloquear ? " FOR UPDATE" : "");
        try (PreparedStatement statement = connection.prepareStatement(contratoSql)) {
            statement.setInt(1, idContrato);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) return null;
                EstadoReajusteDTO base = new EstadoReajusteDTO(idContrato,
                        rs.getBigDecimal("monto_contratoalquiler"),
                        rs.getBigDecimal("reajuste_contratoalquiler"),
                        rs.getInt("tiemporeajuste_contratoalquiler"),
                        rs.getDate("fecha_contratoalquiler").toLocalDate(),
                        rs.getDate("fin_contratoalquiler").toLocalDate(),
                        rs.getDate("proximocobro_contratoalquiler").toLocalDate(),
                        null, null, null);
                return completarHistorial(connection, base);
            }
        }
    }

    private EstadoReajusteDTO completarHistorial(Connection connection, EstadoReajusteDTO base)
            throws SQLException {
        String sql = "SELECT importe_importealquiler, fecha_importealquiler, "
                + "proximoajuste_importealquiler FROM inmobiliaria.importealquiler "
                + "WHERE id_contratoalquiler_importealquiler = ? "
                + "ORDER BY fecha_importealquiler DESC, id_importealquiler DESC LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, base.getIdContrato());
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) return base;
                return new EstadoReajusteDTO(base.getIdContrato(), base.getMontoInicial(),
                        base.getPorcentaje(), base.getMesesReajuste(), base.getFechaInicio(),
                        base.getFechaFin(), base.getProximoCobro(),
                        rs.getBigDecimal("importe_importealquiler"),
                        rs.getDate("fecha_importealquiler").toLocalDate(),
                        rs.getDate("proximoajuste_importealquiler").toLocalDate());
            }
        }
    }

    @Override
    public void insertImporteInicial(Connection connection, EstadoReajusteDTO estado) throws SQLException {
        insert(connection, estado.getIdContrato(), estado.getMontoInicial(), estado.getFechaInicio(),
                estado.getFechaInicio().plusMonths(estado.getMesesReajuste()));
    }

    @Override
    public void insertReajuste(Connection connection, int idContrato, ReajusteConfirmadoDTO reajuste)
            throws SQLException {
        insert(connection, idContrato, reajuste.getImporte(), reajuste.getFechaVigencia(),
                reajuste.getProximoAjuste());
    }

    private void insert(Connection connection, int idContrato, java.math.BigDecimal importe,
            java.time.LocalDate fecha, java.time.LocalDate proximo) throws SQLException {
        String sql = "INSERT INTO inmobiliaria.importealquiler "
                + "(importe_importealquiler, fecha_importealquiler, proximoajuste_importealquiler, "
                + "id_contratoalquiler_importealquiler) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, importe);
            statement.setDate(2, Date.valueOf(fecha));
            statement.setDate(3, Date.valueOf(proximo));
            statement.setInt(4, idContrato);
            statement.executeUpdate();
        }
    }

    @Override
    public void updateEstadoActual(Connection connection, int idContrato,
            ReajusteConfirmadoDTO ultimo) throws SQLException {
        String sql = "UPDATE inmobiliaria.contratoalquiler SET montoactual_contratoalquiler = ?, "
                + "proximoajuste_contratoalquiler = ? WHERE id_contratoalquiler = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, ultimo.getImporte());
            statement.setDate(2, Date.valueOf(ultimo.getProximoAjuste()));
            statement.setInt(3, idContrato);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("No se encontro el contrato " + idContrato);
            }
        }
    }
}
