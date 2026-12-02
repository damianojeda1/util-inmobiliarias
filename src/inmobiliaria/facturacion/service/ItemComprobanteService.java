package inmobiliaria.facturacion.service;

import inmobiliaria.facturacion.dao.ItemComprobanteDAO;
import inmobiliaria.facturacion.dto.ItemComprobanteDTO;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public final class ItemComprobanteService {
    private final ItemComprobanteDAO dao;
    private final JdbcTransactionManager transactionManager;

    public ItemComprobanteService(ItemComprobanteDAO dao,
            JdbcTransactionManager transactionManager) {
        this.dao = dao;
        this.transactionManager = transactionManager;
    }

    public List<ItemComprobanteDTO> listar(final int idComprobante)
            throws FacturacionException {
        if (idComprobante <= 0) {
            throw new FacturacionException("El comprobante no es válido");
        }
        try {
            return transactionManager.execute(
                    new TransactionalWork<List<ItemComprobanteDTO>>() {
                public List<ItemComprobanteDTO> execute(Connection connection)
                        throws SQLException {
                    return dao.findByComprobanteAlquiler(connection, idComprobante);
                }
            });
        } catch (SQLException ex) {
            throw new FacturacionException(
                    "No se pudieron cargar los ítems del comprobante", ex);
        }
    }
}
