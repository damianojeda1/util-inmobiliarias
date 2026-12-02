package inmobiliaria.contrato.service;

import inmobiliaria.contrato.dao.PanelAlquilerDAO;
import inmobiliaria.contrato.dto.AlquilerPanelDTO;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public final class PanelAlquilerService {
    private final PanelAlquilerDAO dao;
    private final JdbcTransactionManager transactionManager;

    public PanelAlquilerService(PanelAlquilerDAO dao, JdbcTransactionManager transactionManager) {
        if (dao == null || transactionManager == null) {
            throw new IllegalArgumentException("DAO y transacciones son obligatorios");
        }
        this.dao = dao;
        this.transactionManager = transactionManager;
    }

    public List<AlquilerPanelDTO> listarPendientes(final LocalDate today)
            throws ContratoAlquilerException {
        if (today == null) {
            throw new ContratoAlquilerException("La fecha actual es obligatoria");
        }
        return run(today);
    }

    public List<AlquilerPanelDTO> listarVigentes() throws ContratoAlquilerException {
        return run(null);
    }

    private List<AlquilerPanelDTO> run(final LocalDate date)
            throws ContratoAlquilerException {
        try {
            return transactionManager.execute(new TransactionalWork<List<AlquilerPanelDTO>>() {
                @Override
                public List<AlquilerPanelDTO> execute(Connection connection) throws SQLException {
                    return dao.findCurrent(connection, date);
                }
            });
        } catch (SQLException ex) {
            throw new ContratoAlquilerException(
                    "No se pudo consultar el panel de alquileres.", ex);
        }
    }
}
