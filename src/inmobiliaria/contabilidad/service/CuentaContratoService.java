package inmobiliaria.contabilidad.service;

import inmobiliaria.contabilidad.dao.CuentaContratoDAO;
import inmobiliaria.contabilidad.dto.CabeceraCuentaContratoDTO;
import inmobiliaria.contabilidad.dto.CuentaContratoDTO;
import inmobiliaria.contabilidad.dto.MovimientoContratoDTO;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public final class CuentaContratoService {
    private final CuentaContratoDAO dao;
    private final JdbcTransactionManager transactionManager;

    public CuentaContratoService(CuentaContratoDAO dao, JdbcTransactionManager transactionManager) {
        if (dao == null || transactionManager == null) {
            throw new IllegalArgumentException("DAO y transactionManager son obligatorios");
        }
        this.dao = dao;
        this.transactionManager = transactionManager;
    }

    public CuentaContratoDTO consultar(final int contractNumber, final LocalDate from,
            final LocalDate to) throws CuentaContratoException {
        if (contractNumber <= 0) throw new CuentaContratoException("Numero de contrato invalido");
        if (from != null && to != null && from.isAfter(to)) {
            throw new CuentaContratoException("Fecha desde debe ser menor o igual a Fecha Hasta.");
        }
        try {
            return transactionManager.execute(new TransactionalWork<CuentaContratoDTO>() {
                @Override public CuentaContratoDTO execute(Connection connection) throws SQLException {
                    CabeceraCuentaContratoDTO header = dao.findHeader(connection, contractNumber);
                    if (header == null) throw new SQLException("El contrato ya no existe", "P3001");
                    List<MovimientoContratoDTO> movements = dao.findMovements(connection,
                            contractNumber, from, to);
                    return new CuentaContratoDTO(header, movements);
                }
            });
        } catch (SQLException ex) {
            if ("P3001".equals(ex.getSQLState())) {
                throw new CuentaContratoException(ex.getMessage(), ex);
            }
            throw new CuentaContratoException("No se pudo consultar la cuenta del contrato.", ex);
        }
    }
}
