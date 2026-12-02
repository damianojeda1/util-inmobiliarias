package inmobiliaria.contrato.service;

import inmobiliaria.contrato.dao.ListadoContratoAlquilerDAO;
import inmobiliaria.contrato.dto.ContratoAlquilerListadoDTO;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public final class ListadoContratoAlquilerService {
    private final ListadoContratoAlquilerDAO dao; private final JdbcTransactionManager transactions;
    public ListadoContratoAlquilerService(ListadoContratoAlquilerDAO dao,JdbcTransactionManager transactions){if(dao==null||transactions==null)throw new IllegalArgumentException("DAO y transactionManager son obligatorios");this.dao=dao;this.transactions=transactions;}
    public List<ContratoAlquilerListadoDTO> listar(final String search,final boolean includeClosed)throws ContratoAlquilerException{
        final String cleaned=search==null?"":search.trim();
        if(cleaned.length()>100)throw new ContratoAlquilerException("El texto de busqueda supera los 100 caracteres");
        try{return transactions.execute(new TransactionalWork<List<ContratoAlquilerListadoDTO>>(){@Override public List<ContratoAlquilerListadoDTO> execute(Connection c)throws SQLException{return dao.find(c,cleaned,includeClosed);}});}
        catch(SQLException ex){throw new ContratoAlquilerException("No se pudo consultar el listado de contratos.",ex);}
    }
}
