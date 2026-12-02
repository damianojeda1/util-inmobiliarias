package inmobiliaria.usuario.service;

import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import inmobiliaria.usuario.dao.PersonalUsuarioDAO;
import inmobiliaria.usuario.dto.PersonalUsuarioDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public final class PersonalUsuarioService {
    private final PersonalUsuarioDAO dao;
    private final JdbcTransactionManager transactions;
    public PersonalUsuarioService(PersonalUsuarioDAO dao,JdbcTransactionManager transactions){
        if(dao==null||transactions==null)throw new IllegalArgumentException("DAO y transacciones son obligatorios");
        this.dao=dao;this.transactions=transactions;
    }
    public List<PersonalUsuarioDTO> listarActivos()throws PersonalUsuarioException{
        try{return transactions.execute(new TransactionalWork<List<PersonalUsuarioDTO>>(){public List<PersonalUsuarioDTO> execute(Connection c)throws SQLException{return dao.findActiveStaff(c);}});}
        catch(SQLException ex){throw new PersonalUsuarioException("No se pudo consultar el personal",ex);}
    }
    public PersonalUsuarioDTO buscarActivo(final int personId)throws PersonalUsuarioException{
        validId(personId);
        try{return transactions.execute(new TransactionalWork<PersonalUsuarioDTO>(){public PersonalUsuarioDTO execute(Connection c)throws SQLException{return dao.findActiveStaffByPersonId(c,personId);}});}
        catch(SQLException ex){throw new PersonalUsuarioException("No se pudo cargar el personal",ex);}
    }
    public boolean puedeAdministrar(final int personId)throws PersonalUsuarioException{
        validId(personId);
        try{return transactions.execute(new TransactionalWork<Boolean>(){public Boolean execute(Connection c)throws SQLException{return dao.hasAdministrationRole(c,personId);}});}
        catch(SQLException ex){throw new PersonalUsuarioException("No se pudieron verificar los permisos",ex);}
    }
    private void validId(int id)throws PersonalUsuarioException{if(id<=0)throw new PersonalUsuarioException("La persona no es válida");}
}
