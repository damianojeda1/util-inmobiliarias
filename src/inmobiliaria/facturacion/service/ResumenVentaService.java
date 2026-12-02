package inmobiliaria.facturacion.service;

import inmobiliaria.facturacion.dao.ResumenVentaDAO;
import inmobiliaria.facturacion.dto.ResumenVentaDTO;
import inmobiliaria.infraestructura.jdbc.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;

public final class ResumenVentaService {
    private final ResumenVentaDAO dao;private final JdbcTransactionManager tx;
    public ResumenVentaService(ResumenVentaDAO dao,JdbcTransactionManager tx){this.dao=dao;this.tx=tx;}
    public List<ResumenVentaDTO> consultar(final LocalDate desde,final LocalDate hasta)throws FacturacionException{
        if(desde==null||hasta==null)throw new FacturacionException("Las fechas son obligatorias");
        if(desde.isAfter(hasta))throw new FacturacionException("La fecha desde no puede ser posterior a la fecha hasta");
        try{return tx.execute(new TransactionalWork<List<ResumenVentaDTO>>(){public List<ResumenVentaDTO> execute(Connection c)throws SQLException{return dao.findApprovedBetween(c,desde,hasta);}});}
        catch(SQLException ex){throw new FacturacionException("No se pudo consultar el resumen de ventas",ex);}
    }
}
