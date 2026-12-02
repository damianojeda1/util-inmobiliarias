package inmobiliaria.facturacion.dto;
import java.math.BigDecimal;
public final class PagoImpresionDTO {private final String tipo;private final BigDecimal monto;public PagoImpresionDTO(String t,BigDecimal m){tipo=t;monto=m;}public String getTipo(){return tipo;}public BigDecimal getMonto(){return monto;}}
