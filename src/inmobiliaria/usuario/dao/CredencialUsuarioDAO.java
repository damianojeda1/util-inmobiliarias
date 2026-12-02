package inmobiliaria.usuario.dao;

import inmobiliaria.usuario.dto.CredencialUsuarioDTO;
import java.sql.Connection;
import java.sql.SQLException;

public interface CredencialUsuarioDAO {
    CredencialUsuarioDTO findById(Connection connection, int id) throws SQLException;
    boolean existsOtherByName(Connection connection, int id, String name) throws SQLException;
    int updateIfCurrentPassword(Connection connection, int id, String currentPassword,
            String newName, String newPassword) throws SQLException;
}
