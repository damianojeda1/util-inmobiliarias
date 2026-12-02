package inmobiliaria.facturacion.service;

import inmobiliaria.facturacion.dao.ReciboAlquilerDAO;
import inmobiliaria.facturacion.dto.ItemComprobanteDTO;
import inmobiliaria.facturacion.dto.PagoComprobanteDTO;
import inmobiliaria.facturacion.dto.ReciboAlquilerDTO;
import inmobiliaria.facturacion.dto.ServicioComprobanteDTO;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

/** Emite un recibo de alquiler completo o no deja ninguna escritura. */
public final class ReciboAlquilerService {
    private static final String BALANCE_DISCOUNT = "Bonificacion saldo anterior";
    private final ReciboAlquilerDAO dao;
    private final JdbcTransactionManager transactionManager;

    public ReciboAlquilerService(ReciboAlquilerDAO dao, JdbcTransactionManager transactionManager) {
        if (dao == null || transactionManager == null) {
            throw new IllegalArgumentException("DAO y transactionManager son obligatorios");
        }
        this.dao = dao;
        this.transactionManager = transactionManager;
    }

    public int emitir(final ReciboAlquilerDTO receipt) throws FacturacionException {
        validar(receipt);
        try {
            return transactionManager.execute(new TransactionalWork<Integer>() {
                @Override public Integer execute(Connection connection) throws SQLException {
                    dao.lockForIssue(connection);
                    if (dao.existsNumber(connection, receipt.getNumero())) {
                        throw new SQLException("Ya existe el recibo de alquiler numero "
                                + receipt.getNumero(), "23505");
                    }
                    dao.lockContract(connection, receipt.getIdContrato());
                    int idReceipt = dao.insertReceipt(connection, receipt);
                    BigDecimal balanceAdjustment = BigDecimal.ZERO;
                    for (ItemComprobanteDTO item : receipt.getItems()) {
                        dao.insertItem(connection, idReceipt, item);
                        if (BALANCE_DISCOUNT.equals(item.getDescripcion())) {
                            balanceAdjustment = balanceAdjustment.add(item.getMonto());
                        }
                    }
                    for (PagoComprobanteDTO payment : receipt.getPagos()) {
                        dao.insertPayment(connection, idReceipt, receipt.getFecha(), payment);
                    }
                    for (ServicioComprobanteDTO service : receipt.getServicios()) {
                        dao.insertService(connection, idReceipt, service);
                    }
                    if (receipt.getTotal().signum() < 0) {
                        dao.replaceBalanceForNegativeReceipt(connection, receipt.getIdContrato(),
                                receipt.getTotal().negate());
                    }
                    if (balanceAdjustment.signum() != 0) {
                        dao.addBalanceAdjustment(connection, receipt.getIdContrato(), balanceAdjustment);
                    }
                    dao.advanceCollectionPeriod(connection, receipt.getIdContrato());
                    return idReceipt;
                }
            });
        } catch (SQLException ex) {
            if ("23505".equals(ex.getSQLState())) {
                throw new FacturacionException("El numero de recibo ya fue utilizado. "
                        + "Actualizá la numeración e intentá nuevamente.", ex);
            }
            throw new FacturacionException(
                    "No se pudo emitir el recibo. No se aplicaron cambios.", ex);
        }
    }

    private void validar(ReciboAlquilerDTO receipt) throws FacturacionException {
        if (receipt == null) throw new FacturacionException("El recibo es obligatorio");
        if (receipt.getNumero() <= 0 || receipt.getIdContrato() <= 0 || receipt.getIdVendedor() <= 0
                || receipt.getFecha() == null || receipt.getTotal() == null
                || receipt.getTotal().signum() == 0) {
            throw new FacturacionException("Cabecera de recibo invalida");
        }
        if (receipt.getObservacion() != null && receipt.getObservacion().length() > 200) {
            throw new FacturacionException("La observacion supera los 200 caracteres");
        }
        if (receipt.getItems() == null || receipt.getItems().isEmpty()
                || receipt.getPagos() == null || receipt.getServicios() == null) {
            throw new FacturacionException("Items, pagos y servicios son obligatorios");
        }

        BigDecimal itemTotal = BigDecimal.ZERO;
        for (ItemComprobanteDTO item : receipt.getItems()) {
            if (item == null || item.getFecha() == null || item.getMonto() == null
                    || item.getDescripcion() == null || item.getDescripcion().trim().isEmpty()
                    || item.getDescripcion().length() > 100) {
                throw new FacturacionException("El recibo contiene un item invalido");
            }
            itemTotal = itemTotal.add(item.getMonto());
        }
        if (money(itemTotal).compareTo(money(receipt.getTotal())) != 0) {
            throw new FacturacionException("El total del recibo no coincide con sus items");
        }

        BigDecimal paymentTotal = BigDecimal.ZERO;
        Set<String> paymentTypes = new HashSet<String>();
        for (PagoComprobanteDTO payment : receipt.getPagos()) {
            if (payment == null || payment.getTipo() == null || payment.getTipo().trim().isEmpty()
                    || payment.getTipo().length() > 30 || payment.getMonto() == null
                    || payment.getMonto().signum() <= 0 || !paymentTypes.add(payment.getTipo())) {
                throw new FacturacionException("El recibo contiene un pago invalido o repetido");
            }
            paymentTotal = paymentTotal.add(payment.getMonto());
        }
        BigDecimal expectedPayments = receipt.getTotal().max(BigDecimal.ZERO);
        if (money(paymentTotal).compareTo(money(expectedPayments)) != 0) {
            throw new FacturacionException("Los pagos no coinciden con el total del recibo");
        }

        Set<Integer> serviceIds = new HashSet<Integer>();
        for (ServicioComprobanteDTO service : receipt.getServicios()) {
            if (service == null || service.getIdServicio() <= 0
                    || (service.getEstado() != 0 && service.getEstado() != 1)
                    || !serviceIds.add(Integer.valueOf(service.getIdServicio()))) {
                throw new FacturacionException("El recibo contiene un servicio invalido o repetido");
            }
        }
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
