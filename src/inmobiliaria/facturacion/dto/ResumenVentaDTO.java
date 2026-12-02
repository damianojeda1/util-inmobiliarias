package inmobiliaria.facturacion.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ResumenVentaDTO {
    private final int id, numero;
    private final String tipo;
    private final BigDecimal total;
    private final LocalDate fecha;
    private final List<PagoImpresionDTO> pagos;
    public ResumenVentaDTO(int id, int numero, String tipo, BigDecimal total,
            LocalDate fecha, List<PagoImpresionDTO> pagos) {
        this.id=id; this.numero=numero; this.tipo=tipo; this.total=total; this.fecha=fecha;
        this.pagos=Collections.unmodifiableList(new ArrayList<PagoImpresionDTO>(pagos));
    }
    public int getId(){return id;} public int getNumero(){return numero;}
    public String getTipo(){return tipo;} public BigDecimal getTotal(){return total;}
    public LocalDate getFecha(){return fecha;} public List<PagoImpresionDTO> getPagos(){return pagos;}
}
