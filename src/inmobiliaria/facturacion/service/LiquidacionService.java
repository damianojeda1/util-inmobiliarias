package inmobiliaria.facturacion.service;

import inmobiliaria.facturacion.dao.LiquidacionDAO;
import inmobiliaria.facturacion.dto.ItemComprobanteDTO;
import inmobiliaria.facturacion.dto.LiquidacionDTO;
import inmobiliaria.facturacion.dto.PagoComprobanteDTO;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

public final class LiquidacionService {
    private final LiquidacionDAO dao;
    private final JdbcTransactionManager transactionManager;

    public LiquidacionService(LiquidacionDAO dao, JdbcTransactionManager transactionManager) {
        if (dao == null || transactionManager == null) {
            throw new IllegalArgumentException("DAO y transactionManager son obligatorios");
        }
        this.dao = dao;
        this.transactionManager = transactionManager;
    }

    public int emitir(final LiquidacionDTO liquidation) throws FacturacionException {
        validar(liquidation);
        try {
            return transactionManager.execute(new TransactionalWork<Integer>() {
                @Override public Integer execute(Connection connection) throws SQLException {
                    dao.lockForIssue(connection);
                    if (dao.existsNumber(connection, liquidation.getNumero())) {
                        throw new SQLException("Numero de liquidacion ya utilizado", "23505");
                    }
                    if (!dao.lockAvailableSource(connection, liquidation.getIdReciboOrigen(),
                            liquidation.getIdContrato())) {
                        throw new SQLException("El recibo de origen no esta disponible", "P0001");
                    }
                    int id = dao.insertLiquidation(connection, liquidation);
                    dao.associateSource(connection, liquidation.getIdReciboOrigen(),
                            liquidation.getIdContrato(), id);
                    for (ItemComprobanteDTO item : liquidation.getItems()) {
                        dao.insertItem(connection, id, item);
                    }
                    for (PagoComprobanteDTO payment : liquidation.getPagos()) {
                        dao.insertPayment(connection, id, liquidation.getFecha(), payment);
                    }
                    return id;
                }
            });
        } catch (SQLException ex) {
            if ("23505".equals(ex.getSQLState())) {
                throw new FacturacionException("El numero de liquidacion ya fue utilizado. "
                        + "Actualizá la numeración e intentá nuevamente.", ex);
            }
            if ("P0001".equals(ex.getSQLState())) {
                throw new FacturacionException("El recibo de origen fue anulado, ya fue liquidado "
                        + "o pertenece a otro contrato.", ex);
            }
            throw new FacturacionException(
                    "No se pudo emitir la liquidacion. No se aplicaron cambios.", ex);
        }
    }

    private void validar(LiquidacionDTO liquidation) throws FacturacionException {
        if (liquidation == null) throw new FacturacionException("La liquidacion es obligatoria");
        if (liquidation.getNumero() <= 0 || liquidation.getIdContrato() <= 0
                || liquidation.getIdVendedor() <= 0 || liquidation.getIdReciboOrigen() <= 0
                || liquidation.getFecha() == null || liquidation.getTotal() == null
                || liquidation.getTotal().signum() == 0) {
            throw new FacturacionException("Cabecera de liquidacion invalida");
        }
        if (liquidation.getObservacion() != null && liquidation.getObservacion().length() > 200) {
            throw new FacturacionException("La observacion supera los 200 caracteres");
        }
        if (liquidation.getItems() == null || liquidation.getItems().isEmpty()
                || liquidation.getPagos() == null) {
            throw new FacturacionException("Items y pagos son obligatorios");
        }
        BigDecimal itemTotal = BigDecimal.ZERO;
        for (ItemComprobanteDTO item : liquidation.getItems()) {
            if (item == null || item.getFecha() == null || item.getMonto() == null
                    || item.getDescripcion() == null || item.getDescripcion().trim().isEmpty()
                    || item.getDescripcion().length() > 100) {
                throw new FacturacionException("La liquidacion contiene un item invalido");
            }
            itemTotal = itemTotal.add(item.getMonto());
        }
        if (money(itemTotal).compareTo(money(liquidation.getTotal())) != 0) {
            throw new FacturacionException("El total de la liquidacion no coincide con sus items");
        }
        BigDecimal paymentTotal = BigDecimal.ZERO;
        Set<String> types = new HashSet<String>();
        for (PagoComprobanteDTO payment : liquidation.getPagos()) {
            if (payment == null || payment.getMonto() == null || payment.getMonto().signum() <= 0
                    || payment.getTipo() == null || payment.getTipo().trim().isEmpty()
                    || payment.getTipo().length() > 30 || !types.add(payment.getTipo())) {
                throw new FacturacionException("La liquidacion contiene un pago invalido o repetido");
            }
            paymentTotal = paymentTotal.add(payment.getMonto());
        }
        if (money(paymentTotal).compareTo(money(
                liquidation.getTotal().max(BigDecimal.ZERO))) != 0) {
            throw new FacturacionException("Los pagos no coinciden con el total de la liquidacion");
        }
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
