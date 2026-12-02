package inmobiliaria.facturacion.dao;
import inmobiliaria.facturacion.dto.*;import java.sql.*;import java.time.LocalDate;import java.util.List;
public interface EstadisticaProductoDAO {boolean isSupported(Connection c)throws SQLException;List<ProductoVendidoDTO> findProducts(Connection c,LocalDate d,LocalDate h)throws SQLException;List<CategoriaVendidaDTO> findCategories(Connection c,LocalDate d,LocalDate h)throws SQLException;}
