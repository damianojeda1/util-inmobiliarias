package inmobiliaria.contabilidad.dao;

import inmobiliaria.contabilidad.dto.LineaAdministracionDTO;
import inmobiliaria.contabilidad.dto.LineaCajaDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface CajaDiariaDAO {
    List<LineaCajaDTO> findLines(Connection connection, LocalDate date) throws SQLException;
    List<LineaAdministracionDTO> findAdministrationLines(Connection connection, LocalDate date)
            throws SQLException;
}
