package inmobiliaria.geografia.service;

import inmobiliaria.geografia.dao.GeografiaDAO;
import inmobiliaria.geografia.dto.GeografiaItemDTO;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public final class GeografiaService {
    private final GeografiaDAO dao;
    private final JdbcTransactionManager tx;
    public GeografiaService(GeografiaDAO dao, JdbcTransactionManager tx) {
        if(dao==null||tx==null) throw new IllegalArgumentException("DAO y transacciones son obligatorios");
        this.dao=dao;this.tx=tx;
    }
    public List<GeografiaItemDTO> listarProvincias() throws GeografiaException {
        return execute(new Work<List<GeografiaItemDTO>>(){public List<GeografiaItemDTO> run(Connection c)throws SQLException{return dao.findProvincias(c);}});
    }
    public List<GeografiaItemDTO> listarLocalidades(final int provinciaId) throws GeografiaException {
        validId(provinciaId,"provincia");
        return execute(new Work<List<GeografiaItemDTO>>(){public List<GeografiaItemDTO> run(Connection c)throws SQLException{return dao.findLocalidades(c,provinciaId);}});
    }
    public GeografiaItemDTO buscarLocalidad(final int localidadId) throws GeografiaException {
        validId(localidadId,"localidad");
        return execute(new Work<GeografiaItemDTO>(){public GeografiaItemDTO run(Connection c)throws SQLException{return dao.findLocalidadById(c,localidadId);}});
    }
    public GeografiaItemDTO buscarProvinciaDeLocalidad(final int localidadId) throws GeografiaException {
        validId(localidadId,"localidad");
        return execute(new Work<GeografiaItemDTO>(){public GeografiaItemDTO run(Connection c)throws SQLException{return dao.findProvinciaByLocalidadId(c,localidadId);}});
    }
    private void validId(int id,String type)throws GeografiaException{if(id<=0)throw new GeografiaException("La "+type+" no es válida");}
    private <T>T execute(final Work<T> work)throws GeografiaException{try{return tx.execute(new TransactionalWork<T>(){public T execute(Connection c)throws SQLException{return work.run(c);}});}catch(SQLException e){throw new GeografiaException("No se pudo consultar la información geográfica",e);}}
    private interface Work<T>{T run(Connection c)throws SQLException;}
}
