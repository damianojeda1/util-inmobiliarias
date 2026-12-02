package inmobiliaria.facturacion.service;

import inmobiliaria.facturacion.dao.ReciboGeneralDAO;
import inmobiliaria.facturacion.dto.PagoComprobanteDTO;
import inmobiliaria.facturacion.dto.ReciboGeneralDTO;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

public final class ReciboGeneralService {
    private final ReciboGeneralDAO dao;
    private final JdbcTransactionManager transactionManager;

    public ReciboGeneralService(ReciboGeneralDAO dao, JdbcTransactionManager transactionManager) {
        if (dao == null || transactionManager == null) {
            throw new IllegalArgumentException("DAO y transactionManager son obligatorios");
        }
        this.dao = dao;
        this.transactionManager = transactionManager;
    }

    public int emitir(final ReciboGeneralDTO receipt) throws FacturacionException {
        validar(receipt);
        try {
            return transactionManager.execute(new TransactionalWork<Integer>() {
                @Override public Integer execute(Connection connection) throws SQLException {
                    dao.lockForIssue(connection);
                    if (dao.existsNumber(connection, receipt.getNumero())) {
                        throw new SQLException("Numero de recibo ya utilizado", "23505");
                    }
                    int id = dao.insertReceipt(connection, receipt);
                    for (PagoComprobanteDTO payment : receipt.getPagos()) {
                        dao.insertPayment(connection, id, receipt.getFecha(), payment);
                    }
                    return id;
                }
            });
        } catch (SQLException ex) {
            if ("23505".equals(ex.getSQLState())) {
                throw new FacturacionException("El numero de Recibo X ya fue utilizado. "
                        + "Actualizá la numeración e intentá nuevamente.", ex);
            }
            throw new FacturacionException("No se pudo emitir el Recibo X. "
                    + "No se aplicaron cambios.", ex);
        }
    }

    private void validar(ReciboGeneralDTO receipt) throws FacturacionException {
        if (receipt == null) throw new FacturacionException("El recibo es obligatorio");
        if (receipt.getNumero() <= 0 || receipt.getFecha() == null
                || receipt.getTotal() == null || receipt.getTotal().signum() <= 0
                || receipt.getIdCliente() <= 0 || receipt.getIdVendedor() <= 0) {
            throw new FacturacionException("Cabecera de Recibo X invalida");
        }
        if (receipt.getObservacion() == null || receipt.getObservacion().trim().isEmpty()
                || receipt.getObservacion().length() > 200 || receipt.getPagos() == null
                || receipt.getPagos().isEmpty()) {
            throw new FacturacionException("Concepto y pagos son obligatorios");
        }
        BigDecimal total = BigDecimal.ZERO;
        Set<String> types = new HashSet<String>();
        for (PagoComprobanteDTO payment : receipt.getPagos()) {
            if (payment == null || payment.getMonto() == null || payment.getMonto().signum() <= 0
                    || payment.getTipo() == null || payment.getTipo().trim().isEmpty()
                    || payment.getTipo().length() > 30 || !types.add(payment.getTipo())) {
                throw new FacturacionException("El recibo contiene un pago invalido o repetido");
            }
            total = total.add(payment.getMonto());
        }
        if (money(total).compareTo(money(receipt.getTotal())) != 0) {
            throw new FacturacionException("Los pagos no coinciden con el total del Recibo X");
        }
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
