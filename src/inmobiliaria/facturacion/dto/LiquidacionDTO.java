package inmobiliaria.facturacion.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class LiquidacionDTO {
    private final int numero;
    private final LocalDate fecha;
    private final BigDecimal total;
    private final int idContrato;
    private final int idVendedor;
    private final int idReciboOrigen;
    private final String observacion;
    private final List<ItemComprobanteDTO> items;
    private final List<PagoComprobanteDTO> pagos;

    public LiquidacionDTO(int numero, LocalDate fecha, BigDecimal total, int idContrato,
            int idVendedor, int idReciboOrigen, String observacion,
            List<ItemComprobanteDTO> items, List<PagoComprobanteDTO> pagos) {
        this.numero = numero;
        this.fecha = fecha;
        this.total = total;
        this.idContrato = idContrato;
        this.idVendedor = idVendedor;
        this.idReciboOrigen = idReciboOrigen;
        this.observacion = observacion;
        this.items = items == null ? null : Collections.unmodifiableList(
                new ArrayList<ItemComprobanteDTO>(items));
        this.pagos = pagos == null ? null : Collections.unmodifiableList(
                new ArrayList<PagoComprobanteDTO>(pagos));
    }

    public int getNumero() { return numero; }
    public LocalDate getFecha() { return fecha; }
    public BigDecimal getTotal() { return total; }
    public int getIdContrato() { return idContrato; }
    public int getIdVendedor() { return idVendedor; }
    public int getIdReciboOrigen() { return idReciboOrigen; }
    public String getObservacion() { return observacion; }
    public List<ItemComprobanteDTO> getItems() { return items; }
    public List<PagoComprobanteDTO> getPagos() { return pagos; }
}
