package inmobiliaria.facturacion.dto;
import java.math.BigDecimal;
public final class CategoriaVendidaDTO {private final String nombre;private final BigDecimal cantidad,total;public CategoriaVendidaDTO(String n,BigDecimal c,BigDecimal t){nombre=n;cantidad=c;total=t;}public String getNombre(){return nombre;}public BigDecimal getCantidad(){return cantidad;}public BigDecimal getTotal(){return total;}}
