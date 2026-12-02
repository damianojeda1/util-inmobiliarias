package inmobiliaria.facturacion.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class ComprobanteListadoDTO {
    private final int id;
    private final LocalDate fecha;
    private final String persona;
    private final String documento;
    private final String tipo;
    private final int numero;
    private final BigDecimal total;

    public ComprobanteListadoDTO(int id, LocalDate fecha, String persona, String documento,
            String tipo, int numero, BigDecimal total) {
        this.id = id;
        this.fecha = fecha;
        this.persona = persona;
        this.documento = documento;
        this.tipo = tipo;
        this.numero = numero;
        this.total = total;
    }

    public int getId() { return id; }
    public LocalDate getFecha() { return fecha; }
    public String getPersona() { return persona; }
    public String getDocumento() { return documento; }
    public String getTipo() { return tipo; }
    public int getNumero() { return numero; }
    public BigDecimal getTotal() { return total; }
}
