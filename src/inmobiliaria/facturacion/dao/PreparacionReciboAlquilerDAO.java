package inmobiliaria.facturacion.dao;

import inmobiliaria.facturacion.dto.DatosPreparacionReciboAlquilerDTO;
import java.sql.Connection;
import java.sql.SQLException;

public interface PreparacionReciboAlquilerDAO {
    DatosPreparacionReciboAlquilerDTO findByContract(Connection connection, int idContrato)
            throws SQLException;
}
