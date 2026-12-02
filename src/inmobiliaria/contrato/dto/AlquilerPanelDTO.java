package inmobiliaria.contrato.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class AlquilerPanelDTO {
    private final int id;
    private final String direccion;
    private final String inquilino;
    private final BigDecimal monto;
    private final LocalDate proximoCobro;

    public AlquilerPanelDTO(int id, String direccion, String inquilino,
            BigDecimal monto, LocalDate proximoCobro) {
        this.id = id;
        this.direccion = direccion;
        this.inquilino = inquilino;
        this.monto = monto;
        this.proximoCobro = proximoCobro;
    }

    public int getId() { return id; }
    public String getDireccion() { return direccion; }
    public String getInquilino() { return inquilino; }
    public BigDecimal getMonto() { return monto; }
    public LocalDate getProximoCobro() { return proximoCobro; }
}
