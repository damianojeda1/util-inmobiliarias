package inmobiliaria.contrato.service;

import inmobiliaria.contrato.dao.EliminacionContratoDAO;
import inmobiliaria.contrato.dto.EvaluacionEliminacionContratoDTO;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import java.sql.Connection;
import java.sql.SQLException;

public final class EliminacionContratoService {
    private final EliminacionContratoDAO dao;private final JdbcTransactionManager tx;
    public EliminacionContratoService(EliminacionContratoDAO d,JdbcTransactionManager t){if(d==null||t==null)throw new IllegalArgumentException();dao=d;tx=t;}
    public boolean eliminarAlquiler(final int numero)throws EliminacionContratoException{valid(numero);try{return tx.execute(new TransactionalWork<Boolean>(){public Boolean execute(Connection c)throws SQLException{EvaluacionEliminacionContratoDTO e=dao.evaluarAlquiler(c,numero);if(!e.existe())return false;if(e.tieneHistoriaAlquiler())throw new SQLException("El contrato tiene historial contable: "+e.getComprobantes()+" comprobante(s) y "+e.getImportes()+" importe(s)");dao.eliminarRelacionesAlquiler(c,e.getId());if(dao.eliminarAlquiler(c,e.getId())!=1)throw new SQLException("El contrato cambió durante la operación");return true;}});}catch(SQLException e){throw new EliminacionContratoException("No se puede eliminar el contrato de alquiler. "+e.getMessage(),e);}}
    public boolean eliminarVenta(final int numero)throws EliminacionContratoException{valid(numero);try{return tx.execute(new TransactionalWork<Boolean>(){public Boolean execute(Connection c)throws SQLException{EvaluacionEliminacionContratoDTO e=dao.evaluarVenta(c,numero);if(!e.existe())return false;if(e.esVentaRealizada())throw new SQLException("La venta está realizada y debe conservarse como historial");dao.eliminarRelacionesVenta(c,e.getId());if(dao.eliminarVenta(c,e.getId())!=1)throw new SQLException("El contrato cambió durante la operación");return true;}});}catch(SQLException e){throw new EliminacionContratoException("No se puede eliminar el contrato de venta. "+e.getMessage(),e);}}
    private void valid(int numero)throws EliminacionContratoException{if(numero<=0)throw new EliminacionContratoException("El número de contrato no es válido");}
}
