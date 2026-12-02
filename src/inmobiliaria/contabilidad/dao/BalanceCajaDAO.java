package inmobiliaria.contabilidad.dao;

import inmobiliaria.contabilidad.dto.BalanceCajaDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface BalanceCajaDAO {
    boolean isSupported(Connection connection) throws SQLException;
    List<BalanceCajaDTO> findBetween(Connection connection, LocalDate desde,
            LocalDate hasta) throws SQLException;
}
