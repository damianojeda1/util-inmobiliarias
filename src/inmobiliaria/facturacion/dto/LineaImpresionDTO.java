package inmobiliaria.facturacion.dto;
import java.math.BigDecimal;import java.time.LocalDate;
public final class LineaImpresionDTO {private final LocalDate fecha;private final String descripcion;private final BigDecimal monto;public LineaImpresionDTO(LocalDate f,String d,BigDecimal m){fecha=f;descripcion=d;monto=m;}public LocalDate getFecha(){return fecha;}public String getDescripcion(){return descripcion;}public BigDecimal getMonto(){return monto;}}
