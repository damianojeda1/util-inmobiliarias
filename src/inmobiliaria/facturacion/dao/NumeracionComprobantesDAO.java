package inmobiliaria.facturacion.dao;

import inmobiliaria.facturacion.dto.NumeracionComprobantesDTO;
import java.sql.Connection;
import java.sql.SQLException;

public interface NumeracionComprobantesDAO {
    NumeracionComprobantesDTO findNextNumbers(Connection connection)
            throws SQLException;
}
