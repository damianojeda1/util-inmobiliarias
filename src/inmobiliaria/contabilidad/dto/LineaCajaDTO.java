package inmobiliaria.contabilidad.dto;

import java.math.BigDecimal;

public final class LineaCajaDTO {
    private final int idMovimiento;
    private final String descripcion;
    private final String tipo;
    private final BigDecimal monto;
    private final String usuario;

    public LineaCajaDTO(int idMovimiento, String descripcion, String tipo,
            BigDecimal monto, String usuario) {
        this.idMovimiento = idMovimiento;
        this.descripcion = descripcion;
        this.tipo = tipo;
        this.monto = monto;
        this.usuario = usuario;
    }

    public int getIdMovimiento() { return idMovimiento; }
    public String getDescripcion() { return descripcion; }
    public String getTipo() { return tipo; }
    public BigDecimal getMonto() { return monto; }
    public String getUsuario() { return usuario; }
    public boolean esEgreso() { return "Egreso".equals(tipo); }
}
