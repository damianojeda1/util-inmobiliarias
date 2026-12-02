package inmobiliaria.contabilidad.service;

import inmobiliaria.contabilidad.dao.BalanceCajaDAO;
import inmobiliaria.contabilidad.dto.BalanceCajaDTO;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public final class BalanceCajaService {
    private final BalanceCajaDAO dao;
    private final JdbcTransactionManager transactionManager;
    public BalanceCajaService(BalanceCajaDAO dao, JdbcTransactionManager transactionManager) {
        this.dao = dao;
        this.transactionManager = transactionManager;
    }
    public List<BalanceCajaDTO> consultar(final LocalDate desde, final LocalDate hasta)
            throws CajaDiariaException {
        if (desde == null || hasta == null) {
            throw new CajaDiariaException("Las fechas del balance son obligatorias");
        }
        if (desde.isAfter(hasta)) {
            throw new CajaDiariaException("La fecha desde no puede ser posterior a la fecha hasta");
        }
        try {
            return transactionManager.execute(new TransactionalWork<List<BalanceCajaDTO>>() {
                public List<BalanceCajaDTO> execute(Connection connection) throws SQLException {
                    if (!dao.isSupported(connection)) {
                        throw new SQLException("La instalación no contiene el historial de apertura y cierre de caja");
                    }
                    return dao.findBetween(connection, desde, hasta);
                }
            });
        } catch (SQLException ex) {
            throw new CajaDiariaException("No se pudo consultar el balance de cajas: "
                    + ex.getMessage(), ex);
        }
    }
}
