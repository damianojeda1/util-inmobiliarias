package inmobiliaria.facturacion.dto;
public final class ClienteReciboDTO{
 private final int id;private final String nombre,documento,direccion,ciudad,provincia;
 public ClienteReciboDTO(int id,String nombre,String documento,String direccion,String ciudad,String provincia){this.id=id;this.nombre=nombre;this.documento=documento;this.direccion=direccion;this.ciudad=ciudad;this.provincia=provincia;}
 public int getId(){return id;}public String getNombre(){return nombre;}public String getDocumento(){return documento;}public String getDireccion(){return direccion;}public String getCiudad(){return ciudad;}public String getProvincia(){return provincia;}
}
