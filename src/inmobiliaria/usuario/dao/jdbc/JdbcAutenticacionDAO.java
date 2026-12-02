package inmobiliaria.usuario.dao.jdbc;

import inmobiliaria.usuario.dao.AutenticacionDAO;
import inmobiliaria.usuario.dto.CredencialUsuarioDTO;
import inmobiliaria.usuario.dto.SesionUsuarioDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class JdbcAutenticacionDAO implements AutenticacionDAO {
    public CredencialUsuarioDTO findRemembered(Connection c)throws SQLException{
        String sql="SELECT u.id_usuario,u.nombre_usuario,u.clave_usuario FROM inmobiliaria.usuario u JOIN inmobiliaria.persona p ON p.id_persona=u.id_persona_usuario WHERE u.recordar_usuario=TRUE AND u.estado_usuario=TRUE AND p.estado_persona=TRUE ORDER BY u.id_usuario LIMIT 1";
        try(PreparedStatement s=c.prepareStatement(sql);ResultSet r=s.executeQuery()){return r.next()?new CredencialUsuarioDTO(r.getInt(1),r.getString(2),r.getString(3)):null;}
    }
    public SesionUsuarioDTO authenticate(Connection c,String user,String password)throws SQLException{
        String sql="SELECT u.id_usuario,p.id_persona,p.tipo_persona,t.nrodoc_persona,t.razonsocial_persona,t.direccion_persona,ci.nombre_ciudad,pr.nombre_provincia,t.telefono_persona FROM inmobiliaria.usuario u JOIN inmobiliaria.persona p ON p.id_persona=u.id_persona_usuario LEFT JOIN inmobiliaria.persona t ON t.id_persona=(SELECT id_persona FROM inmobiliaria.persona WHERE tipo_persona='Titular' ORDER BY id_persona LIMIT 1) LEFT JOIN inmobiliaria.ciudad ci ON ci.id_ciudad=t.id_ciudad_persona LEFT JOIN inmobiliaria.provincia pr ON pr.id_provincia=ci.id_provincia_ciudad WHERE u.nombre_usuario=? AND u.clave_usuario=? AND u.estado_usuario=TRUE AND p.estado_persona=TRUE ORDER BY u.id_usuario LIMIT 1";
        try(PreparedStatement s=c.prepareStatement(sql)){s.setString(1,user);s.setString(2,password);try(ResultSet r=s.executeQuery()){if(!r.next())return null;return new SesionUsuarioDTO(r.getInt(1),r.getInt(2),normalizeRole(r.getString(3)),r.getString(4),r.getString(5),r.getString(6),r.getString(7),r.getString(8),r.getString(9));}}
    }
    public int updateRemembered(Connection c,int id,boolean remembered)throws SQLException{
        try(PreparedStatement s=c.prepareStatement("UPDATE inmobiliaria.usuario SET recordar_usuario=? WHERE id_usuario=?")){s.setBoolean(1,remembered);s.setInt(2,id);return s.executeUpdate();}
    }
    private String normalizeRole(String role){return "Administrador".equals(role)||"Empresa".equals(role)?"Titular":role;}
}
