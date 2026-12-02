package inmobiliaria.facturacion.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class ItemComprobanteDTO {
    private final String descripcion;
    private final LocalDate fecha;
    private final BigDecimal monto;

    public ItemComprobanteDTO(String descripcion, LocalDate fecha, BigDecimal monto) {
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.monto = monto;
    }

    public String getDescripcion() { return descripcion; }
    public LocalDate getFecha() { return fecha; }
    public BigDecimal getMonto() { return monto; }
}
