package inmobiliaria.usuario.dao.jdbc;

import inmobiliaria.usuario.dao.CredencialUsuarioDAO;
import inmobiliaria.usuario.dto.CredencialUsuarioDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class JdbcCredencialUsuarioDAO implements CredencialUsuarioDAO {
    public CredencialUsuarioDTO findById(Connection connection, int id) throws SQLException {
        String sql="SELECT id_usuario, nombre_usuario, clave_usuario FROM inmobiliaria.usuario WHERE id_usuario = ?";
        try(PreparedStatement statement=connection.prepareStatement(sql)){
            statement.setInt(1,id);
            try(ResultSet rows=statement.executeQuery()){
                if(!rows.next())return null;
                return new CredencialUsuarioDTO(rows.getInt(1),rows.getString(2),rows.getString(3));
            }
        }
    }

    public boolean existsOtherByName(Connection connection, int id, String name) throws SQLException {
        String sql="SELECT 1 FROM inmobiliaria.usuario WHERE UPPER(nombre_usuario)=UPPER(?) AND id_usuario<>?";
        try(PreparedStatement statement=connection.prepareStatement(sql)){
            statement.setString(1,name);statement.setInt(2,id);
            try(ResultSet rows=statement.executeQuery()){return rows.next();}
        }
    }

    public int updateIfCurrentPassword(Connection connection, int id, String currentPassword,
            String newName, String newPassword) throws SQLException {
        String sql="UPDATE inmobiliaria.usuario SET nombre_usuario=?, clave_usuario=? WHERE id_usuario=? AND clave_usuario=?";
        try(PreparedStatement statement=connection.prepareStatement(sql)){
            statement.setString(1,newName);statement.setString(2,newPassword);
            statement.setInt(3,id);statement.setString(4,currentPassword);
            return statement.executeUpdate();
        }
    }
}
