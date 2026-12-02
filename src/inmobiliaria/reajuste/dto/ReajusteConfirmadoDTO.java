package inmobiliaria.reajuste.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Importe confirmado por el usuario para una fecha de vigencia. */
public final class ReajusteConfirmadoDTO {
    private final LocalDate fechaVigencia;
    private final LocalDate proximoAjuste;
    private final BigDecimal importe;

    public ReajusteConfirmadoDTO(LocalDate fechaVigencia, LocalDate proximoAjuste, BigDecimal importe) {
        this.fechaVigencia = fechaVigencia;
        this.proximoAjuste = proximoAjuste;
        this.importe = importe;
    }

    public LocalDate getFechaVigencia() { return fechaVigencia; }
    public LocalDate getProximoAjuste() { return proximoAjuste; }
    public BigDecimal getImporte() { return importe; }
}
