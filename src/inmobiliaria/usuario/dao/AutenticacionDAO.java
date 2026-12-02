package inmobiliaria.usuario.dao;

import inmobiliaria.usuario.dto.CredencialUsuarioDTO;
import inmobiliaria.usuario.dto.SesionUsuarioDTO;
import java.sql.Connection;
import java.sql.SQLException;

public interface AutenticacionDAO {
    CredencialUsuarioDTO findRemembered(Connection connection)throws SQLException;
    SesionUsuarioDTO authenticate(Connection connection,String user,String password)throws SQLException;
    int updateRemembered(Connection connection,int userId,boolean remembered)throws SQLException;
}
