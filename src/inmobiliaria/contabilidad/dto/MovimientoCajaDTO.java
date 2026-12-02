package inmobiliaria.contabilidad.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class MovimientoCajaDTO {
    private final int id;
    private final String descripcion;
    private final String tipo;
    private final String responsable;
    private final BigDecimal monto;
    private final LocalDate fecha;
    private final int idUsuario;

    public MovimientoCajaDTO(int id, String descripcion, String tipo, String responsable,
            BigDecimal monto, LocalDate fecha, int idUsuario) {
        this.id = id;
        this.descripcion = descripcion;
        this.tipo = tipo;
        this.responsable = responsable;
        this.monto = monto;
        this.fecha = fecha;
        this.idUsuario = idUsuario;
    }

    public int getId() { return id; }
    public String getDescripcion() { return descripcion; }
    public String getTipo() { return tipo; }
    public String getResponsable() { return responsable; }
    public BigDecimal getMonto() { return monto; }
    public LocalDate getFecha() { return fecha; }
    public int getIdUsuario() { return idUsuario; }
}
