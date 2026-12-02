package inmobiliaria.contabilidad.dao;

import inmobiliaria.contabilidad.dto.CabeceraCuentaContratoDTO;
import inmobiliaria.contabilidad.dto.MovimientoContratoDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface CuentaContratoDAO {
    CabeceraCuentaContratoDTO findHeader(Connection connection, int contractNumber)
            throws SQLException;
    List<MovimientoContratoDTO> findMovements(Connection connection, int contractNumber,
            LocalDate from, LocalDate to) throws SQLException;
}
