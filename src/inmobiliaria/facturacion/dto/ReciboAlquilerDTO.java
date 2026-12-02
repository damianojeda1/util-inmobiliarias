package inmobiliaria.facturacion.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ReciboAlquilerDTO {
    private final int numero;
    private final LocalDate fecha;
    private final BigDecimal total;
    private final int idContrato;
    private final int idVendedor;
    private final String observacion;
    private final List<ItemComprobanteDTO> items;
    private final List<PagoComprobanteDTO> pagos;
    private final List<ServicioComprobanteDTO> servicios;

    public ReciboAlquilerDTO(int numero, LocalDate fecha, BigDecimal total, int idContrato,
            int idVendedor, String observacion, List<ItemComprobanteDTO> items,
            List<PagoComprobanteDTO> pagos, List<ServicioComprobanteDTO> servicios) {
        this.numero = numero;
        this.fecha = fecha;
        this.total = total;
        this.idContrato = idContrato;
        this.idVendedor = idVendedor;
        this.observacion = observacion;
        this.items = immutable(items);
        this.pagos = immutable(pagos);
        this.servicios = immutable(servicios);
    }

    private static <T> List<T> immutable(List<T> source) {
        if (source == null) return null;
        return Collections.unmodifiableList(new ArrayList<T>(source));
    }

    public int getNumero() { return numero; }
    public LocalDate getFecha() { return fecha; }
    public BigDecimal getTotal() { return total; }
    public int getIdContrato() { return idContrato; }
    public int getIdVendedor() { return idVendedor; }
    public String getObservacion() { return observacion; }
    public List<ItemComprobanteDTO> getItems() { return items; }
    public List<PagoComprobanteDTO> getPagos() { return pagos; }
    public List<ServicioComprobanteDTO> getServicios() { return servicios; }
}
