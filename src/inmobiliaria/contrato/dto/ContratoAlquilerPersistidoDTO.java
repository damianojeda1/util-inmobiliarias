package inmobiliaria.contrato.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class ContratoAlquilerPersistidoDTO {
    private final int idContrato;
    private final int idInmueble;
    private final String estado;
    private final LocalDate fechaInicio;
    private final BigDecimal montoInicial;

    public ContratoAlquilerPersistidoDTO(int idContrato, int idInmueble, String estado,
            LocalDate fechaInicio, BigDecimal montoInicial) {
        this.idContrato = idContrato;
        this.idInmueble = idInmueble;
        this.estado = estado;
        this.fechaInicio = fechaInicio;
        this.montoInicial = montoInicial;
    }

    public int getIdContrato() { return idContrato; }
    public int getIdInmueble() { return idInmueble; }
    public String getEstado() { return estado; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public BigDecimal getMontoInicial() { return montoInicial; }
}
