package inmobiliaria.contabilidad.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class BalanceCajaDTO {
    private final LocalDate fecha;
    private final BigDecimal apertura;
    private final BigDecimal cierre;
    public BalanceCajaDTO(LocalDate fecha, BigDecimal apertura, BigDecimal cierre) {
        this.fecha = fecha;
        this.apertura = apertura;
        this.cierre = cierre;
    }
    public LocalDate getFecha() { return fecha; }
    public BigDecimal getApertura() { return apertura; }
    public BigDecimal getCierre() { return cierre; }
    public BigDecimal getDiferencia() { return cierre.subtract(apertura); }
}
