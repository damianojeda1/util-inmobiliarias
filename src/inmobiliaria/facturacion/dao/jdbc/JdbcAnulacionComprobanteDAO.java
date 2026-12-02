package inmobiliaria.facturacion.dao.jdbc;

import inmobiliaria.facturacion.dao.AnulacionComprobanteDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class JdbcAnulacionComprobanteDAO implements AnulacionComprobanteDAO {
    @Override
    public int lockApprovedRentalReceipt(Connection connection, int idReceipt) throws SQLException {
        String sql = "SELECT id_contratoalquiler_comprobantealquiler "
                + "FROM inmobiliaria.comprobantealquiler "
                + "WHERE id_comprobantealquiler = ? "
                + "AND tipo_comprobantealquiler = 'Recibo de Alquiler' "
                + "AND estado_comprobantealquiler = 'Aprobado' FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idReceipt);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt(1) : 0;
            }
        }
    }

    @Override
    public boolean hasLaterApprovedRentalReceipt(Connection connection, int idReceipt,
            int idContract) throws SQLException {
        String sql = "SELECT 1 FROM inmobiliaria.comprobantealquiler actual "
                + "WHERE actual.id_comprobantealquiler = ? AND EXISTS ("
                + "SELECT 1 FROM inmobiliaria.comprobantealquiler posterior "
                + "WHERE posterior.id_contratoalquiler_comprobantealquiler = ? "
                + "AND posterior.tipo_comprobantealquiler = 'Recibo de Alquiler' "
                + "AND posterior.estado_comprobantealquiler = 'Aprobado' AND ("
                + "posterior.fecha_comprobantealquiler > actual.fecha_comprobantealquiler OR ("
                + "posterior.fecha_comprobantealquiler = actual.fecha_comprobantealquiler "
                + "AND posterior.id_comprobantealquiler > actual.id_comprobantealquiler)))";
        return exists(connection, sql, idReceipt, idContract);
    }

    @Override
    public boolean hasLiquidationLink(Connection connection, int idReceipt) throws SQLException {
        String sql = "SELECT 1 FROM inmobiliaria.comprobantealquiler "
                + "WHERE id_comprobantealquiler = ? AND COALESCE(id_comprobante_liquidacion, 0) <> 0";
        return exists(connection, sql, idReceipt);
    }

    @Override
    public void annulRentalReceipt(Connection connection, int idReceipt) throws SQLException {
        updateOne(connection, "UPDATE inmobiliaria.comprobantealquiler "
                + "SET estado_comprobantealquiler = 'Anulado' WHERE id_comprobantealquiler = ? "
                + "AND tipo_comprobantealquiler = 'Recibo de Alquiler' "
                + "AND estado_comprobantealquiler = 'Aprobado'", idReceipt);
    }

    @Override
    public void moveNextCollectionBackOneMonth(Connection connection, int idContract)
            throws SQLException {
        updateOne(connection, "UPDATE inmobiliaria.contratoalquiler SET "
                + "proximocobro_contratoalquiler = (proximocobro_contratoalquiler::date "
                + "- INTERVAL '1 month')::date WHERE id_contratoalquiler = ? "
                + "AND proximocobro_contratoalquiler IS NOT NULL", idContract);
    }

    @Override
    public boolean lockApprovedLiquidation(Connection connection, int idLiquidation)
            throws SQLException {
        return lockApprovedRentalDocument(connection, idLiquidation, "Liquidacion");
    }

    @Override
    public int countLinkedRentalReceipts(Connection connection, int idLiquidation)
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM inmobiliaria.comprobantealquiler "
                + "WHERE id_comprobante_liquidacion = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idLiquidation);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }

    @Override
    public void unlinkRentalReceipt(Connection connection, int idLiquidation) throws SQLException {
        String sql = "UPDATE inmobiliaria.comprobantealquiler SET id_comprobante_liquidacion = 0 "
                + "WHERE id_comprobante_liquidacion = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idLiquidation);
            statement.executeUpdate();
        }
    }

    @Override
    public void annulLiquidation(Connection connection, int idLiquidation) throws SQLException {
        updateOne(connection, "UPDATE inmobiliaria.comprobantealquiler "
                + "SET estado_comprobantealquiler = 'Anulado' WHERE id_comprobantealquiler = ? "
                + "AND tipo_comprobantealquiler = 'Liquidacion' "
                + "AND estado_comprobantealquiler = 'Aprobado'", idLiquidation);
    }

    @Override
    public boolean lockApprovedGeneralReceipt(Connection connection, int idReceipt)
            throws SQLException {
        String sql = "SELECT 1 FROM inmobiliaria.comprobante WHERE id_comprobante = ? "
                + "AND tipo_comprobante = 'Recibo X' AND estado_comprobante = 'Aprobado' FOR UPDATE";
        return exists(connection, sql, idReceipt);
    }

    @Override
    public void annulGeneralReceipt(Connection connection, int idReceipt) throws SQLException {
        updateOne(connection, "UPDATE inmobiliaria.comprobante SET estado_comprobante = 'Anulado' "
                + "WHERE id_comprobante = ? AND tipo_comprobante = 'Recibo X' "
                + "AND estado_comprobante = 'Aprobado'", idReceipt);
    }

    private boolean lockApprovedRentalDocument(Connection connection, int id, String type)
            throws SQLException {
        String sql = "SELECT 1 FROM inmobiliaria.comprobantealquiler "
                + "WHERE id_comprobantealquiler = ? AND tipo_comprobantealquiler = ? "
                + "AND estado_comprobantealquiler = 'Aprobado' FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.setString(2, type);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private boolean exists(Connection connection, String sql, int... parameters)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) statement.setInt(i + 1, parameters[i]);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private void updateOne(Connection connection, String sql, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("El comprobante cambio durante la anulacion", "P0001");
            }
        }
    }
}
