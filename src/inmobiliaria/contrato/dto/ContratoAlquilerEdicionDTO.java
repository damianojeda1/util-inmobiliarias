package inmobiliaria.contrato.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ContratoAlquilerEdicionDTO {
    private final int idContrato, numeroContrato, diaVencimiento, mesesReajuste;
    private final int idInmueble, tipoComision, tipoRecargo;
    private final String observacion, estado, tipoInmueble, direccionInmueble;
    private final BigDecimal montoInicial, recargo, reajuste, comision, deposito;
    private final LocalDate fechaInicio, fechaFin;
    private final PersonaContratoDTO titular;
    private final List<PersonaContratoDTO> garantes, inquilinosAdicionales;

    public ContratoAlquilerEdicionDTO(int idContrato, int numeroContrato,
            String observacion, String estado, int diaVencimiento,
            BigDecimal montoInicial, BigDecimal recargo, BigDecimal reajuste,
            int mesesReajuste, BigDecimal comision, BigDecimal deposito,
            LocalDate fechaInicio, LocalDate fechaFin, int idInmueble,
            String tipoInmueble, String direccionInmueble, PersonaContratoDTO titular,
            int tipoComision, int tipoRecargo, List<PersonaContratoDTO> garantes,
            List<PersonaContratoDTO> inquilinosAdicionales) {
        this.idContrato=idContrato; this.numeroContrato=numeroContrato;
        this.observacion=observacion==null?"":observacion; this.estado=estado;
        this.diaVencimiento=diaVencimiento; this.montoInicial=montoInicial;
        this.recargo=recargo; this.reajuste=reajuste; this.mesesReajuste=mesesReajuste;
        this.comision=comision; this.deposito=deposito; this.fechaInicio=fechaInicio;
        this.fechaFin=fechaFin; this.idInmueble=idInmueble; this.tipoInmueble=tipoInmueble;
        this.direccionInmueble=direccionInmueble; this.titular=titular;
        this.tipoComision=tipoComision; this.tipoRecargo=tipoRecargo;
        this.garantes=copy(garantes); this.inquilinosAdicionales=copy(inquilinosAdicionales);
    }

    private static List<PersonaContratoDTO> copy(List<PersonaContratoDTO> values) {
        return Collections.unmodifiableList(new ArrayList<PersonaContratoDTO>(values));
    }
    public int getIdContrato(){return idContrato;} public int getNumeroContrato(){return numeroContrato;}
    public String getObservacion(){return observacion;} public String getEstado(){return estado;}
    public int getDiaVencimiento(){return diaVencimiento;} public BigDecimal getMontoInicial(){return montoInicial;}
    public BigDecimal getRecargo(){return recargo;} public BigDecimal getReajuste(){return reajuste;}
    public int getMesesReajuste(){return mesesReajuste;} public BigDecimal getComision(){return comision;}
    public BigDecimal getDeposito(){return deposito;} public LocalDate getFechaInicio(){return fechaInicio;}
    public LocalDate getFechaFin(){return fechaFin;} public int getIdInmueble(){return idInmueble;}
    public String getTipoInmueble(){return tipoInmueble;} public String getDireccionInmueble(){return direccionInmueble;}
    public PersonaContratoDTO getTitular(){return titular;} public int getTipoComision(){return tipoComision;}
    public int getTipoRecargo(){return tipoRecargo;} public List<PersonaContratoDTO> getGarantes(){return garantes;}
    public List<PersonaContratoDTO> getInquilinosAdicionales(){return inquilinosAdicionales;}
}
