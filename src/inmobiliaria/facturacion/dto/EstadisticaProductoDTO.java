package inmobiliaria.facturacion.dto;
import java.util.*;
public final class EstadisticaProductoDTO {private final List<ProductoVendidoDTO> productos;private final List<CategoriaVendidaDTO> categorias;public EstadisticaProductoDTO(List<ProductoVendidoDTO> p,List<CategoriaVendidaDTO> c){productos=Collections.unmodifiableList(new ArrayList<ProductoVendidoDTO>(p));categorias=Collections.unmodifiableList(new ArrayList<CategoriaVendidaDTO>(c));}public List<ProductoVendidoDTO> getProductos(){return productos;}public List<CategoriaVendidaDTO> getCategorias(){return categorias;}}
