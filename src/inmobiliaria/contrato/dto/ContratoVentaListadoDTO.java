package inmobiliaria.contrato.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class ContratoVentaListadoDTO {
    private final int numero;
    private final String direccion;
    private final String comprador;
    private final String estado;
    private final BigDecimal monto;
    private final LocalDate fecha;

    public ContratoVentaListadoDTO(int numero, String direccion, String comprador,
            String estado, BigDecimal monto, LocalDate fecha) {
        this.numero = numero;
        this.direccion = direccion;
        this.comprador = comprador;
        this.estado = estado;
        this.monto = monto;
        this.fecha = fecha;
    }
    public int getNumero() { return numero; }
    public String getDireccion() { return direccion; }
    public String getComprador() { return comprador; }
    public String getEstado() { return estado; }
    public BigDecimal getMonto() { return monto; }
    public LocalDate getFecha() { return fecha; }
}
