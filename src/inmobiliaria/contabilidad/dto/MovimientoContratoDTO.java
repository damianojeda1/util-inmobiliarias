package inmobiliaria.contabilidad.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class MovimientoContratoDTO {
    private final int idComprobante;
    private final String tipoComprobante;
    private final LocalDate fechaItem;
    private final String descripcion;
    private final BigDecimal monto;

    public MovimientoContratoDTO(int idComprobante, String tipoComprobante,
            LocalDate fechaItem, String descripcion, BigDecimal monto) {
        this.idComprobante = idComprobante;
        this.tipoComprobante = tipoComprobante;
        this.fechaItem = fechaItem;
        this.descripcion = descripcion;
        this.monto = monto;
    }

    public int getIdComprobante() { return idComprobante; }
    public String getTipoComprobante() { return tipoComprobante; }
    public LocalDate getFechaItem() { return fechaItem; }
    public String getDescripcion() { return descripcion; }
    public BigDecimal getMonto() { return monto; }
}
