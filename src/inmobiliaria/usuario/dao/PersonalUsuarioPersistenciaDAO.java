package inmobiliaria.usuario.dao;

import inmobiliaria.usuario.dto.PersonalUsuarioPersistenciaDTO;
import java.sql.Connection;
import java.sql.SQLException;

public interface PersonalUsuarioPersistenciaDAO {
    boolean existsForCreate(Connection connection,String personName,String userName)throws SQLException;
    boolean existsOtherUserName(Connection connection,int personId,String userName)throws SQLException;
    int insertPerson(Connection connection,PersonalUsuarioPersistenciaDTO data)throws SQLException;
    int insertUser(Connection connection,int personId,PersonalUsuarioPersistenciaDTO data)throws SQLException;
    int updatePerson(Connection connection,int personId,PersonalUsuarioPersistenciaDTO data)throws SQLException;
    int updateUsers(Connection connection,int personId,PersonalUsuarioPersistenciaDTO data)throws SQLException;
}
