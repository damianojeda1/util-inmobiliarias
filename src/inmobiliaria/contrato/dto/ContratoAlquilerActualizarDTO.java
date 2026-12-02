package inmobiliaria.contrato.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ContratoAlquilerActualizarDTO {
    private final int idContrato;
    private final String estado;
    private final int diaVencimiento;
    private final BigDecimal montoInicial;
    private final BigDecimal recargo;
    private final BigDecimal reajuste;
    private final int mesesReajuste;
    private final BigDecimal comision;
    private final BigDecimal deposito;
    private final LocalDate fechaInicio;
    private final LocalDate fechaFin;
    private final String observacion;
    private final int tipoComision;
    private final int tipoRecargo;
    private final int idInquilinoTitular;
    private final List<Integer> idsGarantes;
    private final List<Integer> idsInquilinosAdicionales;

    public ContratoAlquilerActualizarDTO(int idContrato, String estado, int diaVencimiento,
            BigDecimal montoInicial, BigDecimal recargo, BigDecimal reajuste,
            int mesesReajuste, BigDecimal comision, BigDecimal deposito,
            LocalDate fechaInicio, LocalDate fechaFin, String observacion,
            int tipoComision, int tipoRecargo, int idInquilinoTitular,
            List<Integer> idsGarantes, List<Integer> idsInquilinosAdicionales) {
        this.idContrato = idContrato;
        this.estado = estado;
        this.diaVencimiento = diaVencimiento;
        this.montoInicial = montoInicial;
        this.recargo = recargo;
        this.reajuste = reajuste;
        this.mesesReajuste = mesesReajuste;
        this.comision = comision;
        this.deposito = deposito;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.observacion = observacion == null ? "" : observacion;
        this.tipoComision = tipoComision;
        this.tipoRecargo = tipoRecargo;
        this.idInquilinoTitular = idInquilinoTitular;
        this.idsGarantes = Collections.unmodifiableList(new ArrayList<Integer>(idsGarantes));
        this.idsInquilinosAdicionales = Collections.unmodifiableList(
                new ArrayList<Integer>(idsInquilinosAdicionales));
    }

    public int getIdContrato() { return idContrato; }
    public String getEstado() { return estado; }
    public int getDiaVencimiento() { return diaVencimiento; }
    public BigDecimal getMontoInicial() { return montoInicial; }
    public BigDecimal getRecargo() { return recargo; }
    public BigDecimal getReajuste() { return reajuste; }
    public int getMesesReajuste() { return mesesReajuste; }
    public BigDecimal getComision() { return comision; }
    public BigDecimal getDeposito() { return deposito; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public String getObservacion() { return observacion; }
    public int getTipoComision() { return tipoComision; }
    public int getTipoRecargo() { return tipoRecargo; }
    public int getIdInquilinoTitular() { return idInquilinoTitular; }
    public List<Integer> getIdsGarantes() { return idsGarantes; }
    public List<Integer> getIdsInquilinosAdicionales() { return idsInquilinosAdicionales; }
}
