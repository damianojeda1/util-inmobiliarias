package inmobiliaria.servicio.service;

import inmobiliaria.infraestructura.jdbc.*;import inmobiliaria.servicio.dao.ServicioComprobanteDAO;import inmobiliaria.servicio.dto.ComprobanteServiciosDTO;import java.sql.*;import java.util.*;

public final class ServicioComprobanteService{
 private final ServicioComprobanteDAO dao;private final JdbcTransactionManager tx;
 public ServicioComprobanteService(ServicioComprobanteDAO d,JdbcTransactionManager t){if(d==null||t==null)throw new IllegalArgumentException();dao=d;tx=t;}
 public List<ComprobanteServiciosDTO> listar(final int number)throws ServicioComprobanteException{if(number<=0)throw new ServicioComprobanteException("Numero de contrato invalido");try{return tx.execute(new TransactionalWork<List<ComprobanteServiciosDTO>>(){public List<ComprobanteServiciosDTO> execute(Connection c)throws SQLException{return dao.findByContractNumber(c,number);}});}catch(SQLException e){throw new ServicioComprobanteException("No se pudieron consultar los servicios.",e);}}
 public void actualizar(final int receipt,final boolean municipal,final boolean emos,final boolean expenses)throws ServicioComprobanteException{if(receipt<=0)throw new ServicioComprobanteException("Comprobante invalido");try{tx.execute(new TransactionalWork<Void>(){public Void execute(Connection c)throws SQLException{List<Integer> ids=dao.lockServiceIds(c,receipt);if(!ids.equals(Arrays.asList(1,2,3)))throw new SQLException("El comprobante no posee los tres servicios esperados","P4002");dao.updateState(c,receipt,1,municipal);dao.updateState(c,receipt,2,emos);dao.updateState(c,receipt,3,expenses);return null;}});}catch(SQLException e){if(e.getSQLState()!=null&&e.getSQLState().startsWith("P40"))throw new ServicioComprobanteException(e.getMessage(),e);throw new ServicioComprobanteException("No se pudieron actualizar los servicios. No se aplicaron cambios.",e);}}
}
