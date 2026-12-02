package inmobiliaria.contabilidad.dao.jdbc;

import inmobiliaria.contabilidad.dao.BalanceCajaDAO;
import inmobiliaria.contabilidad.dto.BalanceCajaDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class JdbcBalanceCajaDAO implements BalanceCajaDAO {
    public boolean isSupported(Connection connection) throws SQLException {
        String sql = "SELECT COUNT(*) FROM information_schema.columns "
                + "WHERE table_schema=? AND table_name=? "
                + "AND column_name IN (?,?,?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "inmobiliaria");
            statement.setString(2, "cajadiaria");
            statement.setString(3, "fecha_cajadiaria");
            statement.setString(4, "apertura_cajadiaria");
            statement.setString(5, "cierre_cajadiaria");
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1) == 3;
            }
        }
    }

    public List<BalanceCajaDTO> findBetween(Connection connection, LocalDate desde,
            LocalDate hasta) throws SQLException {
        List<BalanceCajaDTO> balances = new ArrayList<BalanceCajaDTO>();
        String sql = "SELECT fecha_cajadiaria, apertura_cajadiaria, cierre_cajadiaria "
                + "FROM inmobiliaria.cajadiaria WHERE fecha_cajadiaria BETWEEN ? AND ? "
                + "ORDER BY fecha_cajadiaria";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, java.sql.Date.valueOf(desde));
            statement.setDate(2, java.sql.Date.valueOf(hasta));
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    balances.add(new BalanceCajaDTO(result.getDate(1).toLocalDate(),
                            nonNull(result.getBigDecimal(2)), nonNull(result.getBigDecimal(3))));
                }
            }
        }
        return balances;
    }
    private BigDecimal nonNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
