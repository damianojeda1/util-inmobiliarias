package inmobiliaria.facturacion.service;

import inmobiliaria.facturacion.dao.AnulacionComprobanteDAO;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import java.sql.Connection;
import java.sql.SQLException;

/** Anula comprobantes preservando sus registros y sus relaciones contables. */
public final class AnulacionComprobanteService {
    private final AnulacionComprobanteDAO dao;
    private final JdbcTransactionManager transactionManager;

    public AnulacionComprobanteService(AnulacionComprobanteDAO dao,
            JdbcTransactionManager transactionManager) {
        if (dao == null || transactionManager == null) {
            throw new IllegalArgumentException("DAO y transactionManager son obligatorios");
        }
        this.dao = dao;
        this.transactionManager = transactionManager;
    }

    public void anularReciboAlquiler(final int idReceipt) throws FacturacionException {
        validateId(idReceipt);
        execute(new TransactionalWork<Void>() {
            @Override public Void execute(Connection connection) throws SQLException {
                int idContract = dao.lockApprovedRentalReceipt(connection, idReceipt);
                if (idContract == 0) fail("El recibo no existe o ya no esta aprobado", "P1001");
                if (dao.hasLaterApprovedRentalReceipt(connection, idReceipt, idContract)) {
                    fail("Solo se puede anular el ultimo recibo aprobado del contrato", "P1002");
                }
                if (dao.hasLiquidationLink(connection, idReceipt)) {
                    fail("El recibo tiene una liquidacion vinculada", "P1003");
                }
                dao.annulRentalReceipt(connection, idReceipt);
                dao.moveNextCollectionBackOneMonth(connection, idContract);
                return null;
            }
        });
    }

    public void anularLiquidacion(final int idLiquidation) throws FacturacionException {
        validateId(idLiquidation);
        execute(new TransactionalWork<Void>() {
            @Override public Void execute(Connection connection) throws SQLException {
                if (!dao.lockApprovedLiquidation(connection, idLiquidation)) {
                    fail("La liquidacion no existe o ya no esta aprobada", "P1001");
                }
                int links = dao.countLinkedRentalReceipts(connection, idLiquidation);
                if (links > 1) fail("La liquidacion tiene mas de un recibo vinculado", "P1004");
                dao.unlinkRentalReceipt(connection, idLiquidation);
                dao.annulLiquidation(connection, idLiquidation);
                return null;
            }
        });
    }

    public void anularReciboGeneral(final int idReceipt) throws FacturacionException {
        validateId(idReceipt);
        execute(new TransactionalWork<Void>() {
            @Override public Void execute(Connection connection) throws SQLException {
                if (!dao.lockApprovedGeneralReceipt(connection, idReceipt)) {
                    fail("El recibo no existe o ya no esta aprobado", "P1001");
                }
                dao.annulGeneralReceipt(connection, idReceipt);
                return null;
            }
        });
    }

    private void execute(TransactionalWork<Void> work) throws FacturacionException {
        try {
            transactionManager.execute(work);
        } catch (SQLException ex) {
            if (ex.getSQLState() != null && ex.getSQLState().startsWith("P10")) {
                throw new FacturacionException(ex.getMessage(), ex);
            }
            throw new FacturacionException(
                    "No se pudo anular el comprobante. No se aplicaron cambios.", ex);
        }
    }

    private void validateId(int id) throws FacturacionException {
        if (id <= 0) throw new FacturacionException("El identificador del comprobante es invalido");
    }

    private static void fail(String message, String state) throws SQLException {
        throw new SQLException(message, state);
    }
}
