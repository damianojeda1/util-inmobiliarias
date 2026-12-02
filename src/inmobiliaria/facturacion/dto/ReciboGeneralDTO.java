package inmobiliaria.facturacion.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ReciboGeneralDTO {
    private final int numero;
    private final LocalDate fecha;
    private final BigDecimal total;
    private final int idCliente;
    private final int idVendedor;
    private final String observacion;
    private final List<PagoComprobanteDTO> pagos;

    public ReciboGeneralDTO(int numero, LocalDate fecha, BigDecimal total, int idCliente,
            int idVendedor, String observacion, List<PagoComprobanteDTO> pagos) {
        this.numero = numero;
        this.fecha = fecha;
        this.total = total;
        this.idCliente = idCliente;
        this.idVendedor = idVendedor;
        this.observacion = observacion;
        this.pagos = pagos == null ? null : Collections.unmodifiableList(
                new ArrayList<PagoComprobanteDTO>(pagos));
    }

    public int getNumero() { return numero; }
    public LocalDate getFecha() { return fecha; }
    public BigDecimal getTotal() { return total; }
    public int getIdCliente() { return idCliente; }
    public int getIdVendedor() { return idVendedor; }
    public String getObservacion() { return observacion; }
    public List<PagoComprobanteDTO> getPagos() { return pagos; }
}
