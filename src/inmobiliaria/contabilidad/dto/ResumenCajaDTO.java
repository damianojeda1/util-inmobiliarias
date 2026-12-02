package inmobiliaria.contabilidad.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ResumenCajaDTO {
    private final List<LineaCajaDTO> ingresos;
    private final List<LineaCajaDTO> egresos;
    private final List<LineaAdministracionDTO> administraciones;
    private final BigDecimal totalIngresos;
    private final BigDecimal totalEgresos;
    private final BigDecimal totalAdministracion;

    public ResumenCajaDTO(List<LineaCajaDTO> ingresos, List<LineaCajaDTO> egresos,
            List<LineaAdministracionDTO> administraciones, BigDecimal totalIngresos,
            BigDecimal totalEgresos, BigDecimal totalAdministracion) {
        this.ingresos = immutable(ingresos);
        this.egresos = immutable(egresos);
        this.administraciones = Collections.unmodifiableList(
                new ArrayList<LineaAdministracionDTO>(administraciones));
        this.totalIngresos = totalIngresos;
        this.totalEgresos = totalEgresos;
        this.totalAdministracion = totalAdministracion;
    }

    private List<LineaCajaDTO> immutable(List<LineaCajaDTO> source) {
        return Collections.unmodifiableList(new ArrayList<LineaCajaDTO>(source));
    }

    public List<LineaCajaDTO> getIngresos() { return ingresos; }
    public List<LineaCajaDTO> getEgresos() { return egresos; }
    public List<LineaAdministracionDTO> getAdministraciones() { return administraciones; }
    public BigDecimal getTotalIngresos() { return totalIngresos; }
    public BigDecimal getTotalEgresos() { return totalEgresos; }
    public BigDecimal getTotalCaja() { return totalIngresos.subtract(totalEgresos); }
    public BigDecimal getTotalAdministracion() { return totalAdministracion; }
}
