package inmobiliaria.facturacion.dto;
import java.math.BigDecimal;
public final class ProductoVendidoDTO {private final String descripcion;private final BigDecimal cantidad;public ProductoVendidoDTO(String d,BigDecimal c){descripcion=d;cantidad=c;}public String getDescripcion(){return descripcion;}public BigDecimal getCantidad(){return cantidad;}}
