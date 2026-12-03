package inmobiliaria.facturacion.service;
import inmobiliaria.facturacion.dao.ClienteReciboDAO;import inmobiliaria.facturacion.dto.ClienteReciboDTO;import inmobiliaria.infraestructura.jdbc.*;import java.sql.*;import java.util.*;
public final class ClienteReciboService{
 private final ClienteReciboDAO dao;private final JdbcTransactionManager tx;
 public ClienteReciboService(ClienteReciboDAO dao,JdbcTransactionManager tx){if(dao==null||tx==null)throw new IllegalArgumentException("DAO y transacciones son obligatorios");this.dao=dao;this.tx=tx;}
 public List<ClienteReciboDTO> buscarExacto(String raw)throws FacturacionException{final String name=raw==null?"":raw.trim();if(name.isEmpty())return Collections.emptyList();if(name.length()>100)throw new FacturacionException("El nombre no puede superar 100 caracteres");try{return tx.execute(new TransactionalWork<List<ClienteReciboDTO>>(){public List<ClienteReciboDTO> execute(Connection c)throws SQLException{return dao.findExactByName(c,name);}});}catch(SQLException e){throw new FacturacionException("No se pudo consultar el cliente",e);}}
 public ClienteReciboDTO buscarPorId(final int id)throws FacturacionException{if(id<=0)throw new FacturacionException("El cliente no es válido");try{return tx.execute(new TransactionalWork<ClienteReciboDTO>(){public ClienteReciboDTO execute(Connection c)throws SQLException{return dao.findById(c,id);}});}catch(SQLException e){throw new FacturacionException("No se pudo consultar el cliente",e);}}
}
