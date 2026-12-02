package inmobiliaria.contrato.service;

import inmobiliaria.contrato.dao.SelectorAlquilerDAO;
import inmobiliaria.contrato.dto.AlquilerSeleccionDTO;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public final class SelectorAlquilerService {
    private final SelectorAlquilerDAO dao;
    private final JdbcTransactionManager transactionManager;

    public SelectorAlquilerService(SelectorAlquilerDAO dao,
            JdbcTransactionManager transactionManager) {
        if (dao == null || transactionManager == null) {
            throw new IllegalArgumentException("DAO y transacciones son obligatorios");
        }
        this.dao = dao;
        this.transactionManager = transactionManager;
    }

    public List<AlquilerSeleccionDTO> listar(final String text, final boolean liquidation)
            throws ContratoAlquilerException {
        final String search = text == null ? "" : text.trim();
        if (search.length() > 100) {
            throw new ContratoAlquilerException("La búsqueda no puede superar 100 caracteres");
        }
        try {
            return transactionManager.execute(new TransactionalWork<List<AlquilerSeleccionDTO>>() {
                @Override
                public List<AlquilerSeleccionDTO> execute(Connection connection) throws SQLException {
                    return liquidation
                            ? dao.findWithPendingReceipts(connection, search)
                            : dao.findCurrent(connection, search);
                }
            });
        } catch (SQLException ex) {
            throw new ContratoAlquilerException("No se pudo consultar los alquileres.", ex);
        }
    }
}
