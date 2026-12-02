package inmobiliaria.contabilidad.dto;

import java.math.BigDecimal;

public final class LineaAdministracionDTO {
    private final int numeroLiquidacion;
    private final String inquilino;
    private final BigDecimal monto;

    public LineaAdministracionDTO(int numeroLiquidacion, String inquilino, BigDecimal monto) {
        this.numeroLiquidacion = numeroLiquidacion;
        this.inquilino = inquilino;
        this.monto = monto;
    }

    public int getNumeroLiquidacion() { return numeroLiquidacion; }
    public String getInquilino() { return inquilino; }
    public BigDecimal getMonto() { return monto; }
}
