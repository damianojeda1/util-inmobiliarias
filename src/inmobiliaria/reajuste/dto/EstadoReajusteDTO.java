package inmobiliaria.reajuste.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Foto del contrato y de su ultimo importe historico. */
public final class EstadoReajusteDTO {
    private final int idContrato;
    private final BigDecimal montoInicial;
    private final BigDecimal porcentaje;
    private final int mesesReajuste;
    private final LocalDate fechaInicio;
    private final LocalDate fechaFin;
    private final LocalDate proximoCobro;
    private final BigDecimal ultimoImporte;
    private final LocalDate ultimaFecha;
    private final LocalDate proximoAjusteHistorico;

    public EstadoReajusteDTO(int idContrato, BigDecimal montoInicial, BigDecimal porcentaje,
            int mesesReajuste, LocalDate fechaInicio, LocalDate fechaFin, LocalDate proximoCobro,
            BigDecimal ultimoImporte, LocalDate ultimaFecha, LocalDate proximoAjusteHistorico) {
        this.idContrato = idContrato;
        this.montoInicial = montoInicial;
        this.porcentaje = porcentaje;
        this.mesesReajuste = mesesReajuste;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.proximoCobro = proximoCobro;
        this.ultimoImporte = ultimoImporte;
        this.ultimaFecha = ultimaFecha;
        this.proximoAjusteHistorico = proximoAjusteHistorico;
    }

    public int getIdContrato() { return idContrato; }
    public BigDecimal getMontoInicial() { return montoInicial; }
    public BigDecimal getPorcentaje() { return porcentaje; }
    public int getMesesReajuste() { return mesesReajuste; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public LocalDate getProximoCobro() { return proximoCobro; }
    public BigDecimal getUltimoImporte() { return ultimoImporte; }
    public LocalDate getUltimaFecha() { return ultimaFecha; }
    public LocalDate getProximoAjusteHistorico() { return proximoAjusteHistorico; }
    public boolean tieneHistorial() { return ultimoImporte != null; }
}
