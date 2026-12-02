package inmobiliaria.contrato.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Datos necesarios para crear un contrato, independientes de Swing. */
public final class ContratoAlquilerGuardarDTO {

    private final int numeroContrato;
    private final String observacion;
    private final String estado;
    private final int diaVencimiento;
    private final BigDecimal montoInicial;
    private final BigDecimal recargo;
    private final BigDecimal reajuste;
    private final int mesesReajuste;
    private final BigDecimal comision;
    private final LocalDate fechaInicio;
    private final LocalDate fechaFin;
    private final int idInmueble;
    private final int idInquilinoTitular;
    private final BigDecimal deposito;
    private final LocalDate proximoCobro;
    private final int tipoComision;
    private final int tipoRecargo;
    private final List<Integer> idsGarantes;
    private final List<Integer> idsInquilinosAdicionales;

    public ContratoAlquilerGuardarDTO(int numeroContrato, String observacion, String estado,
            int diaVencimiento, BigDecimal montoInicial, BigDecimal recargo,
            BigDecimal reajuste, int mesesReajuste, BigDecimal comision,
            LocalDate fechaInicio, LocalDate fechaFin, int idInmueble,
            int idInquilinoTitular, BigDecimal deposito, LocalDate proximoCobro,
            int tipoComision, int tipoRecargo, List<Integer> idsGarantes,
            List<Integer> idsInquilinosAdicionales) {
        this.numeroContrato = numeroContrato;
        this.observacion = observacion == null ? "" : observacion;
        this.estado = estado;
        this.diaVencimiento = diaVencimiento;
        this.montoInicial = montoInicial;
        this.recargo = recargo;
        this.reajuste = reajuste;
        this.mesesReajuste = mesesReajuste;
        this.comision = comision;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.idInmueble = idInmueble;
        this.idInquilinoTitular = idInquilinoTitular;
        this.deposito = deposito;
        this.proximoCobro = proximoCobro;
        this.tipoComision = tipoComision;
        this.tipoRecargo = tipoRecargo;
        this.idsGarantes = immutableCopy(idsGarantes);
        this.idsInquilinosAdicionales = immutableCopy(idsInquilinosAdicionales);
    }

    private static List<Integer> immutableCopy(List<Integer> values) {
        if (values == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(new ArrayList<Integer>(values));
    }

    public int getNumeroContrato() { return numeroContrato; }
    public String getObservacion() { return observacion; }
    public String getEstado() { return estado; }
    public int getDiaVencimiento() { return diaVencimiento; }
    public BigDecimal getMontoInicial() { return montoInicial; }
    public BigDecimal getRecargo() { return recargo; }
    public BigDecimal getReajuste() { return reajuste; }
    public int getMesesReajuste() { return mesesReajuste; }
    public BigDecimal getComision() { return comision; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public int getIdInmueble() { return idInmueble; }
    public int getIdInquilinoTitular() { return idInquilinoTitular; }
    public BigDecimal getDeposito() { return deposito; }
    public LocalDate getProximoCobro() { return proximoCobro; }
    public int getTipoComision() { return tipoComision; }
    public int getTipoRecargo() { return tipoRecargo; }
    public List<Integer> getIdsGarantes() { return idsGarantes; }
    public List<Integer> getIdsInquilinosAdicionales() { return idsInquilinosAdicionales; }
    public LocalDate getProximoAjuste() { return fechaInicio.plusMonths(mesesReajuste); }
}
