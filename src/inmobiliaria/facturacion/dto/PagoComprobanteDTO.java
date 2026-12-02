package inmobiliaria.facturacion.dto;

import java.math.BigDecimal;

public final class PagoComprobanteDTO {
    private final String tipo;
    private final BigDecimal monto;

    public PagoComprobanteDTO(String tipo, BigDecimal monto) {
        this.tipo = tipo;
        this.monto = monto;
    }

    public String getTipo() { return tipo; }
    public BigDecimal getMonto() { return monto; }
}
