package inmobiliaria.facturacion.service;

import inmobiliaria.facturacion.dao.NumeracionComprobantesDAO;
import inmobiliaria.facturacion.dto.NumeracionComprobantesDTO;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import java.sql.Connection;
import java.sql.SQLException;

public final class NumeracionComprobantesService {
    private final NumeracionComprobantesDAO dao;
    private final JdbcTransactionManager transactionManager;

    public NumeracionComprobantesService(NumeracionComprobantesDAO dao,
            JdbcTransactionManager transactionManager) {
        if (dao == null || transactionManager == null) {
            throw new IllegalArgumentException("DAO y transacciones son obligatorios");
        }
        this.dao = dao;
        this.transactionManager = transactionManager;
    }

    public NumeracionComprobantesDTO obtenerSiguientes()
            throws FacturacionException {
        try {
            return transactionManager.execute(
                    new TransactionalWork<NumeracionComprobantesDTO>() {
                @Override
                public NumeracionComprobantesDTO execute(Connection connection)
                        throws SQLException {
                    return dao.findNextNumbers(connection);
                }
            });
        } catch (SQLException ex) {
            throw new FacturacionException(
                    "No se pudo calcular la numeración de comprobantes", ex);
        }
    }
}
