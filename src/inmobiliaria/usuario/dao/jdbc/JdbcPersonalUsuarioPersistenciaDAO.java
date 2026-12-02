package inmobiliaria.usuario.dao.jdbc;

import inmobiliaria.usuario.dao.PersonalUsuarioPersistenciaDAO;
import inmobiliaria.usuario.dto.PersonalUsuarioPersistenciaDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class JdbcPersonalUsuarioPersistenciaDAO implements PersonalUsuarioPersistenciaDAO {
    public boolean existsForCreate(Connection c,String personName,String userName)throws SQLException{
        String sql="SELECT 1 FROM inmobiliaria.persona p INNER JOIN inmobiliaria.usuario u ON u.id_persona_usuario=p.id_persona WHERE p.razonsocial_persona=? OR u.nombre_usuario=?";
        try(PreparedStatement s=c.prepareStatement(sql)){s.setString(1,personName);s.setString(2,userName);try(ResultSet r=s.executeQuery()){return r.next();}}
    }
    public boolean existsOtherUserName(Connection c,int personId,String userName)throws SQLException{
        String sql="SELECT 1 FROM inmobiliaria.usuario WHERE nombre_usuario=? AND id_persona_usuario<>?";
        try(PreparedStatement s=c.prepareStatement(sql)){s.setString(1,userName);s.setInt(2,personId);try(ResultSet r=s.executeQuery()){return r.next();}}
    }
    public int insertPerson(Connection c,PersonalUsuarioPersistenciaDTO d)throws SQLException{
        String sql="INSERT INTO inmobiliaria.persona(razonsocial_persona,tipodoc_persona,nrodoc_persona,tipo_persona,mail_persona,id_ciudad_persona) VALUES (initcap(?),?,?,?,?,?) RETURNING id_persona";
        try(PreparedStatement s=c.prepareStatement(sql)){s.setString(1,d.getNombre());s.setString(2,d.getTipoDocumento());s.setString(3,d.getNumeroDocumento());s.setString(4,d.getTipoPersona());s.setString(5,d.getCorreo());s.setInt(6,d.getIdCiudad());try(ResultSet r=s.executeQuery()){if(!r.next())throw new SQLException("El alta de persona no devolvió identificador");return r.getInt(1);}}
    }
    public int insertUser(Connection c,int personId,PersonalUsuarioPersistenciaDTO d)throws SQLException{
        try(PreparedStatement s=c.prepareStatement("INSERT INTO inmobiliaria.usuario(nombre_usuario,clave_usuario,id_persona_usuario) VALUES (?,?,?)")){s.setString(1,d.getUsuario());s.setString(2,d.getClave());s.setInt(3,personId);return s.executeUpdate();}
    }
    public int updatePerson(Connection c,int personId,PersonalUsuarioPersistenciaDTO d)throws SQLException{
        String sql="UPDATE inmobiliaria.persona SET razonsocial_persona=?,nrodoc_persona=?,mail_persona=?,tipo_persona=? WHERE id_persona=? AND estado_persona=TRUE";
        try(PreparedStatement s=c.prepareStatement(sql)){s.setString(1,d.getNombre());s.setString(2,d.getNumeroDocumento());s.setString(3,d.getCorreo());s.setString(4,d.getTipoPersona());s.setInt(5,personId);return s.executeUpdate();}
    }
    public int updateUsers(Connection c,int personId,PersonalUsuarioPersistenciaDTO d)throws SQLException{
        String sql="UPDATE inmobiliaria.usuario SET nombre_usuario=?,clave_usuario=? WHERE id_persona_usuario=? AND estado_usuario=TRUE";
        try(PreparedStatement s=c.prepareStatement(sql)){s.setString(1,d.getUsuario());s.setString(2,d.getClave());s.setInt(3,personId);return s.executeUpdate();}
    }
}
