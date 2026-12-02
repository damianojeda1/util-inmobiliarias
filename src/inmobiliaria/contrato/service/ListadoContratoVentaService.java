package inmobiliaria.contrato.service;

import inmobiliaria.contrato.dao.ListadoContratoVentaDAO;
import inmobiliaria.contrato.dto.ContratoVentaListadoDTO;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public final class ListadoContratoVentaService {
    private final ListadoContratoVentaDAO dao;
    private final JdbcTransactionManager transactionManager;
    public ListadoContratoVentaService(ListadoContratoVentaDAO dao,
            JdbcTransactionManager transactionManager) {
        this.dao = dao;
        this.transactionManager = transactionManager;
    }
    public List<ContratoVentaListadoDTO> listar(final String filtro)
            throws ContratoAlquilerException {
        try {
            return transactionManager.execute(
                    new TransactionalWork<List<ContratoVentaListadoDTO>>() {
                public List<ContratoVentaListadoDTO> execute(Connection connection)
                        throws SQLException {
                    return dao.findAll(connection, filtro == null ? "" : filtro.trim());
                }
            });
        } catch (SQLException ex) {
            throw new ContratoAlquilerException(
                    "No se pudieron cargar los contratos de venta", ex);
        }
    }
}
