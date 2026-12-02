package inmobiliaria.usuario.service;

import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import inmobiliaria.usuario.dao.AutenticacionDAO;
import inmobiliaria.usuario.dto.CredencialUsuarioDTO;
import inmobiliaria.usuario.dto.SesionUsuarioDTO;
import java.sql.Connection;
import java.sql.SQLException;

public final class AutenticacionService {
    private final AutenticacionDAO dao;private final JdbcTransactionManager transactions;
    public AutenticacionService(AutenticacionDAO dao,JdbcTransactionManager transactions){if(dao==null||transactions==null)throw new IllegalArgumentException("DAO y transacciones son obligatorios");this.dao=dao;this.transactions=transactions;}
    public CredencialUsuarioDTO obtenerRecordado()throws AutenticacionException{try{return transactions.execute(new TransactionalWork<CredencialUsuarioDTO>(){public CredencialUsuarioDTO execute(Connection c)throws SQLException{return dao.findRemembered(c);}});}catch(SQLException ex){throw new AutenticacionException("No se pudo cargar el usuario recordado",ex);}}
    public SesionUsuarioDTO autenticar(String rawUser,String rawPassword,final boolean remember)throws AutenticacionException{
        final String user=rawUser==null?"":rawUser.trim();final String password=rawPassword==null?"":rawPassword;
        if(user.length()==0||password.length()==0)return null;
        try{return transactions.execute(new TransactionalWork<SesionUsuarioDTO>(){public SesionUsuarioDTO execute(Connection c)throws SQLException{SesionUsuarioDTO session=dao.authenticate(c,user,password);if(session==null)return null;if(dao.updateRemembered(c,session.getIdUsuario(),remember)!=1)throw new SQLException("No se pudo actualizar la preferencia de inicio de sesión");return session;}});}
        catch(SQLException ex){throw new AutenticacionException("No se pudo iniciar sesión",ex);}
    }
}
