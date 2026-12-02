package inmobiliaria.reajuste.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Reajuste pendiente; todavia no representa una escritura contable. */
public final class PropuestaReajusteDTO {
    private final LocalDate fechaVigencia;
    private final LocalDate proximoAjuste;
    private final BigDecimal importeAnterior;
    private final BigDecimal importeSugerido;

    public PropuestaReajusteDTO(LocalDate fechaVigencia, LocalDate proximoAjuste,
            BigDecimal importeAnterior, BigDecimal importeSugerido) {
        this.fechaVigencia = fechaVigencia;
        this.proximoAjuste = proximoAjuste;
        this.importeAnterior = importeAnterior;
        this.importeSugerido = importeSugerido;
    }

    public LocalDate getFechaVigencia() { return fechaVigencia; }
    public LocalDate getProximoAjuste() { return proximoAjuste; }
    public BigDecimal getImporteAnterior() { return importeAnterior; }
    public BigDecimal getImporteSugerido() { return importeSugerido; }
}
