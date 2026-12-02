package inmobiliaria.usuario.dao.jdbc;

import inmobiliaria.usuario.dao.PersonalUsuarioDAO;
import inmobiliaria.usuario.dto.PersonalUsuarioDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class JdbcPersonalUsuarioDAO implements PersonalUsuarioDAO {
    private static final String COLUMNS="p.id_persona,p.tipo_persona,p.razonsocial_persona,p.nrodoc_persona,p.mail_persona,u.nombre_usuario,u.clave_usuario ";
    private static final String ACTIVE_STAFF="FROM inmobiliaria.persona p INNER JOIN inmobiliaria.usuario u ON u.id_persona_usuario=p.id_persona WHERE p.tipo_persona IN ('Empleado','Titular') AND p.estado_persona=TRUE AND u.estado_usuario=TRUE ";

    public List<PersonalUsuarioDTO> findActiveStaff(Connection connection)throws SQLException{
        List<PersonalUsuarioDTO> result=new ArrayList<PersonalUsuarioDTO>();
        try(PreparedStatement statement=connection.prepareStatement("SELECT "+COLUMNS+ACTIVE_STAFF+"ORDER BY p.razonsocial_persona,p.id_persona,u.id_usuario");ResultSet rows=statement.executeQuery()){
            while(rows.next())result.add(map(rows));
        }
        return result;
    }

    public PersonalUsuarioDTO findActiveStaffByPersonId(Connection connection,int personId)throws SQLException{
        try(PreparedStatement statement=connection.prepareStatement("SELECT "+COLUMNS+ACTIVE_STAFF+"AND p.id_persona=? ORDER BY u.id_usuario LIMIT 1")){
            statement.setInt(1,personId);
            try(ResultSet rows=statement.executeQuery()){return rows.next()?map(rows):null;}
        }
    }

    public boolean hasAdministrationRole(Connection connection,int personId)throws SQLException{
        String sql="SELECT 1 FROM inmobiliaria.persona WHERE id_persona=? AND tipo_persona IN ('Titular','Administrador') AND estado_persona=TRUE";
        try(PreparedStatement statement=connection.prepareStatement(sql)){
            statement.setInt(1,personId);
            try(ResultSet rows=statement.executeQuery()){return rows.next();}
        }
    }

    private PersonalUsuarioDTO map(ResultSet rows)throws SQLException{
        return new PersonalUsuarioDTO(rows.getInt(1),rows.getString(2),rows.getString(3),
                rows.getString(4),rows.getString(5),rows.getString(6),rows.getString(7));
    }
}
