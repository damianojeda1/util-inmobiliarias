package inmobiliaria.usuario.service;

import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import inmobiliaria.usuario.dao.PersonalUsuarioPersistenciaDAO;
import inmobiliaria.usuario.dto.PersonalUsuarioPersistenciaDTO;
import java.sql.Connection;
import java.sql.SQLException;

public final class PersonalUsuarioPersistenciaService {
    private final PersonalUsuarioPersistenciaDAO dao;
    private final JdbcTransactionManager transactions;
    public PersonalUsuarioPersistenciaService(PersonalUsuarioPersistenciaDAO dao,JdbcTransactionManager transactions){if(dao==null||transactions==null)throw new IllegalArgumentException("DAO y transacciones son obligatorios");this.dao=dao;this.transactions=transactions;}
    public boolean existeParaAlta(final String name,final String user)throws PersonalUsuarioException{
        try{return transactions.execute(new TransactionalWork<Boolean>(){public Boolean execute(Connection c)throws SQLException{return dao.existsForCreate(c,trim(name),trim(user));}});}
        catch(SQLException ex){throw new PersonalUsuarioException("No se pudo validar el personal",ex);}
    }
    public int crear(PersonalUsuarioPersistenciaDTO raw)throws PersonalUsuarioException{
        final PersonalUsuarioPersistenciaDTO data=validate(raw);
        try{return transactions.execute(new TransactionalWork<Integer>(){public Integer execute(Connection c)throws SQLException{if(dao.existsForCreate(c,data.getNombre(),data.getUsuario()))throw new SQLException("La persona o el usuario ya están registrados");int id=dao.insertPerson(c,data);if(dao.insertUser(c,id,data)!=1)throw new SQLException("No se pudo crear el usuario");return id;}});}
        catch(SQLException ex){throw new PersonalUsuarioException(ex.getMessage(),ex);}
    }
    public void actualizar(final int personId,PersonalUsuarioPersistenciaDTO raw)throws PersonalUsuarioException{
        if(personId<=0)throw new PersonalUsuarioException("La persona no es válida");final PersonalUsuarioPersistenciaDTO data=validate(raw);
        try{transactions.execute(new TransactionalWork<Void>(){public Void execute(Connection c)throws SQLException{if(dao.existsOtherUserName(c,personId,data.getUsuario()))throw new SQLException("El nombre de usuario ya está en uso");if(dao.updatePerson(c,personId,data)!=1)throw new SQLException("La persona no existe o está inactiva");if(dao.updateUsers(c,personId,data)<1)throw new SQLException("El usuario no existe o está inactivo");return null;}});}
        catch(SQLException ex){throw new PersonalUsuarioException(ex.getMessage(),ex);}
    }
    private PersonalUsuarioPersistenciaDTO validate(PersonalUsuarioPersistenciaDTO d)throws PersonalUsuarioException{
        if(d==null)throw new PersonalUsuarioException("Los datos son obligatorios");String n=trim(d.getNombre()),doc=trim(d.getNumeroDocumento()),mail=trim(d.getCorreo()),u=trim(d.getUsuario());String key=d.getClave()==null?"":d.getClave();
        if(n.length()==0)throw new PersonalUsuarioException("Debe ingresar el nombre");if(u.length()==0)throw new PersonalUsuarioException("Debe ingresar el usuario");if(key.length()==0)throw new PersonalUsuarioException("Debe ingresar la contraseña");
        if(n.length()>100||doc.length()>20||mail.length()>100||u.length()>50||key.length()>50)throw new PersonalUsuarioException("Uno de los datos supera el tamaño permitido");
        if(!"Empleado".equals(d.getTipoPersona())&&!"Titular".equals(d.getTipoPersona()))throw new PersonalUsuarioException("El tipo de personal no es válido");if(d.getIdCiudad()<=0)throw new PersonalUsuarioException("La ciudad no es válida");
        return new PersonalUsuarioPersistenciaDTO(n,doc,mail,u,key,d.getTipoPersona(),trim(d.getTipoDocumento()),d.getIdCiudad());
    }
    private String trim(String v){return v==null?"":v.trim();}
}
