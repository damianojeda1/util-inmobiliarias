package inmobiliaria.facturacion.dao;
import inmobiliaria.facturacion.dto.ClienteReciboDTO;import java.sql.*;import java.util.List;
public interface ClienteReciboDAO{List<ClienteReciboDTO> findExactByName(Connection connection,String name)throws SQLException;ClienteReciboDTO findById(Connection connection,int id)throws SQLException;}
