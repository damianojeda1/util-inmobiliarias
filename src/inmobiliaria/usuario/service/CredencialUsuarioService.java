package inmobiliaria.usuario.service;

import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import inmobiliaria.usuario.dao.CredencialUsuarioDAO;
import inmobiliaria.usuario.dto.CredencialUsuarioDTO;
import java.sql.Connection;
import java.sql.SQLException;

public final class CredencialUsuarioService {
    private final CredencialUsuarioDAO dao;
    private final JdbcTransactionManager transactions;

    public CredencialUsuarioService(CredencialUsuarioDAO dao, JdbcTransactionManager transactions) {
        if(dao==null||transactions==null)throw new IllegalArgumentException("DAO y transacciones son obligatorios");
        this.dao=dao;this.transactions=transactions;
    }

    public CredencialUsuarioDTO obtener(final int id) throws CredencialUsuarioException {
        validateId(id);
        try{
            CredencialUsuarioDTO result=transactions.execute(new TransactionalWork<CredencialUsuarioDTO>(){
                public CredencialUsuarioDTO execute(Connection connection)throws SQLException{return dao.findById(connection,id);}
            });
            if(result==null)throw new CredencialUsuarioException("No se encontró el usuario autenticado");
            return result;
        }catch(SQLException ex){throw new CredencialUsuarioException("No se pudo cargar el usuario",ex);}
    }

    public void cambiar(final int id,String rawCurrentPassword,String rawName,String rawNewPassword)
            throws CredencialUsuarioException {
        validateId(id);
        final String currentPassword=required(rawCurrentPassword,"La contraseña actual es obligatoria");
        final String name=required(rawName,"El nombre de usuario es obligatorio").trim();
        final String newPassword=required(rawNewPassword,"La contraseña nueva es obligatoria");
        if(name.length()>50)throw new CredencialUsuarioException("El nombre de usuario no puede superar 50 caracteres");
        if(newPassword.length()>50)throw new CredencialUsuarioException("La contraseña no puede superar 50 caracteres");
        try{
            transactions.execute(new TransactionalWork<Void>(){
                public Void execute(Connection connection)throws SQLException{
                    if(dao.existsOtherByName(connection,id,name))throw new SQLException("El nombre de usuario ya está en uso");
                    if(dao.updateIfCurrentPassword(connection,id,currentPassword,name,newPassword)!=1)
                        throw new SQLException("La contraseña actual no es correcta o el usuario ya no existe");
                    return null;
                }
            });
        }catch(SQLException ex){throw new CredencialUsuarioException(ex.getMessage(),ex);}
    }

    private void validateId(int id)throws CredencialUsuarioException{if(id<=0)throw new CredencialUsuarioException("El usuario autenticado no es válido");}
    private String required(String value,String message)throws CredencialUsuarioException{if(value==null||value.length()==0)throw new CredencialUsuarioException(message);return value;}
}
