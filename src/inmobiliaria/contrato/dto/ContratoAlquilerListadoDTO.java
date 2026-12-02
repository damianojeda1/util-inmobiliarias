package inmobiliaria.contrato.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class ContratoAlquilerListadoDTO {
    private final int numero;
    private final String direccion;
    private final String inquilino;
    private final String estado;
    private final LocalDate proximoCobro;
    private final BigDecimal montoInicial;
    private final boolean serviciosPendientes;
    private final BigDecimal montoActual;
    private final LocalDate fechaInicio;
    private final LocalDate fechaFin;

    public ContratoAlquilerListadoDTO(int numero, String direccion, String inquilino,
            String estado, LocalDate proximoCobro, BigDecimal montoInicial,
            boolean serviciosPendientes, BigDecimal montoActual, LocalDate fechaInicio,
            LocalDate fechaFin) {
        this.numero=numero; this.direccion=direccion; this.inquilino=inquilino;
        this.estado=estado; this.proximoCobro=proximoCobro; this.montoInicial=montoInicial;
        this.serviciosPendientes=serviciosPendientes; this.montoActual=montoActual;
        this.fechaInicio=fechaInicio; this.fechaFin=fechaFin;
    }
    public int getNumero(){return numero;} public String getDireccion(){return direccion;}
    public String getInquilino(){return inquilino;} public String getEstado(){return estado;}
    public LocalDate getProximoCobro(){return proximoCobro;}
    public BigDecimal getMontoInicial(){return montoInicial;}
    public boolean isServiciosPendientes(){return serviciosPendientes;}
    public BigDecimal getMontoActual(){return montoActual;}
    public LocalDate getFechaInicio(){return fechaInicio;} public LocalDate getFechaFin(){return fechaFin;}
}
